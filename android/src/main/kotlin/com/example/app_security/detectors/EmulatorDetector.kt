// package com.example.app_security.detectors
// import android.os.Build
// import org.json.JSONObject

// class EmulatorDetector {
//     fun collect(): JSONObject {
//         val indicators = JSONObject().apply {
//             put("generic_fingerprint", Build.FINGERPRINT.startsWith("generic"))
//             put(
//                 "generic_model",
//                 Build.MODEL.contains("google_sdk", true) ||
//                     Build.MODEL.contains("emulator", true) ||
//                     Build.MODEL.contains("Android SDK built for", true)
//             )
//             put(
//                 "emulator_manufacturer",
//                 Build.MANUFACTURER.contains("Genymotion", true) ||
//                     Build.MANUFACTURER.contains("unknown", true)
//             )
//             put(
//                 "emulator_brand",
//                 Build.BRAND.startsWith("generic") &&
//                     Build.DEVICE.startsWith("generic")
//             )
//             put("goldfish_hardware", Build.HARDWARE.contains("goldfish", true))
//             put("ranchu_hardware", Build.HARDWARE.contains("ranchu", true))
//             put(
//                 "sdk_product",
//                 Build.PRODUCT.contains("sdk", true) ||
//                     Build.PRODUCT.contains("emulator", true)
//             )
//         }
//         var count = 0
//         val keys = indicators.keys()
//         while (keys.hasNext()) {
//             if (indicators.optBoolean(keys.next())) count++
//         }
//         return JSONObject().apply {
//             put("indicators", indicators)
//             put("emulator_suspected", count >= 2)
//             put("indicator_count", count)
//             put("confidence", when {
//                 count >= 3 -> "high"
//                 count == 2 -> "medium"
//                 count == 1 -> "low"
//                 else -> "none"
//             })
//         }
//     }
// }




package com.example.app_security.detectors

import android.os.Build
import org.json.JSONObject

class EmulatorDetector {
    fun collect(): JSONObject {
        val indicators = JSONObject().apply {
            put("generic_fingerprint", Build.FINGERPRINT.startsWith("generic"))
            put(
                "generic_model",
                Build.MODEL.contains("google_sdk", true) ||
                    Build.MODEL.contains("emulator", true) ||
                    Build.MODEL.contains("Android SDK built for", true)
            )
            put(
                "emulator_manufacturer",
                Build.MANUFACTURER.contains("Genymotion", true) ||
                    Build.MANUFACTURER.contains("unknown", true)
            )
            put(
                "emulator_brand",
                Build.BRAND.startsWith("generic") &&
                    Build.DEVICE.startsWith("generic")
            )
            put("goldfish_hardware", Build.HARDWARE.contains("goldfish", true))
            put("ranchu_hardware", Build.HARDWARE.contains("ranchu", true))
            put(
                "sdk_product",
                Build.PRODUCT.contains("sdk", true) ||
                    Build.PRODUCT.contains("emulator", true)
            )
        }
        var count = 0
        val keys = indicators.keys()
        while (keys.hasNext()) {
            if (indicators.optBoolean(keys.next())) count++
        }
        return JSONObject().apply {
            put("indicators", indicators)
            put("emulator_suspected", count >= 2)
            put("indicator_count", count)
            put("confidence", when {
                count >= 3 -> "high"
                count == 2 -> "medium"
                count == 1 -> "low"
                else -> "none"
            })
        }
    }
}