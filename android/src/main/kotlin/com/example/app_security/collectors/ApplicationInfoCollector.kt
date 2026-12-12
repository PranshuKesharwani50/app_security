// package com.example.app_security.collectors

// import android.content.Context
// import android.content.pm.ApplicationInfo
// import android.content.pm.PackageInfo
// import android.content.pm.PackageManager
// import android.os.Build
// import org.json.JSONObject
// import java.io.File
// import java.text.SimpleDateFormat
// import java.util.Date
// import java.util.Locale
// import java.util.TimeZone

// class ApplicationInfoCollector(private val context: Context) {

//     fun collect(): JSONObject {
//         val packageManager = context.packageManager
//         val packageInfo = getPackageInfo()
//         val appInfo = packageInfo.applicationInfo
//         val flags = appInfo?.flags ?: 0
//         val sourceFile = File(appInfo?.sourceDir ?: "")
//         val installSource = collectInstallationSource(packageManager)

//         return JSONObject().apply {
//             put("package_name", context.packageName)
//             put("version_name", packageInfo.versionName ?: JSONObject.NULL)

//             put(
//                 "version_code",
//                 if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
//                     packageInfo.longVersionCode
//                 } else {
//                     @Suppress("DEPRECATION")
//                     packageInfo.versionCode
//                 }
//             )

//             put("target_sdk", appInfo?.targetSdkVersion ?: 0)

//             put(
//                 "min_sdk",
//                 if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
//                     appInfo?.minSdkVersion ?: 0
//                 } else {
//                     JSONObject.NULL
//                 }
//             )

//             put("debuggable", flags and ApplicationInfo.FLAG_DEBUGGABLE != 0)
//             put("system_app", flags and ApplicationInfo.FLAG_SYSTEM != 0)
//             put("test_only", flags and ApplicationInfo.FLAG_TEST_ONLY != 0)

//             put("first_install_time", packageInfo.firstInstallTime)
//             put("last_update_time", packageInfo.lastUpdateTime)
//             put("first_install_date", formatDate(packageInfo.firstInstallTime))
//             put("last_update_date", formatDate(packageInfo.lastUpdateTime))

//             put("source_dir", appInfo?.sourceDir ?: JSONObject.NULL)
//             put("data_dir", appInfo?.dataDir ?: JSONObject.NULL)
//             put("native_library_dir", appInfo?.nativeLibraryDir ?: JSONObject.NULL)

//             put("apk_size_bytes", if (sourceFile.exists()) sourceFile.length() else 0)
//             put("installation_source", installSource)
//         }
//     }

//     private fun collectInstallationSource(packageManager: PackageManager): JSONObject {
//         val result = JSONObject()

//         try {
//             if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//                 val info = packageManager.getInstallSourceInfo(context.packageName)

//                 result.put("installing_package", info.installingPackageName)
//                 result.put("initiating_package", info.initiatingPackageName)
//                 result.put("originating_package", info.originatingPackageName)

//                 if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//                     result.put("package_source", info.packageSource)
//                 }

//                 result.put(
//                     "source_name",
//                     when (info.installingPackageName) {
//                         "com.android.vending" -> "google_play"
//                         "com.google.android.packageinstaller" -> "package_installer"
//                         "com.android.packageinstaller" -> "package_installer"
//                         else -> "other"
//                     }
//                 )
//             } else {
//                 @Suppress("DEPRECATION")
//                 val installer = packageManager.getInstallerPackageName(context.packageName)

//                 result.put("installing_package", installer)

//                 result.put(
//                     "source_name",
//                     when (installer) {
//                         "com.android.vending" -> "google_play"
//                         "com.google.android.packageinstaller" -> "package_installer"
//                         "com.android.packageinstaller" -> "package_installer"
//                         null -> "unknown"
//                         else -> "other"
//                     }
//                 )
//             }
//         } catch (e: Exception) {
//             result.put("source_name", "unknown")
//             result.put("error", e.message ?: "Unable to determine installation source")
//         }

//         return result
//     }

