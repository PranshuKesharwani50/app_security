// package com.example.app_security.network

// import android.util.Log
// import org.json.JSONObject
// import java.io.ByteArrayOutputStream
// import java.io.IOException
// import java.io.InputStream
// import java.io.OutputStream
// import java.net.HttpURLConnection
// import java.net.URL
// import java.nio.charset.StandardCharsets

// data class HttpResult(
//     val statusCode: Int,
//     val body: String
// ) {
//     val isSuccessful: Boolean
//         get() = statusCode in 200..299
// }

// class HttpClient(
//     private val connectTimeout: Int = 15000,
//     private val readTimeout: Int = 30000,
//     private val maxRequestSize: Long = 100L * 1024L * 1024L,
//     private val maxResponseSize: Int = 1024 * 1024
// ) {
//     companion object {
//         private const val TAG = "AppSecure"
//     }

//     fun postJson(
//         url: String,
//         body: JSONObject,
//         headers: Map<String, String> = emptyMap()
//     ): HttpResult {
//         return postBytes(
//             url = url,
//             body = body.toString().toByteArray(StandardCharsets.UTF_8),
//             headers = headers
//         )
//     }

//     fun postBytes(
//         url: String,
//         body: ByteArray,
//         headers: Map<String, String> = emptyMap()
//     ): HttpResult {
//         return executePost(url, headers) { output ->
//             output.write(body)
//         }
//     }

//     fun postStream(
//         url: String,
//         headers: Map<String, String> = emptyMap(),
//         writeBody: (OutputStream) -> Unit
//     ): HttpResult {
//         return executePost(url, headers, writeBody)
//     }

//     private fun executePost(
//         url: String,
//         headers: Map<String, String>,
//         writeBody: (OutputStream) -> Unit
//     ): HttpResult {
//         validateRequest(url, headers)

//         var connection: HttpURLConnection? = null

//         try {
//             val requestBuffer = ByteArrayOutputStream()
//             writeBody(requestBuffer)

//             val requestBody = requestBuffer.toByteArray()

//             if (requestBody.isEmpty()) {
//                 throw IOException("Request body is empty")
//             }

//             if (requestBody.size.toLong() > maxRequestSize) {
//                 throw IOException("Request body exceeds maximum size")
//             }

//             connection = URL(url).openConnection() as HttpURLConnection

//             connection.apply {
//                 requestMethod = "POST"
//                 connectTimeout = this@HttpClient.connectTimeout
//                 readTimeout = this@HttpClient.readTimeout
//                 doOutput = true
//                 doInput = true
//                 useCaches = false

//                 setRequestProperty(
//                     "Content-Type",
//                     "application/json; charset=utf-8"
//                 )

//                 setRequestProperty(
//                     "Accept",
//                     "application/json"
//                 )

//                 headers.forEach { (key, value) ->
//                     setRequestProperty(key, value)
//                 }
//             }

//             connection.outputStream.use { output ->
//                 output.write(requestBody)
//                 output.flush()
//             }

//             val statusCode = connection.responseCode

//             Log.d(TAG, "HTTP Status: $statusCode")
//             Log.d(TAG, "Request URL: $url")
//             Log.d(TAG, "Request Size: ${requestBody.size} bytes")
//             Log.d(TAG, "Request Content-Type: ${connection.getRequestProperty("Content-Type")}")
//             Log.d(TAG, "Response Content-Type: ${connection.contentType}")
//             Log.d(TAG, "Server: ${connection.getHeaderField("Server")}")
//             Log.d(TAG, "CF-Ray: ${connection.getHeaderField("CF-Ray")}")

//             val responseStream = if (statusCode in 200..299) {
//                 connection.inputStream
//             } else {
//                 connection.errorStream
//             }

//             val responseBody = responseStream?.use {
//                 readLimitedResponse(it)
//             } ?: ""

//             Log.d(TAG, "Response Body: $responseBody")

//             return HttpResult(
//                 statusCode = statusCode,
//                 body = responseBody
//             )

//         } catch (e: Exception) {
//             Log.e(
//                 TAG,
//                 "HTTP request failed: ${e.javaClass.simpleName}: ${e.message}",
//                 e
//             )
//             throw e
//         } finally {
//             connection?.disconnect()
//         }
//     }

//     private fun validateRequest(
//         url: String,
//         headers: Map<String, String>
//     ) {
//         val parsedUrl = URL(url)

//         require(parsedUrl.protocol.equals("https", true)) {
//             "Only HTTPS requests are permitted"
//         }

//         require(parsedUrl.host.isNotBlank()) {
//             "Request host is missing"
//         }

//         require(parsedUrl.userInfo == null && parsedUrl.ref == null) {
//             "Invalid request URL"
//         }

//         headers.forEach { (key, value) ->
//             require(key.isNotBlank()) {
//                 "HTTP header name cannot be empty"
//             }

//             require(!key.any {
//                 it <= ' ' || it >= '\u007f' ||
//                     it in "()<>@,;:\\\"/[]?={} \t"
//             }) {
//                 "Invalid HTTP header name"
//             }

