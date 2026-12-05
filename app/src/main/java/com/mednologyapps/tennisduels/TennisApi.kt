package com.mednologyapps.tennisduels

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

internal data class Profile(val email: String, val hasPlayer: Boolean)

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
        return Profile(data.getString("email"), data.optJSONObject("player") != null)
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
