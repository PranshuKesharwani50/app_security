// package com.example.app_security.models

// data class SecurityIndicator(
//     val name: String,
//     val category: String,
//     val evidence: String,
//     val confidence: String,
//     val source: String
// ) {
//     fun toMap(): Map<String, String> {
//         return mapOf(
//             "name" to name,
//             "category" to category,
//             "evidence" to evidence,
//             "confidence" to confidence,
//             "source" to source
//         )
//     }
// }





package com.example.app_security.models

data class SecurityIndicator(
    val name: String,
    val category: String,
    val evidence: String,
    val confidence: String,
    val source: String
) {
    fun toMap(): Map<String, String> {
        return mapOf(
            "name" to name,
            "category" to category,
            "evidence" to evidence,
            "confidence" to confidence,
            "source" to source
        )
    }
}