//             require(
//                 key.lowercase() !in setOf(
//                     "host",
//                     "content-length",
//                     "transfer-encoding",
//                     "connection"
//                 )
//             ) {
//                 "Restricted HTTP header: $key"
//             }

//             require(!value.contains('\r') && !value.contains('\n')) {
//                 "Invalid HTTP header value"
//             }
//         }
//     }

//     private fun readLimitedResponse(input: InputStream): String {
//         val buffer = ByteArrayOutputStream()
//         val data = ByteArray(8192)
//         var total = 0

//         while (true) {
//             val count = input.read(data)
//             if (count == -1) break

//             total += count

//             if (total > maxResponseSize) {
//                 throw IOException("HTTP response exceeds maximum size")
//             }

//             buffer.write(data, 0, count)
//         }

//         return buffer.toString("UTF-8")
//     }
// }




package com.example.app_security.network

import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

data class HttpResult(
    val statusCode: Int,
    val body: String
) {
    val isSuccessful: Boolean
        get() = statusCode in 200..299
}

class HttpClient(
    private val connectTimeout: Int = 15000,
    private val readTimeout: Int = 30000,
    private val maxRequestSize: Long = 100L * 1024L * 1024L,
    private val maxResponseSize: Int = 1024 * 1024
) {
    fun postJson(
        url: String,
        body: JSONObject,
        headers: Map<String, String> = emptyMap()
    ): HttpResult {
        return postBytes(
            url = url,
            body = body.toString().toByteArray(StandardCharsets.UTF_8),
            headers = headers
        )
    }

    fun postBytes(
        url: String,
        body: ByteArray,
        headers: Map<String, String> = emptyMap()
    ): HttpResult {
        return executePost(url, headers) { output ->
            output.write(body)
        }
    }

    fun postStream(
        url: String,
        headers: Map<String, String> = emptyMap(),
        writeBody: (OutputStream) -> Unit
    ): HttpResult {
        return executePost(url, headers, writeBody)
    }

    private fun executePost(
        url: String,
        headers: Map<String, String>,
        writeBody: (OutputStream) -> Unit
    ): HttpResult {
        validateRequest(url, headers)

        var connection: HttpURLConnection? = null

        try {
            val requestBuffer = ByteArrayOutputStream()
            writeBody(requestBuffer)

            val requestBody = requestBuffer.toByteArray()

            if (requestBody.isEmpty()) {
                throw IOException("Request body is empty")
            }

            if (requestBody.size.toLong() > maxRequestSize) {
                throw IOException("Request body exceeds maximum size")
            }

            connection = URL(url).openConnection() as HttpURLConnection

            connection.apply {
                requestMethod = "POST"
                connectTimeout = this@HttpClient.connectTimeout
                readTimeout = this@HttpClient.readTimeout
                doOutput = true
                doInput = true
                useCaches = false
                instanceFollowRedirects = false

                setRequestProperty(
                    "Content-Type",
                    "application/json; charset=utf-8"
                )
                setRequestProperty("Accept", "application/json")
                setRequestProperty("Cache-Control", "no-store")
                setRequestProperty("Pragma", "no-cache")

                headers.forEach { (key, value) ->
                    setRequestProperty(key, value)
                }
            }

            connection.outputStream.use { output ->
                output.write(requestBody)
                output.flush()
            }

            val statusCode = connection.responseCode

            val responseStream = if (statusCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val responseBody = responseStream?.use {
                readLimitedResponse(it)
            } ?: ""

            return HttpResult(
                statusCode = statusCode,
                body = responseBody
            )
        } finally {
            connection?.disconnect()
        }
    }

    private fun validateRequest(
        url: String,
        headers: Map<String, String>
    ) {
        val parsedUrl = URL(url)

        require(parsedUrl.protocol.equals("https", true)) {
            "Only HTTPS requests are permitted"
        }

        require(parsedUrl.host.isNotBlank()) {
            "Request host is missing"
        }

        require(parsedUrl.userInfo == null && parsedUrl.ref == null) {
            "Invalid request URL"
        }

        headers.forEach { (key, value) ->
            require(key.isNotBlank()) {
                "HTTP header name cannot be empty"
            }

            require(!key.any {
                it <= ' ' || it >= '\u007f' ||
                    it in "()<>@,;:\\\"/[]?={} \t"
            }) {
                "Invalid HTTP header name"
            }

            require(
                key.lowercase() !in setOf(
                    "host",
                    "content-length",
                    "transfer-encoding",
                    "connection"
                )
            ) {
                "Restricted HTTP header: $key"
            }

            require(!value.contains('\r') && !value.contains('\n')) {
                "Invalid HTTP header value"
            }
        }
    }

    private fun readLimitedResponse(input: InputStream): String {
        val buffer = ByteArrayOutputStream()
        val data = ByteArray(8192)
        var total = 0

        while (true) {
            val count = input.read(data)
            if (count == -1) break

            total += count

            if (total > maxResponseSize) {
                throw IOException("HTTP response exceeds maximum size")
            }

            buffer.write(data, 0, count)
        }

        return buffer.toString("UTF-8")
    }
}