// package com.example.app_security.detectors

// import org.json.JSONObject
// import java.io.File

// data class ProcessMapsResult(
//     val lines: List<String>,
//     val available: Boolean
// )

// class ProcessMapsScanner {
//     fun scan(): ProcessMapsResult {
//         return try {
//             ProcessMapsResult(
//                 lines = File("/proc/self/maps").useLines { lines ->
//                     lines.toList()
//                 },
//                 available = true
//             )
//         } catch (_: Exception) {
//             ProcessMapsResult(
//                 lines = emptyList(),
//                 available = false
//             )
//         }
//     }

//     fun createIndicator(
//         name: String,
//         category: String,
//         evidence: String,
//         confidence: String,
//         source: String
//     ): JSONObject {
//         return JSONObject().apply {
//             put("name", name)
//             put("category", category)
//             put("evidence", evidence)
//             put("confidence", confidence)
//             put("source", source)
//         }
//     }
// }






package com.example.app_security.detectors

import org.json.JSONObject
import java.io.File

data class ProcessMapsResult(
    val lines: List<String>,
    val available: Boolean
)

class ProcessMapsScanner {
    fun scan(): ProcessMapsResult {
        return try {
            ProcessMapsResult(
                lines = File("/proc/self/maps").useLines { lines ->
                    lines.toList()
                },
                available = true
            )
        } catch (_: Exception) {
            ProcessMapsResult(
                lines = emptyList(),
                available = false
            )
        }
    }

    fun createIndicator(
        name: String,
        category: String,
        evidence: String,
        confidence: String,
        source: String
    ): JSONObject {
        return JSONObject().apply {
            put("name", name)
            put("category", category)
            put("evidence", evidence)
            put("confidence", confidence)
            put("source", source)
        }
    }
}