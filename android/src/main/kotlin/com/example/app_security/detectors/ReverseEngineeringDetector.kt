// package com.example.app_security.detectors

// import org.json.JSONArray
// import org.json.JSONObject

// class ReverseEngineeringDetector(
//     private val processMapsScanner: ProcessMapsScanner
// ) {
//     fun collect(): JSONObject {
//         return collectFrom(processMapsScanner.scan())
//     }

//     fun collectFrom(scan: ProcessMapsResult): JSONObject {
//         val patterns = listOf(
//             "frida",
//             "xposed",
//             "lsposed",
//             "substrate",
//             "libhooker",
//             "libdobby",
//             "libinlinehook"
//         )

//         val indicators = JSONArray()

//         scan.lines.forEach { line ->
//             patterns.forEach { pattern ->
//                 if (line.contains(pattern, true)) {
//                     indicators.put(
//                         processMapsScanner.createIndicator(
//                             pattern,
//                             "reverse_engineering",
//                             line,
//                             "medium",
//                             "/proc/self/maps"
//                         )
//                     )
//                 }
//             }
//         }

//         return JSONObject().apply {
//             put("indicators", indicators)
//             put(
//                 "reverse_engineering_suspected",
//                 indicators.length() > 0
//             )
//             put("scan_available", scan.available)
//             put(
//                 "scan_status",
//                 if (scan.available) "completed" else "unavailable"
//             )
//             put(
//                 "scope",
//                 "Offline APK analysis tools cannot reliably be detected at runtime."
//             )
//         }
//     }
// }









package com.example.app_security.detectors

import org.json.JSONArray
import org.json.JSONObject

class ReverseEngineeringDetector(
    private val processMapsScanner: ProcessMapsScanner
) {
    fun collect(): JSONObject {
        return collectFrom(processMapsScanner.scan())
    }

    fun collectFrom(scan: ProcessMapsResult): JSONObject {
        val patterns = listOf(
            "frida",
            "xposed",
            "lsposed",
            "substrate",
            "libhooker",
            "libdobby",
            "libinlinehook"
        )

        val indicators = JSONArray()

        scan.lines.forEach { line ->
            patterns.forEach { pattern ->
                if (line.contains(pattern, true)) {
                    indicators.put(
                        processMapsScanner.createIndicator(
                            pattern,
                            "reverse_engineering",
                            line,
                            "medium",
                            "/proc/self/maps"
                        )
                    )
                }
            }
        }

        return JSONObject().apply {
            put("indicators", indicators)
            put(
                "reverse_engineering_suspected",
                indicators.length() > 0
            )
            put("scan_available", scan.available)
            put(
                "scan_status",
                if (scan.available) "completed" else "unavailable"
            )
            put(
                "scope",
                "Offline APK analysis tools cannot reliably be detected at runtime."
            )
        }
    }
}