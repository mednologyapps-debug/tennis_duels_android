package com.mednologyapps.tennisduels

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

internal data class Profile(val email: String, val player: Player?)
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
internal data class Duel(val rival: Player?, val status: String, val venue: String)

private fun JSONObject.readPlayer(): Player {
    val level = optJSONObject("level")
    return Player(
        getInt("id"), getString("name"), getString("lastname"), optString("gender") == "female",
        optString("country_iso_code", ""), optString("player_code", ""), optInt("score"),
        Regex("[0-9]+").find(level?.optString("name").orEmpty())?.value?.toIntOrNull() ?: level?.optInt("id") ?: 0,
        level?.optInt("min_score") ?: 0, level?.let { if (it.isNull("max_score")) null else it.optInt("max_score") },
        optJSONObject("playing_style")?.optString("name").orEmpty(),
        if (isNull("ranking")) null else optInt("ranking"), optBoolean("is_current_player"),
        optString("created_at", ""),
    )
}

private fun JSONObject.objects(key: String): List<JSONObject> {
    val values = getJSONArray(key)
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
        return Profile(data.getString("email"), data.optJSONObject("player")?.readPlayer())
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
        val opponent = if (item.optString("direction") == "received") "challenger" else "challenged"
        Duel(item.optJSONObject(opponent)?.readPlayer(), item.getString("status_label"),
            item.optJSONObject("venue")?.optString("name").orEmpty())
    }

    suspend fun logout(token: String) {
        request("logout", token, JSONObject())
    }

    private suspend fun request(path: String, token: String? = null, data: JSONObject? = null): JSONObject =
        withContext(Dispatchers.IO) {
            val server = base ?: throw ApiError("Configura la URL de la API para continuar.")
            val url = server.newBuilder()
                .encodedPath(server.encodedPath.trimEnd('/') + "/" + path)
                .build()
            val request = Request.Builder().url(url).header("Accept", "application/json")
            if (token != null) request.header("Authorization", "Bearer $token")
            if (data != null) request.post(data.toString().toRequestBody("application/json".toMediaType()))

            client.newCall(request.build()).execute().use { response ->
                if (!response.isSuccessful) {
                    val message = when (response.code) {
                        401 -> if (token == null) "Revisa tu correo y contraseña." else "Tu sesión expiró."
                        422 -> "Revisa los datos ingresados."
                        429 -> "Demasiados intentos. Prueba en un minuto."
                        else -> "El servidor no pudo completar la solicitud."
                    }
                    throw ApiError(message, response.code)
                }
                JSONObject(response.body?.string().orEmpty())
            }
        }
}
