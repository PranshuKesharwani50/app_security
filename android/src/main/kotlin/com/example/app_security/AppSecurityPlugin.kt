// package com.example.app_security

// import android.os.Build
// import io.flutter.embedding.engine.plugins.FlutterPlugin

// class AppSecurityPlugin : FlutterPlugin, AppSecurityPluginApi {
//     private lateinit var dataCollector: DataCollector

//     override fun onAttachedToEngine(
//         binding: FlutterPlugin.FlutterPluginBinding
//     ) {
//         dataCollector = DataCollector(binding.applicationContext)
//         AppSecurityPluginApi.setUp(binding.binaryMessenger, this)
//     }

//     override fun onDetachedFromEngine(
//         binding: FlutterPlugin.FlutterPluginBinding
//     ) {
//         if (::dataCollector.isInitialized) {
//             dataCollector.stopRuntimeMonitoring()
//         }
//         AppSecurityPluginApi.setUp(binding.binaryMessenger, null)
//     }

//     override fun getPlatformVersion(): String {
//         return "Android ${Build.VERSION.RELEASE}"
//     }

//     override suspend fun initialize(route: String): String {
//         return dataCollector.collect(route)
//     }
// }





package com.example.app_security

import android.os.Build
import io.flutter.embedding.engine.plugins.FlutterPlugin

class AppSecurityPlugin : FlutterPlugin, AppSecurityPluginApi {
    private lateinit var dataCollector: DataCollector

    override fun onAttachedToEngine(
        binding: FlutterPlugin.FlutterPluginBinding
    ) {
        dataCollector = DataCollector(binding.applicationContext)
        AppSecurityPluginApi.setUp(binding.binaryMessenger, this)
    }

    override fun onDetachedFromEngine(
        binding: FlutterPlugin.FlutterPluginBinding
    ) {
        if (::dataCollector.isInitialized) {
            dataCollector.stopRuntimeMonitoring()
        }
        AppSecurityPluginApi.setUp(binding.binaryMessenger, null)
    }

    override fun getPlatformVersion(): String {
        return "Android ${Build.VERSION.RELEASE}"
    }

    override suspend fun initialize(route: String): String {
        return dataCollector.collect(route)
    }
}