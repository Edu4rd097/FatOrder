package com.scorpioncombat.app

import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

/**
 * Cliente HTTP mínimo (sin librerías externas) para hablar con la API
 * REST del backend Django. Pensado para correr SIEMPRE en un hilo de
 * background (ver Thread { } en las Activities).
 */
object ApiClient {

    data class ApiResponse(val code: Int, val body: String)

    private fun connection(path: String, method: String, token: String? = null): HttpURLConnection {
        val url = URL(ApiConfig.BASE_URL + path)
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = method
        conn.connectTimeout = 10000
        conn.readTimeout = 10000
        conn.setRequestProperty("Content-Type", "application/json")
        conn.setRequestProperty("Accept", "application/json")
        if (token != null) {
            conn.setRequestProperty("Authorization", "Bearer $token")
        }
        return conn
    }

    private fun readStream(conn: HttpURLConnection): String {
        val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
        if (stream == null) return ""
        val reader = BufferedReader(InputStreamReader(stream))
        val sb = StringBuilder()
        var line: String?
        while (reader.readLine().also { line = it } != null) {
            sb.append(line)
        }
        reader.close()
        return sb.toString()
    }

    /** GET simple, con token opcional (Bearer). */
    fun get(path: String, token: String? = null): ApiResponse {
        val conn = connection(path, "GET", token)
        return try {
            val code = conn.responseCode
            ApiResponse(code, readStream(conn))
        } finally {
            conn.disconnect()
        }
    }

    /** POST con body JSON, con token opcional (Bearer). */
    fun post(path: String, body: JSONObject, token: String? = null): ApiResponse {
        val conn = connection(path, "POST", token)
        conn.doOutput = true
        return try {
            val writer = OutputStreamWriter(conn.outputStream)
            writer.write(body.toString())
            writer.flush()
            writer.close()
            val code = conn.responseCode
            ApiResponse(code, readStream(conn))
        } finally {
            conn.disconnect()
        }
    }
}
