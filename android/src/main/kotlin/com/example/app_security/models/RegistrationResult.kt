// package com.example.app_security.models

// data class RegistrationResult(
//     val deviceId: String,
//     val token: String
// ) {
//     init {
//         require(deviceId.isNotBlank()) {
//             "Device ID cannot be empty"
//         }
//         require(token.isNotBlank()) {
//             "Registration token cannot be empty"
//         }
//     }
// }




package com.example.app_security.models

data class RegistrationResult(
    val deviceId: String,
    val token: String
) {
    init {
        require(deviceId.isNotBlank()) {
            "Device ID cannot be empty"
        }
        require(token.isNotBlank()) {
            "Registration token cannot be empty"
        }
    }
}