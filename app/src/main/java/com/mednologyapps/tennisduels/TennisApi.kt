package com.mednologyapps.tennisduels

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import org.json.JSONArray
import java.time.Instant

internal data class Profile(val email: String, val player: Player?, val userId: Int?, val energy: EnergyBalance?)
internal data class EnergyBalance(
    val date: String, val max: Int, val available: Int, val pending: Int, val reserved: Int, val consumed: Int,
    val timezone: String, val resetsAt: String,
)
internal data class DuelEnergy(val cost: Int, val date: String, val canAfford: Boolean, val reason: String?)
internal data class MatchType(val id: Int, val name: String, val code: String?, val ranked: Boolean, val energyCost: Int?)
internal data class Choice(val id: Int, val name: String)
internal data class Player(
    val id: Int,
    val name: String,
    val surname: String,
    val female: Boolean,
    val countryCode: String,
    val playerCode: String,
    val score: Int,
    val level: Int,
    val minScore: Int,
    val maxScore: Int?,
    val style: String,
    val rank: Int?,
    val current: Boolean,
    val createdAt: String,
    val uuid: String,
    val userId: Int?,
) {
    val fullName get() = "$name $surname"
    val shortName get() = surname.firstOrNull()?.let { "$name $it." } ?: name
    val avatar get() = if (female) R.drawable.avatar_female else R.drawable.avatar_male
    val figure get() = if (female) R.drawable.female else R.drawable.male
    val flag get() = countryCode.uppercase().takeIf { it.length == 2 && it.all { c -> c in 'A'..'Z' } }
        ?.map { String(Character.toChars(0x1F1E6 + (it - 'A'))) }?.joinToString("") ?: "🌐"
    val country get() = java.util.Locale("", countryCode).getDisplayCountry(java.util.Locale("es")).ifBlank { "—" }
}

internal data class Ranking(val position: Int, val entries: List<Player>)
internal data class Summary(val pending: Int, val won: Int, val completed: Int, val winRate: Double?, val pointsWon: Int)
internal enum class DuelAction { Accept, Reject, Cancel, Confirm }

internal data class Game(val challenger: Int, val challenged: Int) {
    val valid: Boolean get() {
        val high = maxOf(challenger, challenged)
        val margin = kotlin.math.abs(challenger - challenged)
        return minOf(challenger, challenged) >= 0 && high in 11..99 && margin >= 2 && (high == 11 || margin == 2)
    }
}

internal data class Duel(
    val id: Int, val rival: Player?, val status: String, val received: Boolean, val venue: String,
    val address: String, val mode: String, val setsToWin: Int, val type: String, val ranked: Boolean,
    val wager: Int, val date: String, val updated: String, val games: List<Game>, val winnerId: Int?,
    val pointsWon: Int, val pointsLost: Int, val actions: Set<String>,
    val completedAt: String = "", val typeCode: String? = null,
    val energyDate: String? = null, val energyCost: Int? = null, val energy: DuelEnergy? = null, val reportDeadlineAt: String? = null,
) {
    val pending get() = !done && actions.any { it in setOf("accept", "report", "confirm") }
    val done get() = status in setOf("completed", "rejected", "cancelled", "expired")
    val statusText get() = when (status) {
        "pending" -> "Pendiente"
        "accepted" -> if ("report" in actions) "Por registrar" else "Programado"
        "reported" -> "Por confirmar"
        "disputed" -> "En disputa"
        "completed" -> "Finalizado"
        "rejected" -> "Rechazado"
        "cancelled" -> "Cancelado"
        "expired" -> "Vencido"
        else -> "Reto"
    }
}

internal data class Catalog(val modes: List<Choice>, val venues: List<Choice>, val types: List<MatchType>,
    val minWagerCap: Int, val minWager: Int?, val energyTimezone: String?)

private fun JSONObject.optionalInt(key: String): Int? = if (isNull(key)) null else getInt(key)
private fun JSONObject.optionalText(key: String): String? = if (isNull(key)) null else getString(key)

private fun JSONObject.readEnergy() = EnergyBalance(
    getString("date"), getInt("max"), getInt("available"), getInt("pending"), getInt("reserved"), getInt("consumed"),
    getString("timezone"), getString("resets_at"),
)

private fun JSONObject.readPlayer(): Player {
    val level = optJSONObject("level")
    return Player(
        getInt("id"), getString("name"), getString("lastname"), optString("gender") == "female",
        optString("country_iso_code", ""), optString("player_code", ""), optInt("score"),
        Regex("[0-9]+").find(level?.optString("name").orEmpty())?.value?.toIntOrNull() ?: level?.optInt("id") ?: 0,
        level?.optInt("min_score") ?: 0, level?.let { if (it.isNull("max_score")) null else it.optInt("max_score") },
        optJSONObject("playing_style")?.optString("name").orEmpty(),
        if (isNull("ranking")) null else optInt("ranking"), optBoolean("is_current_player"),
        optString("created_at", ""), optString("uuid", ""),
        if (isNull("user_id")) null else optInt("user_id"),
    )
}

