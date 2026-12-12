// package com.example.app_security.crypto

// import android.util.Base64
// import org.json.JSONObject
// import java.io.ByteArrayOutputStream
// import java.io.OutputStream
// import java.security.PublicKey
// import java.security.SecureRandom
// import java.security.spec.MGF1ParameterSpec
// import javax.crypto.Cipher
// import javax.crypto.KeyGenerator
// import javax.crypto.SecretKey
// import javax.crypto.spec.GCMParameterSpec
// import javax.crypto.spec.OAEPParameterSpec
// import javax.crypto.spec.PSource

// class StreamingEncryption(
//     private val serverPublicKey: PublicKey
// ) {
//     companion object {
//         private const val AES_TRANSFORMATION = "AES/GCM/NoPadding"
//         private const val RSA_TRANSFORMATION = "RSA/ECB/OAEPPadding"
//         private const val GCM_TAG_LENGTH_BITS = 128
//         private const val GCM_TAG_LENGTH_BYTES = 16
//         private const val GCM_IV_LENGTH_BYTES = 12
//         private const val ALGORITHM_NAME = "RSA-OAEP-256+A256GCM"
//     }

//     fun encryptJsonToStream(
//         destination: OutputStream,
//         writePlaintext: (OutputStream) -> Unit
//     ) {
//         // Generate AES-256 key.
//         val aesKey = generateAesKey()

//         // Generate 96-bit GCM IV.
//         val iv = ByteArray(GCM_IV_LENGTH_BYTES).also {
//             SecureRandom().nextBytes(it)
//         }

//         // Initialize AES-GCM.
//         val cipher = Cipher.getInstance(AES_TRANSFORMATION)

//         cipher.init(
//             Cipher.ENCRYPT_MODE,
//             aesKey,
//             GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv)
//         )

//         // Encrypt AES key using RSA-OAEP SHA-256.
//         val encryptedKey = encryptAesKey(aesKey)

//         // Collect plaintext report.
//         val plaintextBuffer = ByteArrayOutputStream()
//         writePlaintext(plaintextBuffer)

//         val plaintext = plaintextBuffer.toByteArray()

//         require(plaintext.isNotEmpty()) {
//             "Device report is empty"
//         }

//         // Encrypt complete plaintext.
//         // AES-GCM returns ciphertext followed by the authentication tag.
//         val encryptedData = cipher.doFinal(plaintext)

//         require(encryptedData.size >= GCM_TAG_LENGTH_BYTES) {
//             "AES-GCM encryption failed"
//         }

//         val ciphertextLength =
//             encryptedData.size - GCM_TAG_LENGTH_BYTES

//         val ciphertext = encryptedData.copyOfRange(
//             0,
//             ciphertextLength
//         )

//         val tag = encryptedData.copyOfRange(
//             ciphertextLength,
//             encryptedData.size
//         )

//         // Construct valid JSON instead of manually concatenating strings.
//         val requestJson = JSONObject().apply {
//             put(
//                 "data",
//                 JSONObject().apply {
//                     put("algorithm", ALGORITHM_NAME)
//                     put("encrypted_key", encryptedKey)
//                     put("iv", encode(iv))
//                     put("ciphertext", encode(ciphertext))
//                     put("tag", encode(tag))
//                 }
//             )
//         }

//         val requestBytes = requestJson
//             .toString()
//             .toByteArray(Charsets.UTF_8)

//         destination.write(requestBytes)
//         destination.flush()
//     }

//     private fun generateAesKey(): SecretKey {
//         return KeyGenerator.getInstance("AES").apply {
//             init(256)
//         }.generateKey()
//     }

//     private fun encryptAesKey(aesKey: SecretKey): String {
//         val cipher = Cipher.getInstance(RSA_TRANSFORMATION)

//         val parameters = OAEPParameterSpec(
//             "SHA-256",
//             "MGF1",
//             MGF1ParameterSpec.SHA256,
//             PSource.PSpecified.DEFAULT
//         )

//         cipher.init(
//             Cipher.ENCRYPT_MODE,
//             serverPublicKey,
//             parameters
//         )

//         return encode(cipher.doFinal(aesKey.encoded))
//     }

//     private fun encode(value: ByteArray): String {
//         return Base64.encodeToString(
//             value,
//             Base64.NO_WRAP
//         )
//     }
// }




package com.example.app_security.crypto

import android.util.Base64
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import java.security.PublicKey
import java.security.SecureRandom
import java.security.spec.MGF1ParameterSpec
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.OAEPParameterSpec
import javax.crypto.spec.PSource

class StreamingEncryption(
    private val serverPublicKey: PublicKey
) {
    companion object {
        private const val AES_TRANSFORMATION = "AES/GCM/NoPadding"
        private const val RSA_TRANSFORMATION = "RSA/ECB/OAEPPadding"
        private const val GCM_TAG_LENGTH_BITS = 128
        private const val GCM_TAG_LENGTH_BYTES = 16
        private const val GCM_IV_LENGTH_BYTES = 12
        private const val ALGORITHM_NAME = "RSA-OAEP-256+A256GCM"
    }

    fun encryptJsonToStream(
        destination: OutputStream,
        writePlaintext: (OutputStream) -> Unit
    ) {
        val aesKey = generateAesKey()

        val iv = ByteArray(GCM_IV_LENGTH_BYTES).also {
            SecureRandom().nextBytes(it)
        }

        val cipher = Cipher.getInstance(AES_TRANSFORMATION)

        cipher.init(
            Cipher.ENCRYPT_MODE,
            aesKey,
            GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv)
        )

        val encryptedKey = encryptAesKey(aesKey)

        val plaintextBuffer = ByteArrayOutputStream()
        writePlaintext(plaintextBuffer)

        val plaintext = plaintextBuffer.toByteArray()

        require(plaintext.isNotEmpty()) {
            "Device report is empty"
        }

        val encryptedData = cipher.doFinal(plaintext)

        require(encryptedData.size >= GCM_TAG_LENGTH_BYTES) {
            "AES-GCM encryption failed"
        }

        val ciphertextLength =
            encryptedData.size - GCM_TAG_LENGTH_BYTES

        val ciphertext = encryptedData.copyOfRange(
            0,
            ciphertextLength
        )

        val tag = encryptedData.copyOfRange(
            ciphertextLength,
            encryptedData.size
        )

        val requestJson = JSONObject().apply {
            put(
                "data",
                JSONObject().apply {
                    put("algorithm", ALGORITHM_NAME)
                    put("encrypted_key", encryptedKey)
                    put("iv", encode(iv))
                    put("ciphertext", encode(ciphertext))
                    put("tag", encode(tag))
                }
            )
        }

        val requestBytes = requestJson
            .toString()
            .toByteArray(Charsets.UTF_8)

        destination.write(requestBytes)
        destination.flush()
    }

    private fun generateAesKey(): SecretKey {
        return KeyGenerator.getInstance("AES").apply {
            init(256)
        }.generateKey()
    }

    private fun encryptAesKey(aesKey: SecretKey): String {
        val cipher = Cipher.getInstance(RSA_TRANSFORMATION)

        val parameters = OAEPParameterSpec(
            "SHA-256",
            "MGF1",
            MGF1ParameterSpec.SHA256,
            PSource.PSpecified.DEFAULT
        )

        cipher.init(
            Cipher.ENCRYPT_MODE,
            serverPublicKey,
            parameters
        )

        return encode(cipher.doFinal(aesKey.encoded))
    }

    private fun encode(value: ByteArray): String {
        return Base64.encodeToString(
            value,
            Base64.NO_WRAP
        )
    }
}