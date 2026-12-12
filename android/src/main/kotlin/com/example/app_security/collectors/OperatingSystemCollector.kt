// package com.example.app_security.collectors

// import android.os.Build
// import org.json.JSONObject

// class OperatingSystemCollector {
//     fun collect(): JSONObject {
//         return JSONObject().apply {
//             put("name", "Android")
//             put("version", Build.VERSION.RELEASE)
//             put("sdk_int", Build.VERSION.SDK_INT)
//             put("security_patch", Build.VERSION.SECURITY_PATCH)
//             put("incremental", Build.VERSION.INCREMENTAL)
//             put("codename", Build.VERSION.CODENAME)
//             put("preview_sdk_int", Build.VERSION.PREVIEW_SDK_INT)
//         }
//     }
// }




package com.example.app_security.collectors

import android.os.Build
import org.json.JSONObject

class OperatingSystemCollector {
    fun collect(): JSONObject {
        return JSONObject().apply {
            put("name", "Android")
            put("version", Build.VERSION.RELEASE)
            put("sdk_int", Build.VERSION.SDK_INT)
            put("security_patch", Build.VERSION.SECURITY_PATCH)
            put("incremental", Build.VERSION.INCREMENTAL)
            put("codename", Build.VERSION.CODENAME)
            put("preview_sdk_int", Build.VERSION.PREVIEW_SDK_INT)
        }
    }
}