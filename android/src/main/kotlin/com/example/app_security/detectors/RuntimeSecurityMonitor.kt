// package com.example.app_security.detectors

// import android.content.Context
// import android.os.Handler
// import android.os.Looper
// import com.example.app_security.network.RuntimeReportClient
// import org.json.JSONObject
// import java.util.concurrent.Executors
// import java.util.concurrent.ScheduledExecutorService
// import java.util.concurrent.TimeUnit
// import java.util.concurrent.atomic.AtomicBoolean
// import java.util.concurrent.atomic.AtomicReference

// class RuntimeSecurityMonitor(
//     private val context: Context,
//     private val reportClient: RuntimeReportClient,
//     private val lightweightIntervalSeconds: Long = 30L,
//     private val advancedIntervalSeconds: Long = 300L,
//     private val onDetection: ((JSONObject) -> Unit)? = null,
//     private val onReportError: ((Exception) -> Unit)? = null
// ) {
//     private val monitorExecutor: ScheduledExecutorService =
//         Executors.newSingleThreadScheduledExecutor()

//     private val reportExecutor: ScheduledExecutorService =
//         Executors.newSingleThreadScheduledExecutor()

//     private val running = AtomicBoolean(false)
//     private val reporting = AtomicBoolean(false)
//     private val latestSnapshot = AtomicReference(JSONObject())

//     @Volatile
//     private var lastAdvancedScan = 0L

//     @Volatile
//     private var lastReportAttempt = 0L

//     @Volatile
//     private var suspiciousPreviously = false

//     @Volatile
//     private var reportPending = false

//     private val mainHandler = Handler(Looper.getMainLooper())

//     private val rootDetector = RootDetector()
//     private val emulatorDetector = EmulatorDetector()
//     private val debuggerDetector = DebuggerDetector(context)
//     private val developerOptionsDetector = DeveloperOptionsDetector(context)
//     private val processMapsScanner = ProcessMapsScanner()
//     private val instrumentationDetector =
//         InstrumentationDetector(processMapsScanner)
//     private val reverseEngineeringDetector =
//         ReverseEngineeringDetector(processMapsScanner)
//     private val scrapingDetector =
//         ScrapingDetector(processMapsScanner)
//     private val runtimeTamperingDetector =
//         RuntimeTamperingDetector(processMapsScanner)

//     fun start() {
//         if (!running.compareAndSet(false, true)) return

//         monitorExecutor.scheduleWithFixedDelay(
//             {
//                 if (running.get()) {
//                     performScan()
//                 }
//             },
//             0,
//             lightweightIntervalSeconds,
//             TimeUnit.SECONDS
//         )
//     }

//     fun stop() {
//         if (!running.compareAndSet(true, false)) return
//         monitorExecutor.shutdownNow()
//         reportExecutor.shutdown()
//     }

//     fun isRunning(): Boolean = running.get()

//     fun getLatestSnapshot(): JSONObject {
//         return JSONObject(latestSnapshot.get().toString())
//     }

//     private fun performScan() {
//         try {
//             val now = System.currentTimeMillis()

//             val root = rootDetector.collect()
//             val emulator = emulatorDetector.collect()
//             val debugger = debuggerDetector.collect()
//             val developerOptions = developerOptionsDetector.collect()

//             val result = JSONObject().apply {
//                 put("timestamp", now)
//                 put("root_detection", root)
//                 put("emulator_detection", emulator)
//                 put("debugger_detection", debugger)
//                 put("developer_options", developerOptions)
//             }

//             val advancedScanDue =
//                 now - lastAdvancedScan >=
//                     TimeUnit.SECONDS.toMillis(advancedIntervalSeconds)

//             if (advancedScanDue) {
//                 collectAdvancedDetections(result)
//                 lastAdvancedScan = now
//             }

//             latestSnapshot.set(result)

//             val suspicious = hasSuspiciousActivity(result)

//             if (suspicious) {
//                 if (!suspiciousPreviously) {
//                     notifyDetection(result)
//                     reportPending = true
//                 }

//                 if (reportPending) {
//                     scheduleReport(now)
//                 }
//             } else {
//                 suspiciousPreviously = false
//                 reportPending = false
//             }

