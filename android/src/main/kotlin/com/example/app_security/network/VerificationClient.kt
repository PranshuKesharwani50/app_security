// package com.example.app_security.network

// import org.json.JSONObject
// import java.net.URI

// class VerificationClient(
//     private val httpClient: HttpClient
// ) {
//     fun verify(
//         route: String,
//         token: String
//     ): String {
//         require(token.isNotBlank()) {
//             "Session token cannot be empty"
//         }

//         validateRoute(route)

//         val body = JSONObject().apply {
//             put("token", token)
//         }

//         val response = httpClient.postJson(
//             url = route,
//             body = body
//         )

//         if (!response.isSuccessful) {
//             throw IllegalStateException(
//                 "Verification request failed with HTTP ${response.statusCode}"
//             )
//         }

//         return response.body
//     }

//     private fun validateRoute(route: String) {
//         val uri = try {
//             URI(route)
//         } catch (_: Exception) {
//             throw IllegalArgumentException("Invalid verification route")
//         }

//         require(uri.scheme.equals("https", ignoreCase = true)) {
//             "Verification route must use HTTPS"
//         }
//         require(!uri.host.isNullOrBlank()) {
//             "Verification route must contain a valid host"
//         }
//         require(uri.userInfo == null) {
//             "Verification route must not contain user credentials"
//         }
//         require(uri.fragment == null) {
//             "Verification route must not contain a fragment"
//         }
//     }
// }




package com.example.app_security.network

import org.json.JSONObject
import java.net.URI

class VerificationClient(
    private val httpClient: HttpClient
) {
    fun verify(
        route: String,
        token: String
    ): String {
        require(token.isNotBlank()) {
            "Session token cannot be empty"
        }

        validateRoute(route)

        val body = JSONObject().apply {
            put("token", token)
        }

        val response = httpClient.postJson(
            url = route,
            body = body
        )

        if (!response.isSuccessful) {
            throw IllegalStateException(
                "Verification request failed with HTTP ${response.statusCode}"
            )
        }

        return response.body
    }

    private fun validateRoute(route: String) {
        val uri = try {
            URI(route)
        } catch (_: Exception) {
            throw IllegalArgumentException("Invalid verification route")
        }

        require(uri.scheme.equals("https", ignoreCase = true)) {
            "Verification route must use HTTPS"
        }

        require(!uri.host.isNullOrBlank()) {
            "Verification route must contain a valid host"
        }

        require(uri.userInfo == null) {
            "Verification route must not contain user credentials"
        }

        require(uri.fragment == null) {
            "Verification route must not contain a fragment"
        }
    }
}