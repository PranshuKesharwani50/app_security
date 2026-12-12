// package com.example.app_security.network

// import android.content.Context
// import com.example.app_security.crypto.DeviceIdStorage
// import org.json.JSONObject

// class RuntimeReportClient(
//     context: Context,
//     private val httpClient: HttpClient,
//     private val apiKey: String,
//     private val projectId: String
// ) {
//     companion object {
//         private const val REPORT_URL =
//             "https://appsecurity.shukwani.com/api/app/report_device"
//     }

//     private val deviceIdStorage = DeviceIdStorage(context.applicationContext)

//     fun report(): Boolean {
//         require(apiKey.isNotBlank()) { "API key is missing" }
//         require(projectId.isNotBlank()) { "Project ID is missing" }

//         val deviceId = deviceIdStorage.getDeviceId()
//             ?: throw IllegalStateException("Stored device ID not found")

//         require(deviceId.isNotBlank()) {
//             "Stored device ID is empty"
//         }

//         val body = JSONObject().apply {
//             put("device_id", deviceId)
//         }

//         val headers = mapOf(
//             "api-key" to apiKey,
//             "project-id" to projectId
//         )

//         val response = httpClient.postJson(
//             url = REPORT_URL,
//             body = body,
//             headers = headers
//         )

//         if (!response.isSuccessful) {
//             throw IllegalStateException(
//                 "Runtime report failed with HTTP ${response.statusCode}"
//             )
//         }

//         return true
//     }
// }





package com.example.app_security.network

import android.content.Context
import com.example.app_security.crypto.DeviceIdStorage
import org.json.JSONObject

class RuntimeReportClient(
    context: Context,
    private val httpClient: HttpClient,
    private val apiKey: String,
    private val projectId: String
) {
    companion object {
        private const val REPORT_URL =
            "https://appsecurity.shukwani.com/api/app/report_device"
    }

    private val deviceIdStorage = DeviceIdStorage(context.applicationContext)

    fun report(): Boolean {
        require(apiKey.isNotBlank()) {
            "API key is missing"
        }

        require(projectId.isNotBlank()) {
            "Project ID is missing"
        }

        val deviceId = deviceIdStorage.getDeviceId()
            ?: throw IllegalStateException("Stored device ID not found")

        require(deviceId.isNotBlank()) {
            "Stored device ID is empty"
        }

        val body = JSONObject().apply {
            put("device_id", deviceId)
        }

        val headers = mapOf(
            "api-key" to apiKey,
            "project-id" to projectId
        )

        val response = httpClient.postJson(
            url = REPORT_URL,
            body = body,
            headers = headers
        )

        if (!response.isSuccessful) {
            throw IllegalStateException(
                "Runtime report failed with HTTP ${response.statusCode}"
            )
        }

        return true
    }
}