//             if (suspicious) {
//                 suspiciousPreviously = true
//             }
//         } catch (error: Exception) {
//             android.util.Log.e(
//                 "AppSecure",
//                 "Runtime security scan failed",
//                 error
//             )
//         }
//     }

//     private fun collectAdvancedDetections(result: JSONObject) {
//         val scan = processMapsScanner.scan()

//         result.put(
//             "instrumentation_detection",
//             instrumentationDetector.collectFrom(scan)
//         )
//         result.put(
//             "reverse_engineering_detection",
//             reverseEngineeringDetector.collectFrom(scan)
//         )
//         result.put(
//             "scraping_detection",
//             scrapingDetector.collectFrom(scan)
//         )
//         result.put(
//             "runtime_tampering_detection",
//             runtimeTamperingDetector.collectFrom(scan)
//         )
//     }

//     private fun scheduleReport(now: Long) {
//         if (!running.get()) return
//         if (!reporting.compareAndSet(false, true)) return

//         if (now - lastReportAttempt < TimeUnit.SECONDS.toMillis(60)) {
//             reporting.set(false)
//             return
//         }

//         lastReportAttempt = now

//         reportExecutor.execute {
//             try {
//                 reportClient.report()
//                 reportPending = false
//             } catch (error: Exception) {
//                 mainHandler.post {
//                     onReportError?.invoke(error)
//                 }
//                 android.util.Log.e(
//                     "AppSecure",
//                     "Runtime report failed",
//                     error
//                 )
//             } finally {
//                 reporting.set(false)
//             }
//         }
//     }

//     private fun notifyDetection(result: JSONObject) {
//         mainHandler.post {
//             onDetection?.invoke(JSONObject(result.toString()))
//         }
//     }

//     private fun hasSuspiciousActivity(result: JSONObject): Boolean {
//         return result.optJSONObject("root_detection")
//             ?.optBoolean("root_suspected", false) == true ||
//             result.optJSONObject("emulator_detection")
//                 ?.optBoolean("emulator_suspected", false) == true ||
//             result.optJSONObject("debugger_detection")
//                 ?.optBoolean("debugger_suspected", false) == true ||
//             result.optJSONObject("instrumentation_detection")
//                 ?.optBoolean("instrumentation_suspected", false) == true ||
//             result.optJSONObject("reverse_engineering_detection")
//                 ?.optBoolean("reverse_engineering_suspected", false) == true ||
//             result.optJSONObject("scraping_detection")
//                 ?.optBoolean("scraping_suspected", false) == true ||
//             result.optJSONObject("runtime_tampering_detection")
//                 ?.optBoolean("tampering_suspected", false) == true
//     }
// }





package com.example.app_security.detectors

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.example.app_security.network.RuntimeReportClient
import org.json.JSONObject
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

