package com.example.fridgeapp.data.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

object ApiConfig {
    /** Your laptop, as seen from the Android emulator (for `python src/app.py`). */
    private const val LOCAL_URL = "http://10.0.2.2:8000"

    /** The Google Cloud VM running the Docker image. Put its external IP here, e.g. "http://34.123.45.67". */
    private const val DEPLOYED_URL = "http://136.71.126.167"

    /** Uses the deployed server once DEPLOYED_URL is filled in, otherwise your laptop. */
    val BASE_URL: String = DEPLOYED_URL.ifBlank { LOCAL_URL }
}

/** The server answered, but with an error (wrong password, not allowed, ...). */
class ApiException(val code: Int, message: String) : IOException(message)

/** The logged-in user's token, sent as `Authorization: Bearer <token>` on every request. */
object Session {
    @Volatile
    var token: String? = null
}

/**
 * Tiny JSON-over-HTTP client built on HttpURLConnection + org.json (both ship with Android),
 * so the project needs no extra networking dependencies.
 *
 * Throws [ApiException] when the server replies with an error and a plain IOException
 * when it can't be reached at all.
 */
class ApiClient(private val baseUrl: String = ApiConfig.BASE_URL) {

    suspend fun get(path: String): String = request("GET", path)
    suspend fun post(path: String, body: JSONObject = JSONObject()): String = request("POST", path, body)
    suspend fun delete(path: String): String = request("DELETE", path)

    private suspend fun request(method: String, path: String, body: JSONObject? = null): String =
        withContext(Dispatchers.IO) {
            val connection = (URL(baseUrl + path).openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 3_000
                readTimeout = 5_000
                setRequestProperty("Accept", "application/json")
                Session.token?.let { setRequestProperty("Authorization", "Bearer $it") }
                if (body != null) {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                }
            }
            try {
                if (body != null) {
                    connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                }
                val code = connection.responseCode
                val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code !in 200..299) {
                    val message = runCatching { JSONObject(text).optString("error") }.getOrNull()
                        ?.takeIf { it.isNotBlank() } ?: "Something went wrong ($code)"
                    throw ApiException(code, message)
                }
                text
            } finally {
                connection.disconnect()
            }
        }
}
