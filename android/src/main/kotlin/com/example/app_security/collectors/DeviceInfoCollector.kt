// package com.example.app_security.collectors

// import android.content.Context
// import android.os.Build
// import android.provider.Settings
// import org.json.JSONObject

// class DeviceInfoCollector(private val context: Context) {
//     fun collect(): JSONObject {
//         return JSONObject().apply {
//             put("android_id", Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID))
//             put("manufacturer", Build.MANUFACTURER)
//             put("brand", Build.BRAND)
//             put("model", Build.MODEL)
//             put("device", Build.DEVICE)
//             put("product", Build.PRODUCT)
//             put("fingerprint", Build.FINGERPRINT)
//             put("board", Build.BOARD)
//             put("bootloader", Build.BOOTLOADER)
//             put("hardware", Build.HARDWARE)
//             put("display", Build.DISPLAY)
//             put("host", Build.HOST)
//             put("tags", Build.TAGS)
//             put("type", Build.TYPE)
//             put("user", Build.USER)
//         }
//     }
// }




package com.example.app_security.collectors

import android.content.Context
import android.os.Build
import android.provider.Settings
import org.json.JSONObject

class DeviceInfoCollector(private val context: Context) {
    fun collect(): JSONObject {
        return JSONObject().apply {
            put(
                "android_id",
                Settings.Secure.getString(
                    context.contentResolver,
                    Settings.Secure.ANDROID_ID
                )
            )
            put("manufacturer", Build.MANUFACTURER)
            put("brand", Build.BRAND)
            put("model", Build.MODEL)
            put("device", Build.DEVICE)
            put("product", Build.PRODUCT)
            put("fingerprint", Build.FINGERPRINT)
            put("board", Build.BOARD)
            put("bootloader", Build.BOOTLOADER)
            put("hardware", Build.HARDWARE)
            put("display", Build.DISPLAY)
            put("host", Build.HOST)
            put("tags", Build.TAGS)
            put("type", Build.TYPE)
            put("user", Build.USER)
        }
    }
}