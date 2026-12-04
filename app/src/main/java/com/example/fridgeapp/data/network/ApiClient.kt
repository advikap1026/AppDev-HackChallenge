package com.example.fridgeapp.data.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

object ApiConfig {
    /**
     * Where the Flask backend runs. 10.0.2.2 is the host computer as seen from the Android emulator,
     * so `python src/app.py` on your laptop is reachable at this address. Swap in the deployed URL later.
     */
    const val BASE_URL = "http://10.0.2.2:8000"
}

/**
 * Tiny JSON-over-HTTP client built on HttpURLConnection + org.json (both ship with Android),
 * so the project needs no extra networking dependencies.
 */
class ApiClient(private val baseUrl: String = ApiConfig.BASE_URL) {

    suspend fun get(path: String): String = request("GET", path)
    suspend fun post(path: String, body: JSONObject): String = request("POST", path, body)
    suspend fun delete(path: String): String = request("DELETE", path)

    private suspend fun request(method: String, path: String, body: JSONObject? = null): String =
        withContext(Dispatchers.IO) {
            val connection = (URL(baseUrl + path).openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 3_000
                readTimeout = 5_000
                setRequestProperty("Accept", "application/json")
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
                if (code !in 200..299) throw IOException("$method $path failed with HTTP $code: $text")
                text
            } finally {
                connection.disconnect()
            }
        }
}