private fun JSONObject.objects(key: String): List<JSONObject> {
    val values = optJSONArray(key) ?: return emptyList()
    return List(values.length()) { values.getJSONObject(it) }
}

internal class ApiError(message: String, val status: Int? = null) : Exception(message)

internal class TennisApi(baseUrl: String) {
    private val base = baseUrl.trim().toHttpUrlOrNull()?.takeIf {
        it.isHttps && it.username.isEmpty() && it.password.isEmpty() &&
            it.query == null && it.fragment == null &&
            it.encodedPath.trimEnd('/').endsWith("/api")
    }
    private val client = OkHttpClient.Builder().followRedirects(false).build()
    val isConfigured = base != null

    suspend fun login(email: String, password: String): String {
        val data = JSONObject()
            .put("email", email)
            .put("password", password)
            .put("device_name", "Tennis Duels Android")
        return request("login", data = data).getString("token")
    }

    suspend fun profile(token: String): Profile {
        val data = request("profile", token = token)
        return Profile(data.getString("email"), data.optJSONObject("player")?.readPlayer(),
            data.optionalInt("id"), data.optJSONObject("energy")?.readEnergy())
    }

    suspend fun energy(token: String, date: String? = null): EnergyBalance =
        request("energy", token, day = date).readEnergy()

    suspend fun register(email: String, password: String, confirmation: String): String =
        request("register", data = JSONObject()
            .put("email", email).put("password", password).put("password_confirmation", confirmation)
            .put("device_name", "Tennis Duels Android")).getString("token")

    suspend fun styles(token: String): List<Choice> = request("playing-styles", token)
        .objects("playing_styles").map { Choice(it.getInt("id"), it.getString("name")) }

    suspend fun complete(token: String, name: String, surname: String, gender: String, phone: String, country: String, style: Int) {
        try {
            request("player", token, JSONObject().put("name", name).put("lastname", surname)
                .put("gender", gender).put("phone", phone.trim()).put("country_iso_code", country).put("playing_style_id", style))
        } catch (failure: ApiError) {
            if (failure.status != 409) throw failure
        }
    }

    suspend fun ranking(token: String): Ranking {
        val data = request("ranking", token)
        return Ranking(data.getJSONObject("player").getInt("ranking"), data.objects("leaderboard").map { it.readPlayer() })
    }

    suspend fun summary(token: String): Summary {
        val data = request("duels/summary", token)
        val stats = data.getJSONObject("stats")
        return Summary(data.getInt("action_required"), stats.getInt("won"), stats.getInt("completed"),
            if (stats.isNull("win_rate")) null else stats.getDouble("win_rate"), stats.getInt("points_won"))
    }

    suspend fun duels(token: String): List<Duel> = request("duels", token).objects("duels").map { item ->
        val received = item.optString("direction") == "received"
        val rival = item.optJSONObject(if (received) "challenger" else "challenged")?.readPlayer()
        val venue = item.optJSONObject("venue")
        val mode = item.optJSONObject("modality")
        val type = item.optJSONObject("match_type")
        val actions = item.optJSONObject("actions")
        Duel(item.getInt("id"), rival, item.getString("status_label"), received,
            venue?.optString("name").orEmpty(),
            listOf("address", "city").mapNotNull { key ->
                venue?.takeUnless { it.isNull(key) }?.optString(key)?.takeIf { it.isNotBlank() }
            }.joinToString(", "),
            mode?.optString("name").orEmpty(), mode?.optInt("sets_to_win", 2) ?: 2,
            type?.optString("name").orEmpty(), type?.optBoolean("affects_score") == true,
            item.optInt("wagered_score"), item.optString("scheduled_at"), item.optString("updated_at"),
            item.objects("games").map { Game(it.getInt("challenger_score"), it.getInt("challenged_score")) },
            if (item.isNull("winner_id")) null else item.optInt("winner_id"),
            item.optInt("points_won"), item.optInt("points_lost"),
            actions?.keys()?.asSequence()?.filter { actions.optBoolean(it) }?.toSet().orEmpty(),
            item.optString("completed_at"), type?.optionalText("code"), item.optionalText("energy_date"),
            type?.optionalInt("energy_cost"), item.optJSONObject("energy")?.let {
                DuelEnergy(it.getInt("cost"), it.getString("date"), it.getBoolean("can_afford"), it.optionalText("reason"))
            }, item.optionalText("report_deadline_at"))
    }

    suspend fun transition(id: Int, action: DuelAction, token: String) {
        request("duels/$id/${action.name.lowercase(java.util.Locale.ROOT)}", token, method = "PATCH")
    }

    suspend fun report(id: Int, games: List<Game>, token: String) {
        val rows = JSONArray()
        games.forEach { rows.put(JSONObject().put("challenger_score", it.challenger).put("challenged_score", it.challenged)) }
        request("duels/$id/result", token, JSONObject().put("games", rows))
    }

