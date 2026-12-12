// package com.example.app_security.crypto

// import android.content.Context
// import android.security.keystore.KeyGenParameterSpec
// import android.security.keystore.KeyProperties
// import android.util.Base64
// import java.security.KeyStore
// import javax.crypto.Cipher
// import javax.crypto.KeyGenerator
// import javax.crypto.SecretKey
// import javax.crypto.spec.GCMParameterSpec

// class DeviceIdStorage(appContext: Context) {
//     companion object {
//         private const val ANDROID_KEYSTORE = "AndroidKeyStore"
//         private const val KEY_ALIAS = "app_security_device_id_key"
//         private const val PREFS_NAME = "app_security_secure_storage"
//         private const val DEVICE_ID_KEY = "encrypted_device_id"
//         private const val IV_KEY = "device_id_iv"
//         private const val TRANSFORMATION = "AES/GCM/NoPadding"
//         private const val TAG_LENGTH = 128
//     }

//     private val preferences = appContext.getSharedPreferences(
//         PREFS_NAME,
//         Context.MODE_PRIVATE
//     )

//     fun saveDeviceId(deviceId: String) {
//         require(deviceId.isNotBlank()) {
//             "Device ID cannot be empty"
//         }

//         val cipher = Cipher.getInstance(TRANSFORMATION)
//         cipher.init(
//             Cipher.ENCRYPT_MODE,
//             getOrCreateSecretKey()
//         )

//         // Android Keystore generates the IV automatically.
//         val iv = cipher.iv
//             ?: throw IllegalStateException("Failed to generate encryption IV")

//         val encrypted = cipher.doFinal(
//             deviceId.toByteArray(Charsets.UTF_8)
//         )

//         val saved = preferences.edit()
//             .putString(
//                 DEVICE_ID_KEY,
//                 Base64.encodeToString(encrypted, Base64.NO_WRAP)
//             )
//             .putString(
//                 IV_KEY,
//                 Base64.encodeToString(iv, Base64.NO_WRAP)
//             )
//             .commit()

//         if (!saved) {
//             throw IllegalStateException("Failed to save encrypted device ID")
//         }
//     }

//     fun getDeviceId(): String? {
//         val encrypted = preferences.getString(DEVICE_ID_KEY, null)
//             ?: return null

//         val ivEncoded = preferences.getString(IV_KEY, null)
//             ?: return null

//         return try {
//             val iv = Base64.decode(ivEncoded, Base64.NO_WRAP)
//             val encryptedBytes = Base64.decode(encrypted, Base64.NO_WRAP)

//             val cipher = Cipher.getInstance(TRANSFORMATION)
//             cipher.init(
//                 Cipher.DECRYPT_MODE,
//                 getOrCreateSecretKey(),
//                 GCMParameterSpec(TAG_LENGTH, iv)
//             )

//             String(
//                 cipher.doFinal(encryptedBytes),
//                 Charsets.UTF_8
//             )
//         } catch (_: Exception) {
//             null
//         }
//     }

//     fun deleteDeviceId() {
//         preferences.edit()
//             .remove(DEVICE_ID_KEY)
//             .remove(IV_KEY)
//             .apply()
//     }

//     private fun getOrCreateSecretKey(): SecretKey {
//         val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply {
//             load(null)
//         }

//         val existingKey = keyStore.getKey(
//             KEY_ALIAS,
//             null
//         ) as? SecretKey

//         if (existingKey != null) {
//             return existingKey
//         }

//         val generator = KeyGenerator.getInstance(
//             KeyProperties.KEY_ALGORITHM_AES,
//             ANDROID_KEYSTORE
//         )

//         generator.init(
//             KeyGenParameterSpec.Builder(
//                 KEY_ALIAS,
//                 KeyProperties.PURPOSE_ENCRYPT or
//                     KeyProperties.PURPOSE_DECRYPT
//             )
//                 .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
//                 .setEncryptionPaddings(
//                     KeyProperties.ENCRYPTION_PADDING_NONE
//                 )
//                 .setKeySize(256)
//                 .setRandomizedEncryptionRequired(true)
//                 .build()
//         )

//         return generator.generateKey()
//     }
// }






package com.example.app_security.crypto

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class DeviceIdStorage(appContext: Context) {
    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "app_security_device_id_key"
        private const val PREFS_NAME = "app_security_secure_storage"
        private const val DEVICE_ID_KEY = "encrypted_device_id"
        private const val IV_KEY = "device_id_iv"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val TAG_LENGTH = 128
    }

    private val preferences = appContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun saveDeviceId(deviceId: String) {
        require(deviceId.isNotBlank()) {
            "Device ID cannot be empty"
        }

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(
            Cipher.ENCRYPT_MODE,
            getOrCreateSecretKey()
        )

        val iv = cipher.iv
            ?: throw IllegalStateException("Failed to generate encryption IV")

        val encrypted = cipher.doFinal(
            deviceId.toByteArray(Charsets.UTF_8)
        )

        val saved = preferences.edit()
            .putString(
                DEVICE_ID_KEY,
                Base64.encodeToString(encrypted, Base64.NO_WRAP)
            )
            .putString(
                IV_KEY,
                Base64.encodeToString(iv, Base64.NO_WRAP)
            )
            .commit()

        if (!saved) {
            throw IllegalStateException("Failed to save encrypted device ID")
        }
    }

    fun getDeviceId(): String? {
        val encrypted = preferences.getString(DEVICE_ID_KEY, null)
            ?: return null

        val ivEncoded = preferences.getString(IV_KEY, null)
            ?: return null

        val iv = Base64.decode(ivEncoded, Base64.NO_WRAP)
        val encryptedBytes = Base64.decode(encrypted, Base64.NO_WRAP)

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(
            Cipher.DECRYPT_MODE,
            getOrCreateSecretKey(),
            GCMParameterSpec(TAG_LENGTH, iv)
        )

        return String(
            cipher.doFinal(encryptedBytes),
            Charsets.UTF_8
        )
    }

    fun deleteDeviceId() {
        val deleted = preferences.edit()
            .remove(DEVICE_ID_KEY)
            .remove(IV_KEY)
            .commit()

        if (!deleted) {
            throw IllegalStateException("Failed to delete stored device ID")
        }
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply {
            load(null)
        }

        val existingKey = keyStore.getKey(
            KEY_ALIAS,
            null
        ) as? SecretKey

        if (existingKey != null) {
            return existingKey
        }

        val generator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEYSTORE
        )

        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or
                    KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(
                    KeyProperties.ENCRYPTION_PADDING_NONE
                )
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build()
        )

        return generator.generateKey()
    }
}