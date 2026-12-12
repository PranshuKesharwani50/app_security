// package com.example.app_security.detectors
// import android.content.Context
// import android.content.pm.ApplicationInfo
// import android.os.Debug
// import org.json.JSONObject
// import java.io.File

// class DebuggerDetector(private val context: Context) {
//     fun collect(): JSONObject {
//         val debuggerConnected = Debug.isDebuggerConnected()
//         val waitingForDebugger = Debug.waitingForDebugger()
//         val appDebuggable =
//             context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
//         val tracerPid = try {
//             val status = File("/proc/self/status").readText()
//             val line = status.lines().firstOrNull { it.startsWith("TracerPid:") }
//             line?.substringAfter(":")?.trim()?.toIntOrNull() ?: 0
//         } catch (_: Exception) {
//             0
//         }
//         return JSONObject().apply {
//             put("debugger_connected", debuggerConnected)
//             put("waiting_for_debugger", waitingForDebugger)
//             put("app_debuggable", appDebuggable)
//             put("tracer_pid", tracerPid)
//             put(
//                 "debugger_suspected",
//                 debuggerConnected || waitingForDebugger || tracerPid > 0
//             )
//         }
//     }
// }




package com.example.app_security.detectors

import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Debug
import org.json.JSONObject
import java.io.File

class DebuggerDetector(private val context: Context) {
    fun collect(): JSONObject {
        val debuggerConnected = Debug.isDebuggerConnected()
        val waitingForDebugger = Debug.waitingForDebugger()
        val appDebuggable =
            context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
        val tracerPid = try {
            val status = File("/proc/self/status").readText()
            val line = status.lines().firstOrNull { it.startsWith("TracerPid:") }
            line?.substringAfter(":")?.trim()?.toIntOrNull() ?: 0
        } catch (_: Exception) {
            0
        }
        return JSONObject().apply {
            put("debugger_connected", debuggerConnected)
            put("waiting_for_debugger", waitingForDebugger)
            put("app_debuggable", appDebuggable)
            put("tracer_pid", tracerPid)
            put(
                "debugger_suspected",
                debuggerConnected || waitingForDebugger || tracerPid > 0
            )
        }
    }
}