    suspend fun rival(uuid: String, token: String): Player =
        request("players/$uuid", token).getJSONObject("player").readPlayer()

    suspend fun catalog(token: String): Catalog {
        val data = request("duels/catalog", token)
        fun choices(name: String) = data.objects(name).map { Choice(it.getInt("id"), it.getString("name")) }
        val rules = data.optJSONObject("rules")
        return Catalog(choices("modalities"), choices("venues"), data.objects("match_types").map {
            MatchType(it.getInt("id"), it.getString("name"), it.optionalText("code"),
                it.optBoolean("affects_score"), it.optionalInt("energy_cost"))
        }, rules?.optInt("min_wager_cap") ?: 0, rules?.optionalInt("min_wager"),
            rules?.optJSONObject("energy")?.optionalText("timezone"))
    }

    suspend fun createDuel(rivalId: Int, mode: Int, venue: Int, type: Int, date: Instant, wager: Int, token: String) {
        request("duels", token, JSONObject().put("challenged_id", rivalId).put("duel_modality_id", mode)
            .put("venue_id", venue).put("match_type_id", type).put("scheduled_at", date.toString()).put("wagered_score", wager))
    }

    suspend fun watchDuelChanges(url: String, userId: Int, token: String, onChange: suspend () -> Unit) {
        val events = kotlinx.coroutines.channels.Channel<String>(kotlinx.coroutines.channels.Channel.BUFFERED)
        val socket = client.newWebSocket(Request.Builder().url(url).build(), object : okhttp3.WebSocketListener() {
            override fun onMessage(webSocket: okhttp3.WebSocket, text: String) {
                if (events.trySend(text).isFailure) webSocket.cancel()
            }

            override fun onClosing(webSocket: okhttp3.WebSocket, code: Int, reason: String) {
                events.close()
            }

            override fun onFailure(webSocket: okhttp3.WebSocket, t: Throwable, response: okhttp3.Response?) {
                events.close(t)
            }
        })
        val channel = "private-App.Models.User.$userId"
        fun send(event: String, data: JSONObject) {
            if (!socket.send(JSONObject().put("event", event).put("data", data).toString())) {
                throw ApiError("No se pudo conectar al canal de retos.")
            }
        }
        try {
            for (message in events) {
                val event = JSONObject(message)
                when (event.optString("event")) {
                    "pusher:connection_established" -> {
                        val socketId = JSONObject(event.getString("data")).getString("socket_id")
                        val auth = request("broadcasting/auth", token,
                            JSONObject().put("socket_id", socketId).put("channel_name", channel)).getString("auth")
                        send("pusher:subscribe", JSONObject().put("channel", channel).put("auth", auth))
                    }
                    "pusher:ping" -> send("pusher:pong", JSONObject())
                    "duel.changed", "pusher_internal:subscription_succeeded" ->
                        if (event.optString("channel") == channel) onChange()
                    "pusher:error" -> throw ApiError("No se pudo conectar al canal de retos.")
                }
            }
        } finally {
            socket.cancel()
            events.cancel()
        }
    }

    suspend fun logout(token: String) {
        request("logout", token, JSONObject())
    }

    private suspend fun request(path: String, token: String? = null, data: JSONObject? = null,
        method: String = if (data == null) "GET" else "POST", day: String? = null): JSONObject =
        withContext(Dispatchers.IO) {
            val server = base ?: throw ApiError("Configura la URL de la API para continuar.")
            val url = server.newBuilder()
                .encodedPath(server.encodedPath.trimEnd('/') + "/" + path)
                .apply { if (day != null) addQueryParameter("date", day) }
                .build()
            val request = Request.Builder().url(url).header("Accept", "application/json")
            if (token != null) request.header("Authorization", "Bearer $token")
            if (method != "GET") {
                request.method(method, (data ?: JSONObject()).toString().toRequestBody("application/json".toMediaType()))
            }

            client.newCall(request.build()).execute().use { response ->
                if (!response.isSuccessful) {
                    val message = when (response.code) {
                        401 -> if (token == null) "Revisa tu correo y contraseña." else "Tu sesión expiró."
                        403, 409, 422 -> {
                            val failure = runCatching { JSONObject(response.body?.string().orEmpty()) }.getOrNull()
                            val errors = failure?.optJSONObject("errors")
                            val fields = sequenceOf("energy", "wagered_score") +
                                (errors?.keys()?.asSequence() ?: emptySequence())
                            fields.firstNotNullOfOrNull { errors?.optJSONArray(it)?.optString(0)?.takeIf(String::isNotBlank) }
                                ?: failure?.optString("message")?.takeIf(String::isNotBlank) ?: "Revisa los datos ingresados."
                        }
                        429 -> "Demasiados intentos. Prueba en un minuto."
                        else -> "El servidor no pudo completar la solicitud."
                    }
                    throw ApiError(message, response.code)
                }
                JSONObject(response.body?.string().orEmpty())
            }
        }
}
