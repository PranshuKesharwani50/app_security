// package com.example.app_security.network

// import android.util.Log
// import com.example.app_security.crypto.StreamingEncryption
// import org.json.JSONObject
// import java.io.ByteArrayOutputStream
// import java.io.OutputStream
// import java.security.MessageDigest

// data class RegistrationResult(
//     val deviceId: String,
//     val token: String
// )

// class RegistrationClient(
//     private val httpClient: HttpClient,
//     private val registrationUrl: String,
//     private val apiKey: String,
//     private val projectId: String,
//     private val encryption: StreamingEncryption
// ) {
//     companion object {
//         private const val TAG = "AppSecure"
//     }

//     fun register(
//         writeReport: (OutputStream) -> Unit
//     ): RegistrationResult {
//         require(apiKey.isNotBlank()) {
//             "API key is missing"
//         }

//         require(projectId.isNotBlank()) {
//             "Project ID is missing"
//         }

//         val headers = mapOf(
//             "api-key" to apiKey,
//             "project-id" to projectId,
//             "current-timestamp" to System.currentTimeMillis().toString()
//         )

//         // Generate the encrypted JSON request completely in memory.
//         val encryptedBuffer = ByteArrayOutputStream()

//         encryption.encryptJsonToStream(
//             destination = encryptedBuffer,
//             writePlaintext = writeReport
//         )

//         val encryptedRequest = encryptedBuffer.toByteArray()

//         require(encryptedRequest.isNotEmpty()) {
//             "Encrypted request is empty"
//         }

//         // Validate that the generated encrypted payload is valid JSON.
//         val encryptedJson = JSONObject(
//             encryptedRequest.toString(Charsets.UTF_8)
//         )

//         require(encryptedJson.has("data")) {
//             "Encrypted request is missing data"
//         }

//         // Diagnostic information without exposing encrypted contents.
//         val hash = MessageDigest.getInstance("SHA-256")
//             .digest(encryptedRequest)
//             .joinToString("") { "%02x".format(it) }

//         Log.d(TAG, "Encrypted request generated")
//         Log.d(TAG, "Encrypted request size: ${encryptedRequest.size} bytes")
//         Log.d(TAG, "Encrypted request SHA-256: $hash")
//         Log.d(TAG, "Encrypted JSON validation: SUCCESS")

//         // Send the exact encrypted bytes using the buffered POST method.
//         val response = httpClient.postBytes(
//             url = registrationUrl,
//             body = encryptedRequest,
//             headers = headers
//         )

//         if (!response.isSuccessful) {
//             throw IllegalStateException(
//                 "Registration request failed with HTTP ${response.statusCode}: ${response.body}"
//             )
//         }

//         val json = JSONObject(response.body)

//         if (!json.optBoolean("success", false)) {
//             throw IllegalStateException(
//                 json.optString(
//                     "message",
//                     "Device registration failed"
//                 )
//             )
//         }

//         val deviceId = json.optString("device_id")
//         val token = json.optString("token")

//         require(deviceId.isNotBlank()) {
//             "Registration response is missing device_id"
//         }

//         require(token.isNotBlank()) {
//             "Registration response is missing token"
//         }

//         return RegistrationResult(
//             deviceId = deviceId,
//             token = token
//         )
//     }
// }





package com.example.app_security.network

import com.example.app_security.crypto.StreamingEncryption
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.OutputStream

data class RegistrationResult(
    val deviceId: String,
    val token: String
)

class RegistrationClient(
    private val httpClient: HttpClient,
    private val registrationUrl: String,
    private val apiKey: String,
    private val projectId: String,
    private val encryption: StreamingEncryption
) {
    fun register(
        writeReport: (OutputStream) -> Unit
    ): RegistrationResult {
        require(apiKey.isNotBlank()) {
            "API key is missing"
        }

        require(projectId.isNotBlank()) {
            "Project ID is missing"
        }

        val headers = mapOf(
            "api-key" to apiKey,
            "project-id" to projectId,
            "current-timestamp" to System.currentTimeMillis().toString()
        )

        val encryptedBuffer = ByteArrayOutputStream()

        encryption.encryptJsonToStream(
            destination = encryptedBuffer,
            writePlaintext = writeReport
        )

        val encryptedRequest = encryptedBuffer.toByteArray()

        require(encryptedRequest.isNotEmpty()) {
            "Encrypted request is empty"
        }

        val encryptedJson = JSONObject(
            encryptedRequest.toString(Charsets.UTF_8)
        )

        require(encryptedJson.has("data")) {
            "Encrypted request is missing data"
        }

        val response = httpClient.postBytes(
            url = registrationUrl,
            body = encryptedRequest,
            headers = headers
        )

        if (!response.isSuccessful) {
            throw IllegalStateException(
                "Registration request failed with HTTP ${response.statusCode}: ${response.body}"
            )
        }

        val json = JSONObject(response.body)

        if (!json.optBoolean("success", false)) {
            throw IllegalStateException(
                json.optString(
                    "message",
                    "Device registration failed"
                )
            )
        }

        val deviceId = json.optString("device_id")
        val token = json.optString("token")

        require(deviceId.isNotBlank()) {
            "Registration response is missing device_id"
        }

        require(token.isNotBlank()) {
            "Registration response is missing token"
        }

        return RegistrationResult(
            deviceId = deviceId,
            token = token
        )
    }
}