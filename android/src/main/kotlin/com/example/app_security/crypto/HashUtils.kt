// package com.example.app_security.crypto

// import java.io.File
// import java.io.FileInputStream
// import java.security.MessageDigest

// object HashUtils {
//     private const val BUFFER_SIZE = 8192

//     fun sha256(data: ByteArray): String {
//         return digest("SHA-256", data)
//     }

//     fun sha1(data: ByteArray): String {
//         return digest("SHA-1", data)
//     }

//     fun sha256(file: File): String {
//         return digestFile("SHA-256", file)
//     }

//     fun sha1(file: File): String {
//         return digestFile("SHA-1", file)
//     }

//     private fun digest(
//         algorithm: String,
//         data: ByteArray
//     ): String {
//         val hash = MessageDigest.getInstance(algorithm).digest(data)
//         return toHex(hash)
//     }

//     private fun digestFile(
//         algorithm: String,
//         file: File
//     ): String {
//         val digest = MessageDigest.getInstance(algorithm)

//         FileInputStream(file).use { input ->
//             val buffer = ByteArray(BUFFER_SIZE)
//             while (true) {
//                 val bytesRead = input.read(buffer)
//                 if (bytesRead == -1) break
//                 digest.update(buffer, 0, bytesRead)
//             }
//         }

//         return toHex(digest.digest())
//     }

//     private fun toHex(bytes: ByteArray): String {
//         return bytes.joinToString("") {
//             "%02x".format(it)
//         }
//     }
// }




package com.example.app_security.crypto

import java.io.File
import java.io.FileInputStream
import java.security.MessageDigest

object HashUtils {
    private const val BUFFER_SIZE = 8192

    fun sha256(data: ByteArray): String {
        return digest("SHA-256", data)
    }

    fun sha1(data: ByteArray): String {
        return digest("SHA-1", data)
    }

    fun sha256(file: File): String {
        return digestFile("SHA-256", file)
    }

    fun sha1(file: File): String {
        return digestFile("SHA-1", file)
    }

    private fun digest(
        algorithm: String,
        data: ByteArray
    ): String {
        val hash = MessageDigest.getInstance(algorithm).digest(data)
        return toHex(hash)
    }

    private fun digestFile(
        algorithm: String,
        file: File
    ): String {
        val digest = MessageDigest.getInstance(algorithm)

        FileInputStream(file).use { input ->
            val buffer = ByteArray(BUFFER_SIZE)

            while (true) {
                val bytesRead = input.read(buffer)
                if (bytesRead == -1) break
                digest.update(buffer, 0, bytesRead)
            }
        }

        return toHex(digest.digest())
    }

    private fun toHex(bytes: ByteArray): String {
        return bytes.joinToString("") {
            "%02x".format(it)
        }
    }
}