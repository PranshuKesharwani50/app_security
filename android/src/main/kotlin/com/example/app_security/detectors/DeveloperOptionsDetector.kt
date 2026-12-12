// package com.example.app_security.detectors
// import android.content.Context
// import android.provider.Settings
// import org.json.JSONObject

// class DeveloperOptionsDetector(private val context: Context) {
//     fun collect(): JSONObject {
//         val developerOptions = try {
//             Settings.Global.getInt(
//                 context.contentResolver,
//                 Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
//                 0
//             ) == 1
//         } catch (_: Exception) {
//             false
//         }
//         val adbEnabled = try {
//             Settings.Global.getInt(
//                 context.contentResolver,
//                 Settings.Global.ADB_ENABLED,
//                 0
//             ) == 1
//         } catch (_: Exception) {
//             false
//         }
//         return JSONObject().apply {
//             put("developer_options_enabled", developerOptions)
//             put("adb_enabled", adbEnabled)
//         }
//     }
// }




package com.example.app_security.detectors

import android.content.Context
import android.provider.Settings
import org.json.JSONObject

class DeveloperOptionsDetector(private val context: Context) {
    fun collect(): JSONObject {
        val developerOptions = try {
            Settings.Global.getInt(
                context.contentResolver,
                Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
                0
            ) == 1
        } catch (_: Exception) {
            false
        }
        val adbEnabled = try {
            Settings.Global.getInt(
                context.contentResolver,
                Settings.Global.ADB_ENABLED,
                0
            ) == 1
        } catch (_: Exception) {
            false
        }
        return JSONObject().apply {
            put("developer_options_enabled", developerOptions)
            put("adb_enabled", adbEnabled)
        }
    }
}