class RuntimeSecurityMonitor(
    private val context: Context,
    private val reportClient: RuntimeReportClient,
    private val lightweightIntervalSeconds: Long = 30L,
    private val advancedIntervalSeconds: Long = 300L,
    private val onDetection: ((JSONObject) -> Unit)? = null,
    private val onReportError: ((Exception) -> Unit)? = null
) {
    private val monitorExecutor: ScheduledExecutorService =
        Executors.newSingleThreadScheduledExecutor()

    private val reportExecutor: ScheduledExecutorService =
        Executors.newSingleThreadScheduledExecutor()

    private val running = AtomicBoolean(false)
    private val reporting = AtomicBoolean(false)
    private val latestSnapshot = AtomicReference(JSONObject())

    @Volatile
    private var lastAdvancedScan = 0L

    @Volatile
    private var lastReportAttempt = 0L

    @Volatile
    private var suspiciousPreviously = false

    @Volatile
    private var reportPending = false

    private val mainHandler = Handler(Looper.getMainLooper())

    private val rootDetector = RootDetector()
    private val emulatorDetector = EmulatorDetector()
    private val debuggerDetector = DebuggerDetector(context)
    private val developerOptionsDetector = DeveloperOptionsDetector(context)
    private val processMapsScanner = ProcessMapsScanner()
    private val instrumentationDetector =
        InstrumentationDetector(processMapsScanner)
    private val reverseEngineeringDetector =
        ReverseEngineeringDetector(processMapsScanner)
    private val scrapingDetector =
        ScrapingDetector(processMapsScanner)
    private val runtimeTamperingDetector =
        RuntimeTamperingDetector(processMapsScanner)

    fun start() {
        if (!running.compareAndSet(false, true)) return

        monitorExecutor.scheduleWithFixedDelay(
            {
                if (running.get()) {
                    performScan()
                }
            },
            0,
            lightweightIntervalSeconds,
            TimeUnit.SECONDS
        )
    }

    fun stop() {
        if (!running.compareAndSet(true, false)) return
        monitorExecutor.shutdownNow()
        reportExecutor.shutdown()
    }

    fun isRunning(): Boolean = running.get()

    fun getLatestSnapshot(): JSONObject {
        return JSONObject(latestSnapshot.get().toString())
    }

    private fun performScan() {
        try {
            val now = System.currentTimeMillis()

            val root = rootDetector.collect()
            val emulator = emulatorDetector.collect()
            val debugger = debuggerDetector.collect()
            val developerOptions = developerOptionsDetector.collect()

            val result = JSONObject().apply {
                put("timestamp", now)
                put("root_detection", root)
                put("emulator_detection", emulator)
                put("debugger_detection", debugger)
                put("developer_options", developerOptions)
            }

            val advancedScanDue =
                now - lastAdvancedScan >=
                    TimeUnit.SECONDS.toMillis(advancedIntervalSeconds)

            if (advancedScanDue) {
                collectAdvancedDetections(result)
                lastAdvancedScan = now
            }

            latestSnapshot.set(result)

            val suspicious = hasSuspiciousActivity(result)

            if (suspicious) {
                if (!suspiciousPreviously) {
                    notifyDetection(result)
                    reportPending = true
                }

                if (reportPending) {
                    scheduleReport(now)
                }
            } else {
                suspiciousPreviously = false
                reportPending = false
            }

            if (suspicious) {
                suspiciousPreviously = true
            }
        } catch (error: Exception) {
            mainHandler.post {
                onReportError?.invoke(error)
            }
        }
    }

    private fun collectAdvancedDetections(result: JSONObject) {
        val scan = processMapsScanner.scan()

        result.put(
            "instrumentation_detection",
            instrumentationDetector.collectFrom(scan)
        )
        result.put(
            "reverse_engineering_detection",
            reverseEngineeringDetector.collectFrom(scan)
        )
        result.put(
            "scraping_detection",
            scrapingDetector.collectFrom(scan)
        )
        result.put(
            "runtime_tampering_detection",
            runtimeTamperingDetector.collectFrom(scan)
        )
    }

    private fun scheduleReport(now: Long) {
        if (!running.get()) return
        if (!reporting.compareAndSet(false, true)) return

        if (now - lastReportAttempt < TimeUnit.SECONDS.toMillis(60)) {
            reporting.set(false)
            return
        }

        lastReportAttempt = now

        reportExecutor.execute {
            try {
                reportClient.report()
                reportPending = false
            } catch (error: Exception) {
                mainHandler.post {
                    onReportError?.invoke(error)
                }
            } finally {
                reporting.set(false)
            }
        }
    }

    private fun notifyDetection(result: JSONObject) {
        mainHandler.post {
            onDetection?.invoke(JSONObject(result.toString()))
        }
    }

    private fun hasSuspiciousActivity(result: JSONObject): Boolean {
        return result.optJSONObject("root_detection")
            ?.optBoolean("root_suspected", false) == true ||
            result.optJSONObject("emulator_detection")
                ?.optBoolean("emulator_suspected", false) == true ||
            result.optJSONObject("debugger_detection")
                ?.optBoolean("debugger_suspected", false) == true ||
            result.optJSONObject("instrumentation_detection")
                ?.optBoolean("instrumentation_suspected", false) == true ||
            result.optJSONObject("reverse_engineering_detection")
                ?.optBoolean("reverse_engineering_suspected", false) == true ||
            result.optJSONObject("scraping_detection")
                ?.optBoolean("scraping_suspected", false) == true ||
            result.optJSONObject("runtime_tampering_detection")
                ?.optBoolean("tampering_suspected", false) == true
    }
}