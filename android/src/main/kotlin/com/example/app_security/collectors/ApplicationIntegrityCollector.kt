// package com.example.app_security.collectors

// import android.content.Context
// import android.content.pm.PackageInfo
// import android.content.pm.PackageManager
// import android.os.Build
// import org.json.JSONArray
// import org.json.JSONObject
// import java.io.File
// import java.security.MessageDigest

// class ApplicationIntegrityCollector(private val context: Context) {

//     fun collect(): JSONObject {
//         val apkFile = File(context.applicationInfo.sourceDir)
//         val signatures = getSignatures()
//         val certificates = JSONArray()

//         signatures.forEach { signature ->
//             val bytes = signature.toByteArray()

//             certificates.put(JSONObject().apply {
//                 put("sha256", hashBytes(bytes, "SHA-256"))
//                 put("sha1", hashBytes(bytes, "SHA-1"))
//             })
//         }

//         return JSONObject().apply {
//             put(
//                 "apk_sha256",
//                 if (apkFile.exists()) {
//                     hashFile(apkFile, "SHA-256") ?: JSONObject.NULL
//                 } else {
//                     JSONObject.NULL
//                 }
//             )

//             put("signing_certificates", certificates)
//             put("signing_info_available", signatures.isNotEmpty())
//             put("integrity_valid", JSONObject.NULL)
//             put("apk_hash_match", JSONObject.NULL)
//             put("signature_match", JSONObject.NULL)
//             put("comparison_status", "baseline_not_configured")
//         }
//     }

//     private fun getSignatures(): List<android.content.pm.Signature> {
//         return try {
//             val packageInfo = getPackageInfo()

//             if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
//                 val signingInfo = packageInfo.signingInfo ?: return emptyList()

//                 if (signingInfo.hasMultipleSigners()) {
//                     signingInfo.apkContentsSigners.toList()
//                 } else {
//                     signingInfo.signingCertificateHistory?.toList() ?: emptyList()
//                 }
//             } else {
//                 @Suppress("DEPRECATION")
//                 packageInfo.signatures?.toList() ?: emptyList()
//             }
//         } catch (_: Exception) {
//             emptyList()
//         }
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

//     private fun hashFile(file: File, algorithm: String): String? {
//         return try {
//             val digest = MessageDigest.getInstance(algorithm)

//             file.inputStream().use { input ->
//                 val buffer = ByteArray(8192)

//                 while (true) {
//                     val count = input.read(buffer)
//                     if (count <= 0) break
//                     digest.update(buffer, 0, count)
//                 }
//             }

//             digest.digest().joinToString("") {
//                 "%02x".format(it)
//             }
//         } catch (_: Exception) {
//             null
//         }
//     }

//     private fun hashBytes(bytes: ByteArray, algorithm: String): String {
//         return MessageDigest.getInstance(algorithm)
//             .digest(bytes)
//             .joinToString("") {
//                 "%02x".format(it)
//             }
//     }
// }





package com.example.app_security.collectors

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest

class ApplicationIntegrityCollector(private val context: Context) {
    fun collect(): JSONObject {
        val apkFile = File(context.applicationInfo.sourceDir)
        val signatures = getSignatures()
        val certificates = JSONArray()

        signatures.forEach { signature ->
            val bytes = signature.toByteArray()
            certificates.put(JSONObject().apply {
                put("sha256", hashBytes(bytes, "SHA-256"))
                put("sha1", hashBytes(bytes, "SHA-1"))
            })
        }

        return JSONObject().apply {
            put(
                "apk_sha256",
                if (apkFile.exists()) {
                    hashFile(apkFile, "SHA-256")
                } else {
                    JSONObject.NULL
                }
            )
            put("signing_certificates", certificates)
            put("signing_info_available", signatures.isNotEmpty())
            put("integrity_valid", JSONObject.NULL)
            put("apk_hash_match", JSONObject.NULL)
            put("signature_match", JSONObject.NULL)
            put("comparison_status", "baseline_not_configured")
        }
    }

    private fun getSignatures(): List<android.content.pm.Signature> {
        val packageInfo = getPackageInfo()

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = packageInfo.signingInfo
                ?: throw IllegalStateException("Signing information unavailable")

            if (signingInfo.hasMultipleSigners()) {
                signingInfo.apkContentsSigners.toList()
            } else {
                signingInfo.signingCertificateHistory?.toList()
                    ?: emptyList()
            }
        } else {
            @Suppress("DEPRECATION")
            packageInfo.signatures?.toList() ?: emptyList()
        }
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

    private fun hashFile(file: File, algorithm: String): String {
        val digest = MessageDigest.getInstance(algorithm)

        file.inputStream().use { input ->
            val buffer = ByteArray(8192)

            while (true) {
                val count = input.read(buffer)
                if (count <= 0) break
                digest.update(buffer, 0, count)
            }
        }

        return digest.digest().joinToString("") {
            "%02x".format(it)
        }
    }

    private fun hashBytes(bytes: ByteArray, algorithm: String): String {
        return MessageDigest.getInstance(algorithm)
            .digest(bytes)
            .joinToString("") {
                "%02x".format(it)
            }
    }
}