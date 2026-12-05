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

internal data class Profile(val email: String, val player: Player?, val userId: Int?)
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
    val completedAt: String = "", val friendly: Boolean = false,
) {
    val pending get() = actions.any { it in setOf("accept", "report", "confirm") }
    val done get() = status in setOf("completed", "rejected", "cancelled")
    val statusText get() = when (status) {
        "pending" -> "Pendiente"
        "accepted" -> if ("report" in actions) "Por registrar" else "Programado"
        "reported" -> "Por confirmar"
        "disputed" -> "En disputa"
        "completed" -> "Finalizado"
        "rejected" -> "Rechazado"
        "cancelled" -> "Cancelado"
        else -> "Reto"
    }
}

internal data class Catalog(val modes: List<Choice>, val venues: List<Choice>, val types: List<Choice>,
    val rankedTypes: Set<Int>, val minWager: Int)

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
            if (data.isNull("id")) null else data.optInt("id"))
    }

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
            item.optString("completed_at"), type?.has("affects_score") == true && !type.optBoolean("affects_score"))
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
        return Catalog(choices("modalities"), choices("venues"), choices("match_types"),
            data.objects("match_types").filter { it.optBoolean("affects_score") }.map { it.getInt("id") }.toSet(),
            data.optJSONObject("rules")?.optInt("min_wager_cap") ?: 0)
    }

    suspend fun createDuel(rivalId: Int, mode: Int, venue: Int, type: Int, date: Instant, wager: Int, token: String) {
        request("duels", token, JSONObject().put("challenged_id", rivalId).put("duel_modality_id", mode)
            .put("venue_id", venue).put("match_type_id", type).put("scheduled_at", date.toString()).put("wagered_score", wager))
    }

    suspend fun missionAwards(token: String): Set<String> {
        val data = request("missions", token)
        val awards = data.optJSONArray("awarded") ?: return emptySet()
        return (0 until awards.length()).map { awards.getString(it) }.toSet()
    }

    suspend fun logout(token: String) {
        request("logout", token, JSONObject())
    }

    private suspend fun request(path: String, token: String? = null, data: JSONObject? = null,
        method: String = if (data == null) "GET" else "POST"): JSONObject =
        withContext(Dispatchers.IO) {
            val server = base ?: throw ApiError("Configura la URL de la API para continuar.")
            val url = server.newBuilder()
                .encodedPath(server.encodedPath.trimEnd('/') + "/" + path)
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
                            val firstField = errors?.keys()?.asSequence()?.firstOrNull()
                            firstField?.let { errors?.optJSONArray(it)?.optString(0)?.takeIf(String::isNotBlank) }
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