//     private fun getPackageInfo(): PackageInfo {
//         return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//             context.packageManager.getPackageInfo(
//                 context.packageName,
//                 PackageManager.PackageInfoFlags.of(
//                     (PackageManager.GET_SIGNING_CERTIFICATES or
//                         PackageManager.GET_SIGNATURES).toLong()
//                 )
//             )
//         } else {
//             @Suppress("DEPRECATION")
//             context.packageManager.getPackageInfo(
//                 context.packageName,
//                 PackageManager.GET_SIGNING_CERTIFICATES or
//                     PackageManager.GET_SIGNATURES
//             )
//         }
//     }

//     private fun formatDate(timestamp: Long): String {
//         return SimpleDateFormat(
//             "yyyy-MM-dd'T'HH:mm:ss'Z'",
//             Locale.US
//         ).apply {
//             timeZone = TimeZone.getTimeZone("UTC")
//         }.format(Date(timestamp))
//     }
// }





package com.example.app_security.collectors

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class ApplicationInfoCollector(private val context: Context) {
    fun collect(): JSONObject {
        val packageManager = context.packageManager
        val packageInfo = getPackageInfo()
        val appInfo = packageInfo.applicationInfo
        val flags = appInfo?.flags ?: 0
        val sourceFile = File(appInfo?.sourceDir ?: "")
        val installSource = collectInstallationSource(packageManager)

        return JSONObject().apply {
            put("package_name", context.packageName)
            put("version_name", packageInfo.versionName ?: JSONObject.NULL)
            put(
                "version_code",
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    packageInfo.longVersionCode
                } else {
                    @Suppress("DEPRECATION")
                    packageInfo.versionCode
                }
            )
            put("target_sdk", appInfo?.targetSdkVersion ?: 0)
            put(
                "min_sdk",
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    appInfo?.minSdkVersion ?: 0
                } else {
                    JSONObject.NULL
                }
            )
            put("debuggable", flags and ApplicationInfo.FLAG_DEBUGGABLE != 0)
            put("system_app", flags and ApplicationInfo.FLAG_SYSTEM != 0)
            put("test_only", flags and ApplicationInfo.FLAG_TEST_ONLY != 0)
            put("first_install_time", packageInfo.firstInstallTime)
            put("last_update_time", packageInfo.lastUpdateTime)
            put("first_install_date", formatDate(packageInfo.firstInstallTime))
            put("last_update_date", formatDate(packageInfo.lastUpdateTime))
            put("source_dir", appInfo?.sourceDir ?: JSONObject.NULL)
            put("data_dir", appInfo?.dataDir ?: JSONObject.NULL)
            put("native_library_dir", appInfo?.nativeLibraryDir ?: JSONObject.NULL)
            put("apk_size_bytes", if (sourceFile.exists()) sourceFile.length() else 0)
            put("installation_source", installSource)
        }
    }

    private fun collectInstallationSource(packageManager: PackageManager): JSONObject {
        val result = JSONObject()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val info = packageManager.getInstallSourceInfo(context.packageName)

            result.put("installing_package", info.installingPackageName)
            result.put("initiating_package", info.initiatingPackageName)
            result.put("originating_package", info.originatingPackageName)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                result.put("package_source", info.packageSource)
            }

            result.put(
                "source_name",
                when (info.installingPackageName) {
                    "com.android.vending" -> "google_play"
                    "com.google.android.packageinstaller" -> "package_installer"
                    "com.android.packageinstaller" -> "package_installer"
                    else -> "other"
                }
            )
        } else {
            @Suppress("DEPRECATION")
            val installer = packageManager.getInstallerPackageName(context.packageName)

            result.put("installing_package", installer)
            result.put(
                "source_name",
                when (installer) {
                    "com.android.vending" -> "google_play"
                    "com.google.android.packageinstaller" -> "package_installer"
                    "com.android.packageinstaller" -> "package_installer"
                    null -> "unknown"
                    else -> "other"
                }
            )
        }

        return result
    }

    private fun getPackageInfo(): PackageInfo {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.PackageInfoFlags.of(
                    (PackageManager.GET_SIGNING_CERTIFICATES or
                        PackageManager.GET_SIGNATURES).toLong()
                )
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.GET_SIGNING_CERTIFICATES or
                    PackageManager.GET_SIGNATURES
            )
        }
    }

    private fun formatDate(timestamp: Long): String {
        return SimpleDateFormat(
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            Locale.US
        ).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date(timestamp))
    }
}