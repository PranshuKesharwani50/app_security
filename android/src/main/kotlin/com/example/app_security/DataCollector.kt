// package com.example.app_security

// import android.content.Context
// import android.content.pm.PackageManager
// import android.os.Build
// import android.util.Base64
// import com.example.app_security.collectors.AdvertisingInfoCollector
// import com.example.app_security.collectors.ApplicationInfoCollector
// import com.example.app_security.collectors.ApplicationIntegrityCollector
// import com.example.app_security.collectors.DeviceInfoCollector
// import com.example.app_security.collectors.HardwareInfoCollector
// import com.example.app_security.collectors.NetworkInfoCollector
// import com.example.app_security.collectors.OperatingSystemCollector
// import com.example.app_security.crypto.DeviceIdStorage
// import com.example.app_security.crypto.StreamingEncryption
// import com.example.app_security.detectors.DebuggerDetector
// import com.example.app_security.detectors.DeveloperOptionsDetector
// import com.example.app_security.detectors.EmulatorDetector
// import com.example.app_security.detectors.InstrumentationDetector
// import com.example.app_security.detectors.ProcessMapsScanner
// import com.example.app_security.detectors.ReverseEngineeringDetector
// import com.example.app_security.detectors.RootDetector
// import com.example.app_security.detectors.RuntimeSecurityMonitor
// import com.example.app_security.detectors.RuntimeTamperingDetector
// import com.example.app_security.detectors.ScrapingDetector
// import com.example.app_security.network.HttpClient
// import com.example.app_security.network.RegistrationClient
// import com.example.app_security.network.RuntimeReportClient
// import com.example.app_security.network.VerificationClient
// import java.io.BufferedWriter
// import java.io.OutputStream
// import java.io.OutputStreamWriter
// import java.net.URI
// import java.security.KeyFactory
// import java.security.PublicKey
// import java.security.spec.X509EncodedKeySpec
// import java.util.concurrent.atomic.AtomicReference
// import kotlinx.coroutines.Dispatchers
// import kotlinx.coroutines.withContext
// import org.json.JSONObject

// class DataCollector(context: Context) {
//     companion object {
//         private const val REGISTRATION_URL =
//             "https://appsecurity.shukwani.com/api/app/register_device"
//         private const val PUBLIC_KEY_ASSET = "appsecure_public.pem"
//     }

//     private val appContext = context.applicationContext
//     private val httpClient = HttpClient()
//     private val deviceIdStorage = DeviceIdStorage(appContext)

//     private val deviceInfoCollector = DeviceInfoCollector(appContext)
//     private val hardwareInfoCollector = HardwareInfoCollector(appContext)
//     private val operatingSystemCollector = OperatingSystemCollector()
//     private val applicationInfoCollector = ApplicationInfoCollector(appContext)
//     private val applicationIntegrityCollector =
//         ApplicationIntegrityCollector(appContext)
//     private val networkInfoCollector = NetworkInfoCollector(appContext)
//     private val advertisingInfoCollector =
//         AdvertisingInfoCollector(appContext)

//     private val rootDetector = RootDetector()
//     private val emulatorDetector = EmulatorDetector()
//     private val debuggerDetector = DebuggerDetector(appContext)
//     private val developerOptionsDetector =
//         DeveloperOptionsDetector(appContext)

//     private val processMapsScanner = ProcessMapsScanner()

//     private val instrumentationDetector =
//         InstrumentationDetector(processMapsScanner)

//     private val reverseEngineeringDetector =
//         ReverseEngineeringDetector(processMapsScanner)

//     private val scrapingDetector =
//         ScrapingDetector(processMapsScanner)

//     private val runtimeTamperingDetector =
//         RuntimeTamperingDetector(processMapsScanner)

//     private val runtimeMonitor =
//         AtomicReference<RuntimeSecurityMonitor?>(null)

//     suspend fun collect(route: String): String =
//         withContext(Dispatchers.IO) {
//             validateRoute(route)

//             val (apiKey, projectId) = getCredentials()

//             val encryption = StreamingEncryption(
//                 loadServerPublicKey()
//             )

//             val advertisingInfo = advertisingInfoCollector.collect()

//             val registrationClient = RegistrationClient(
//                 httpClient = httpClient,
//                 registrationUrl = REGISTRATION_URL,
//                 apiKey = apiKey,
//                 projectId = projectId,
//                 encryption = encryption
//             )

//             val registration = registrationClient.register {
//                 encryptedPlaintextOutput ->
//                 writeSecurityReport(
//                     encryptedPlaintextOutput,
//                     advertisingInfo
//                 )
//             }

