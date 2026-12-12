// package com.example.app_security.detectors

// import org.json.JSONArray
// import org.json.JSONObject

// class InstrumentationDetector(
//     private val processMapsScanner: ProcessMapsScanner
// ) {
//     fun collect(): JSONObject {
//         return collectFrom(processMapsScanner.scan())
//     }

//     fun collectFrom(scan: ProcessMapsResult): JSONObject {
//         val patterns = listOf(
//             "frida",
//             "objection",
//             "xposed",
//             "lsposed",
//             "substrate",
//             "zygisk",
//             "riru",
//             "libhooker"
//         )

//         val indicators = JSONArray()

//         scan.lines.forEach { line ->
//             patterns.forEach { pattern ->
//                 if (line.contains(pattern, true)) {
//                     indicators.put(
//                         processMapsScanner.createIndicator(
//                             pattern,
//                             "instrumentation",
//                             line,
//                             "high",
//                             "/proc/self/maps"
//                         )
//                     )
//                 }
//             }
//         }

//         return JSONObject().apply {
//             put("indicators", indicators)
//             put(
//                 "instrumentation_suspected",
//                 indicators.length() > 0
//             )
//             put("scan_available", scan.available)
//             put(
//                 "scan_status",
//                 if (scan.available) "completed" else "unavailable"
//             )
//         }
//     }
// }




package com.example.app_security.detectors

import org.json.JSONArray
import org.json.JSONObject

class InstrumentationDetector(
    private val processMapsScanner: ProcessMapsScanner
) {
    fun collect(): JSONObject {
        return collectFrom(processMapsScanner.scan())
    }

    fun collectFrom(scan: ProcessMapsResult): JSONObject {
        val patterns = listOf(
            "frida",
            "objection",
            "xposed",
            "lsposed",
            "substrate",
            "zygisk",
            "riru",
            "libhooker"
        )

        val indicators = JSONArray()

        scan.lines.forEach { line ->
            patterns.forEach { pattern ->
                if (line.contains(pattern, true)) {
                    indicators.put(
                        processMapsScanner.createIndicator(
                            pattern,
                            "instrumentation",
                            line,
                            "high",
                            "/proc/self/maps"
                        )
                    )
                }
            }
        }

        return JSONObject().apply {
            put("indicators", indicators)
            put(
                "instrumentation_suspected",
                indicators.length() > 0
            )
            put("scan_available", scan.available)
            put(
                "scan_status",
                if (scan.available) "completed" else "unavailable"
            )
        }
    }
}