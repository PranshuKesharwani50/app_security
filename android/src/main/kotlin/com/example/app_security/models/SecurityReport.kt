// package com.example.app_security.models

// import org.json.JSONObject

// data class SecurityReport(
//     val deviceInfo: JSONObject = JSONObject(),
//     val hardwareInfo: JSONObject = JSONObject(),
//     val operatingSystem: JSONObject = JSONObject(),
//     val applicationInfo: JSONObject = JSONObject(),
//     val applicationIntegrity: JSONObject = JSONObject(),
//     val networkInfo: JSONObject = JSONObject(),
//     val advertisingInfo: JSONObject = JSONObject(),
//     val rootDetection: JSONObject = JSONObject(),
//     val emulatorDetection: JSONObject = JSONObject(),
//     val debuggerDetection: JSONObject = JSONObject(),
//     val developerOptions: JSONObject = JSONObject(),
//     val instrumentationDetection: JSONObject = JSONObject(),
//     val reverseEngineeringDetection: JSONObject = JSONObject(),
//     val scrapingDetection: JSONObject = JSONObject(),
//     val runtimeTampering: JSONObject = JSONObject()
// ) {
//     fun toJson(): JSONObject {
//         return JSONObject().apply {
//             put("device_info", deviceInfo)
//             put("hardware_info", hardwareInfo)
//             put("operating_system", operatingSystem)
//             put("application_info", applicationInfo)
//             put("application_integrity", applicationIntegrity)
//             put("network_info", networkInfo)
//             put("advertising_info", advertisingInfo)
//             put("root_detection", rootDetection)
//             put("emulator_detection", emulatorDetection)
//             put("debugger_detection", debuggerDetection)
//             put("developer_options", developerOptions)
//             put("instrumentation_detection", instrumentationDetection)
//             put("reverse_engineering_detection", reverseEngineeringDetection)
//             put("scraping_detection", scrapingDetection)
//             put("runtime_tampering", runtimeTampering)
//         }
//     }
// }





package com.example.app_security.models

import org.json.JSONObject

data class SecurityReport(
    val deviceInfo: JSONObject = JSONObject(),
    val hardwareInfo: JSONObject = JSONObject(),
    val operatingSystem: JSONObject = JSONObject(),
    val applicationInfo: JSONObject = JSONObject(),
    val applicationIntegrity: JSONObject = JSONObject(),
    val networkInfo: JSONObject = JSONObject(),
    val advertisingInfo: JSONObject = JSONObject(),
    val rootDetection: JSONObject = JSONObject(),
    val emulatorDetection: JSONObject = JSONObject(),
    val debuggerDetection: JSONObject = JSONObject(),
    val developerOptions: JSONObject = JSONObject(),
    val instrumentationDetection: JSONObject = JSONObject(),
    val reverseEngineeringDetection: JSONObject = JSONObject(),
    val scrapingDetection: JSONObject = JSONObject(),
    val runtimeTampering: JSONObject = JSONObject()
) {
    fun toJson(): JSONObject {
        return JSONObject().apply {
            put("device_info", deviceInfo)
            put("hardware_info", hardwareInfo)
            put("operating_system", operatingSystem)
            put("application_info", applicationInfo)
            put("application_integrity", applicationIntegrity)
            put("network_info", networkInfo)
            put("advertising_info", advertisingInfo)
            put("root_detection", rootDetection)
            put("emulator_detection", emulatorDetection)
            put("debugger_detection", debuggerDetection)
            put("developer_options", developerOptions)
            put("instrumentation_detection", instrumentationDetection)
            put("reverse_engineering_detection", reverseEngineeringDetection)
            put("scraping_detection", scrapingDetection)
            put("runtime_tampering", runtimeTampering)
        }
    }
}