//             deviceIdStorage.saveDeviceId(registration.deviceId)

//             startRuntimeMonitoring(apiKey, projectId)

//             VerificationClient(httpClient).verify(
//                 route,
//                 registration.token
//             )
//         }

//     private fun writeSecurityReport(
//         output: OutputStream,
//         advertisingInfo: JSONObject
//     ) {
//         val writer = BufferedWriter(
//             OutputStreamWriter(output, Charsets.UTF_8),
//             8192
//         )

//         writer.write("{")

//         var first = true

//         fun section(name: String, value: JSONObject) {
//             if (!first) {
//                 writer.write(",")
//             }

//             first = false

//             writer.write(JSONObject.quote(name))
//             writer.write(":")
//             writer.write(value.toString())
//             writer.flush()
//         }

//         section("device_info", deviceInfoCollector.collect())
//         section("hardware_info", hardwareInfoCollector.collect())
//         section("operating_system", operatingSystemCollector.collect())
//         section("application_info", applicationInfoCollector.collect())
//         section(
//             "application_integrity",
//             applicationIntegrityCollector.collect()
//         )
//         section("network_info", networkInfoCollector.collect())
//         section("advertising_info", advertisingInfo)

//         section("root_detection", rootDetector.collect())
//         section("emulator_detection", emulatorDetector.collect())
//         section("debugger_detection", debuggerDetector.collect())
//         section(
//             "developer_options",
//             developerOptionsDetector.collect()
//         )

//         val processMaps = processMapsScanner.scan()

//         section(
//             "instrumentation_detection",
//             instrumentationDetector.collectFrom(processMaps)
//         )

//         section(
//             "reverse_engineering_detection",
//             reverseEngineeringDetector.collectFrom(processMaps)
//         )

//         section(
//             "scraping_detection",
//             scrapingDetector.collectFrom(processMaps)
//         )

//         section(
//             "runtime_tampering",
//             runtimeTamperingDetector.collectFrom(processMaps)
//         )

//         writer.write("}")
//         writer.flush()
//     }

//     private fun getCredentials(): Pair<String, String> {
//         val appInfo =
//             if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//                 appContext.packageManager.getApplicationInfo(
//                     appContext.packageName,
//                     PackageManager.ApplicationInfoFlags.of(
//                         PackageManager.GET_META_DATA.toLong()
//                     )
//                 )
//             } else {
//                 @Suppress("DEPRECATION")
//                 appContext.packageManager.getApplicationInfo(
//                     appContext.packageName,
//                     PackageManager.GET_META_DATA
//                 )
//             }

//         val apiKey =
//             appInfo.metaData?.get("APP_SECURITY_API_KEY")?.toString()

//         val projectId =
//             appInfo.metaData?.get("APP_SECURITY_PROJECT_ID")?.toString()

//         require(!apiKey.isNullOrBlank()) {
//             "APP_SECURITY_API_KEY is missing from AndroidManifest.xml"
//         }

//         require(!projectId.isNullOrBlank()) {
//             "APP_SECURITY_PROJECT_ID is missing from AndroidManifest.xml"
//         }

//         return apiKey to projectId
//     }

//     private fun loadServerPublicKey(): PublicKey {
//         val pem = appContext.assets.open(PUBLIC_KEY_ASSET).bufferedReader().use {
//             it.readText()
//         }

//         val encoded = pem
//             .replace("-----BEGIN PUBLIC KEY-----", "")
//             .replace("-----END PUBLIC KEY-----", "")
//             .replace(Regex("\\s"), "")

//         require(encoded.isNotBlank()) {
//             "AppSecure public key is empty"
//         }

//         val keyBytes = Base64.decode(
//             encoded,
//             Base64.DEFAULT
//         )

//         return KeyFactory.getInstance("RSA").generatePublic(
//             X509EncodedKeySpec(keyBytes)
//         )
//     }

//     private fun validateRoute(route: String) {
//         val uri = try {
//             URI(route)
//         } catch (_: Exception) {
//             throw IllegalArgumentException("Invalid verification route")
//         }

//         require(uri.scheme.equals("https", ignoreCase = true)) {
//             "Verification route must use HTTPS"
//         }

//         require(!uri.host.isNullOrBlank()) {
//             "Verification route must contain a valid host"
//         }

//         require(uri.userInfo == null && uri.fragment == null) {
//             "Verification route must not contain credentials or a fragment"
//         }
//     }

//     private fun startRuntimeMonitoring(
//         apiKey: String,
//         projectId: String
//     ) {
//         synchronized(runtimeMonitor) {
//             if (runtimeMonitor.get() != null) return

