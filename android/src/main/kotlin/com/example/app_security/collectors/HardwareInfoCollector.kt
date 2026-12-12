// package com.example.app_security.collectors

// import android.app.ActivityManager
// import android.content.Context
// import android.os.Build
// import android.os.Environment
// import android.os.StatFs
// import org.json.JSONArray
// import org.json.JSONObject

// class HardwareInfoCollector(private val context: Context) {
//     fun collect(): JSONObject {
//         val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
//         val memoryInfo = ActivityManager.MemoryInfo()
//         activityManager.getMemoryInfo(memoryInfo)
//         val statFs = StatFs(Environment.getDataDirectory().path)

//         return JSONObject().apply {
//             put("cpu_cores", Runtime.getRuntime().availableProcessors())
//             put("supported_abis", JSONArray(Build.SUPPORTED_ABIS.toList()))
//             put("total_memory_bytes", memoryInfo.totalMem)
//             put("available_memory_bytes", memoryInfo.availMem)
//             put("low_memory", memoryInfo.lowMemory)
//             put("internal_total_bytes", statFs.totalBytes)
//             put("internal_available_bytes", statFs.availableBytes)
//         }
//     }
// }




package com.example.app_security.collectors

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.StatFs
import org.json.JSONArray
import org.json.JSONObject

class HardwareInfoCollector(private val context: Context) {
    fun collect(): JSONObject {
        val activityManager = context.getSystemService(
            Context.ACTIVITY_SERVICE
        ) as ActivityManager

        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)

        val statFs = StatFs(Environment.getDataDirectory().path)

        return JSONObject().apply {
            put("cpu_cores", Runtime.getRuntime().availableProcessors())
            put("supported_abis", JSONArray(Build.SUPPORTED_ABIS.toList()))
            put("total_memory_bytes", memoryInfo.totalMem)
            put("available_memory_bytes", memoryInfo.availMem)
            put("low_memory", memoryInfo.lowMemory)
            put("internal_total_bytes", statFs.totalBytes)
            put("internal_available_bytes", statFs.availableBytes)
        }
    }
}