// package com.example.app_security.detectors

// import android.os.Debug
// import org.json.JSONArray
// import org.json.JSONObject

// class RuntimeTamperingDetector(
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
//                             "runtime_tampering",
//                             line,
//                             "high",
//                             "/proc/self/maps"
//                         )
//                     )
//                 }
//             }
//         }

//         if (Debug.isDebuggerConnected()) {
//             indicators.put(
//                 processMapsScanner.createIndicator(
//                     "debugger_attached",
//                     "debugger",
//                     "Debug.isDebuggerConnected returned true",
//                     "high",
//                     "Android Debug API"
//                 )
//             )
//         }

//         return JSONObject().apply {
//             put("indicators", indicators)
//             put(
//                 "tampering_suspected",
//                 indicators.length() > 0
//             )
//             put("detected", indicators.length() > 0)
//             put("scan_available", scan.available)
//             put(
//                 "scan_status",
//                 if (scan.available) "completed" else "unavailable"
//             )
//         }
//     }
// }






package com.example.app_security.detectors

import android.os.Debug
import org.json.JSONArray
import org.json.JSONObject

class RuntimeTamperingDetector(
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
                            "runtime_tampering",
                            line,
                            "high",
                            "/proc/self/maps"
                        )
                    )
                }
            }
        }

        if (Debug.isDebuggerConnected()) {
            indicators.put(
                processMapsScanner.createIndicator(
                    "debugger_attached",
                    "debugger",
                    "Debug.isDebuggerConnected returned true",
                    "high",
                    "Android Debug API"
                )
            )
        }

        return JSONObject().apply {
            put("indicators", indicators)
            put(
                "tampering_suspected",
                indicators.length() > 0
            )
            put("detected", indicators.length() > 0)
            put("scan_available", scan.available)
            put(
                "scan_status",
                if (scan.available) "completed" else "unavailable"
            )
        }
    }
}