//             val reportClient = RuntimeReportClient(
//                 context = appContext,
//                 httpClient = httpClient,
//                 apiKey = apiKey,
//                 projectId = projectId
//             )

//             val monitor = RuntimeSecurityMonitor(
//                 context = appContext,
//                 reportClient = reportClient
//             )

//             runtimeMonitor.set(monitor)
//             monitor.start()
//         }
//     }

//     fun stopRuntimeMonitoring() {
//         runtimeMonitor.getAndSet(null)?.stop()
//     }
// }





package com.example.app_security

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Base64
import com.example.app_security.collectors.AdvertisingInfoCollector
import com.example.app_security.collectors.ApplicationInfoCollector
import com.example.app_security.collectors.ApplicationIntegrityCollector
import com.example.app_security.collectors.DeviceInfoCollector
import com.example.app_security.collectors.HardwareInfoCollector
import com.example.app_security.collectors.NetworkInfoCollector
import com.example.app_security.collectors.OperatingSystemCollector
import com.example.app_security.crypto.DeviceIdStorage
import com.example.app_security.crypto.StreamingEncryption
import com.example.app_security.detectors.DebuggerDetector
import com.example.app_security.detectors.DeveloperOptionsDetector
import com.example.app_security.detectors.EmulatorDetector
import com.example.app_security.detectors.InstrumentationDetector
import com.example.app_security.detectors.ProcessMapsScanner
import com.example.app_security.detectors.ReverseEngineeringDetector
import com.example.app_security.detectors.RootDetector
import com.example.app_security.detectors.RuntimeSecurityMonitor
import com.example.app_security.detectors.RuntimeTamperingDetector
import com.example.app_security.detectors.ScrapingDetector
import com.example.app_security.network.HttpClient
import com.example.app_security.network.RegistrationClient
import com.example.app_security.network.RuntimeReportClient
import com.example.app_security.network.VerificationClient
import java.io.BufferedWriter
import java.io.OutputStream
import java.io.OutputStreamWriter
import java.net.URI
import java.security.KeyFactory
import java.security.PublicKey
import java.security.spec.X509EncodedKeySpec
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class DataCollector(context: Context) {
    companion object {
        private const val REGISTRATION_URL =
            "https://appsecurity.shukwani.com/api/app/register_device"
        private const val PUBLIC_KEY_ASSET = "appsecure_public.pem"
    }

    private val appContext = context.applicationContext
    private val httpClient = HttpClient()
    private val deviceIdStorage = DeviceIdStorage(appContext)

    private val deviceInfoCollector = DeviceInfoCollector(appContext)
    private val hardwareInfoCollector = HardwareInfoCollector(appContext)
    private val operatingSystemCollector = OperatingSystemCollector()
    private val applicationInfoCollector = ApplicationInfoCollector(appContext)
    private val applicationIntegrityCollector =
        ApplicationIntegrityCollector(appContext)
    private val networkInfoCollector = NetworkInfoCollector(appContext)
    private val advertisingInfoCollector =
        AdvertisingInfoCollector(appContext)

    private val rootDetector = RootDetector()
    private val emulatorDetector = EmulatorDetector()
    private val debuggerDetector = DebuggerDetector(appContext)
    private val developerOptionsDetector =
        DeveloperOptionsDetector(appContext)

    private val processMapsScanner = ProcessMapsScanner()

    private val instrumentationDetector =
        InstrumentationDetector(processMapsScanner)

    private val reverseEngineeringDetector =
        ReverseEngineeringDetector(processMapsScanner)

    private val scrapingDetector =
        ScrapingDetector(processMapsScanner)

    private val runtimeTamperingDetector =
        RuntimeTamperingDetector(processMapsScanner)

    private val runtimeMonitor =
        AtomicReference<RuntimeSecurityMonitor?>(null)

    suspend fun collect(route: String): String =
        withContext(Dispatchers.IO) {
            validateRoute(route)

            val (apiKey, projectId) = getCredentials()

            val encryption = StreamingEncryption(
                loadServerPublicKey()
            )

            val advertisingInfo = advertisingInfoCollector.collect()

            val registrationClient = RegistrationClient(
                httpClient = httpClient,
                registrationUrl = REGISTRATION_URL,
                apiKey = apiKey,
                projectId = projectId,
                encryption = encryption
            )

            val registration = registrationClient.register {
                encryptedPlaintextOutput ->
                writeSecurityReport(
                    encryptedPlaintextOutput,
                    advertisingInfo
                )
            }

            deviceIdStorage.saveDeviceId(registration.deviceId)

            startRuntimeMonitoring(apiKey, projectId)

            VerificationClient(httpClient).verify(
                route,
                registration.token
            )
        }

    private fun writeSecurityReport(
        output: OutputStream,
        advertisingInfo: JSONObject
    ) {
        val writer = BufferedWriter(
            OutputStreamWriter(output, Charsets.UTF_8),
            8192
        )

        writer.write("{")

        var first = true

        fun section(name: String, value: JSONObject) {
            if (!first) {
                writer.write(",")
            }

            first = false

            writer.write(JSONObject.quote(name))
            writer.write(":")
            writer.write(value.toString())
            writer.flush()
        }

        section("device_info", deviceInfoCollector.collect())
        section("hardware_info", hardwareInfoCollector.collect())
        section("operating_system", operatingSystemCollector.collect())
        section("application_info", applicationInfoCollector.collect())
        section(
            "application_integrity",
            applicationIntegrityCollector.collect()
        )
        section("network_info", networkInfoCollector.collect())
        section("advertising_info", advertisingInfo)

        section("root_detection", rootDetector.collect())
        section("emulator_detection", emulatorDetector.collect())
        section("debugger_detection", debuggerDetector.collect())
        section(
            "developer_options",
            developerOptionsDetector.collect()
        )

        val processMaps = processMapsScanner.scan()

        section(
            "instrumentation_detection",
            instrumentationDetector.collectFrom(processMaps)
        )

        section(
            "reverse_engineering_detection",
            reverseEngineeringDetector.collectFrom(processMaps)
        )

        section(
            "scraping_detection",
            scrapingDetector.collectFrom(processMaps)
        )

        section(
            "runtime_tampering",
            runtimeTamperingDetector.collectFrom(processMaps)
        )

        writer.write("}")
        writer.flush()
    }

    private fun getCredentials(): Pair<String, String> {
        val appInfo =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                appContext.packageManager.getApplicationInfo(
                    appContext.packageName,
                    PackageManager.ApplicationInfoFlags.of(
                        PackageManager.GET_META_DATA.toLong()
                    )
                )
            } else {
                @Suppress("DEPRECATION")
                appContext.packageManager.getApplicationInfo(
                    appContext.packageName,
                    PackageManager.GET_META_DATA
                )
            }

        val apiKey =
            appInfo.metaData?.get("APP_SECURITY_API_KEY")?.toString()

        val projectId =
            appInfo.metaData?.get("APP_SECURITY_PROJECT_ID")?.toString()

        require(!apiKey.isNullOrBlank()) {
            "APP_SECURITY_API_KEY is missing from AndroidManifest.xml"
        }

        require(!projectId.isNullOrBlank()) {
            "APP_SECURITY_PROJECT_ID is missing from AndroidManifest.xml"
        }

        return apiKey to projectId
    }

    private fun loadServerPublicKey(): PublicKey {
        val pem = appContext.assets.open(PUBLIC_KEY_ASSET).bufferedReader().use {
            it.readText()
        }

        val encoded = pem
            .replace("-----BEGIN PUBLIC KEY-----", "")
            .replace("-----END PUBLIC KEY-----", "")
            .replace(Regex("\\s"), "")

        require(encoded.isNotBlank()) {
            "AppSecure public key is empty"
        }

        val keyBytes = Base64.decode(
            encoded,
            Base64.DEFAULT
        )

        return KeyFactory.getInstance("RSA").generatePublic(
            X509EncodedKeySpec(keyBytes)
        )
    }

    private fun validateRoute(route: String) {
        val uri = try {
            URI(route)
        } catch (_: Exception) {
            throw IllegalArgumentException("Invalid verification route")
        }

        require(uri.scheme.equals("https", ignoreCase = true)) {
            "Verification route must use HTTPS"
        }

        require(!uri.host.isNullOrBlank()) {
            "Verification route must contain a valid host"
        }

        require(uri.userInfo == null && uri.fragment == null) {
            "Verification route must not contain credentials or a fragment"
        }
    }

    private fun startRuntimeMonitoring(
        apiKey: String,
        projectId: String
    ) {
        synchronized(runtimeMonitor) {
            if (runtimeMonitor.get() != null) return

            val reportClient = RuntimeReportClient(
                context = appContext,
                httpClient = httpClient,
                apiKey = apiKey,
                projectId = projectId
            )

            val monitor = RuntimeSecurityMonitor(
                context = appContext,
                reportClient = reportClient
            )

            runtimeMonitor.set(monitor)
            monitor.start()
        }
    }

    fun stopRuntimeMonitoring() {
        runtimeMonitor.getAndSet(null)?.stop()
    }
}