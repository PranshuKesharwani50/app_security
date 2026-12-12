// package com.example.app_security.detectors
// import org.json.JSONArray
// import org.json.JSONObject
// import java.io.File
// import android.os.Build

// class RootDetector {
//     fun collect(): JSONObject {
//         val paths = listOf(
//             "/system/bin/su",
//             "/system/xbin/su",
//             "/sbin/su",
//             "/system/app/Superuser.apk",
//             "/system/app/SuperSU.apk",
//             "/system/xbin/daemonsu",
//             "/data/adb/magisk",
//             "/data/adb/modules",
//             "/sbin/.magisk",
//             "/debug_ramdisk"
//         )
//         val detectedPaths = JSONArray()
//         var strongRootIndicator = false
//         paths.forEach { path ->
//             if (File(path).exists()) {
//                 detectedPaths.put(path)
//                 if (path != "/debug_ramdisk") strongRootIndicator = true
//             }
//         }
//         val testKeys = Build.TAGS?.contains("test-keys") == true
//         val rootSuspected = strongRootIndicator || testKeys
//         return JSONObject().apply {
//             put("root_paths_detected", detectedPaths)
//             put("test_keys", testKeys)
//             put("root_suspected", rootSuspected)
//             put("confidence", when {
//                 strongRootIndicator -> "high"
//                 testKeys -> "medium"
//                 detectedPaths.length() > 0 -> "low"
//                 else -> "none"
//             })
//         }
//     }
// }







package com.example.app_security.detectors

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import android.os.Build

class RootDetector {
    fun collect(): JSONObject {
        val paths = listOf(
            "/system/bin/su",
            "/system/xbin/su",
            "/sbin/su",
            "/system/app/Superuser.apk",
            "/system/app/SuperSU.apk",
            "/system/xbin/daemonsu",
            "/data/adb/magisk",
            "/data/adb/modules",
            "/sbin/.magisk",
            "/debug_ramdisk"
        )
        val detectedPaths = JSONArray()
        var strongRootIndicator = false
        paths.forEach { path ->
            if (File(path).exists()) {
                detectedPaths.put(path)
                if (path != "/debug_ramdisk") strongRootIndicator = true
            }
        }
        val testKeys = Build.TAGS?.contains("test-keys") == true
        val rootSuspected = strongRootIndicator || testKeys
        return JSONObject().apply {
            put("root_paths_detected", detectedPaths)
            put("test_keys", testKeys)
            put("root_suspected", rootSuspected)
            put("confidence", when {
                strongRootIndicator -> "high"
                testKeys -> "medium"
                detectedPaths.length() > 0 -> "low"
                else -> "none"
            })
        }
    }
}