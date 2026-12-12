// package com.example.app_security.detectors

// import org.json.JSONArray
// import org.json.JSONObject

// class ScrapingDetector(
//     private val processMapsScanner: ProcessMapsScanner
// ) {
//     fun collect(): JSONObject {
//         return collectFrom(processMapsScanner.scan())
//     }

//     fun collectFrom(scan: ProcessMapsResult): JSONObject {
//         val patterns = listOf(
//             "appium",
//             "uiautomator",
//             "atx",
//             "airtest",
//             "minicap",
//             "frida"
//         )

//         val indicators = JSONArray()

//         scan.lines.forEach { line ->
//             patterns.forEach { pattern ->
//                 if (line.contains(pattern, true)) {
//                     indicators.put(
//                         processMapsScanner.createIndicator(
//                             pattern,
//                             "scraping_tool",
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
//                 "scraping_suspected",
//                 indicators.length() > 0
//             )
//             put("detected", indicators.length() > 0)
//             put("scan_available", scan.available)
//             put(
//                 "scan_status",
//                 if (scan.available) "completed" else "unavailable"
//             )
//             put(
//                 "scope",
//                 "Only selected runtime indicators are checked; generic scraping cannot reliably be detected."
//             )
//         }
//     }
// }






package com.example.app_security.detectors

import org.json.JSONArray
import org.json.JSONObject

class ScrapingDetector(
    private val processMapsScanner: ProcessMapsScanner
) {
    fun collect(): JSONObject {
        return collectFrom(processMapsScanner.scan())
    }

    fun collectFrom(scan: ProcessMapsResult): JSONObject {
        val patterns = listOf(
            "appium",
            "uiautomator",
            "atx",
            "airtest",
            "minicap",
            "frida"
        )

        val indicators = JSONArray()

        scan.lines.forEach { line ->
            patterns.forEach { pattern ->
                if (line.contains(pattern, true)) {
                    indicators.put(
                        processMapsScanner.createIndicator(
                            pattern,
                            "scraping_tool",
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
                "scraping_suspected",
                indicators.length() > 0
            )
            put("detected", indicators.length() > 0)
            put("scan_available", scan.available)
            put(
                "scan_status",
                if (scan.available) "completed" else "unavailable"
            )
            put(
                "scope",
                "Only selected runtime indicators are checked; generic scraping cannot reliably be detected."
            )
        }
    }
}