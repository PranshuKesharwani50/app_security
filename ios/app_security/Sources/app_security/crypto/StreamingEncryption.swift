import Foundation
import CryptoKit
import Security

final class StreamingEncryption {
    private let algorithmName = "RSA-OAEP-256+A256GCM"

    func encrypt(
        report: [String: Any],
        publicKeyPEM: String
    ) throws -> [String: Any] {
        let reportData: Data

        do {
            reportData = try JSONSerialization.data(
                withJSONObject: report,
                options: [.sortedKeys, .fragmentsAllowed]
            )
        } catch {
            throw StreamingEncryptionError.jsonSerializationFailed(
                error.localizedDescription
            )
        }

        let aesKey = SymmetricKey(size: .bits256)

        let sealedBox: AES.GCM.SealedBox

        do {
            sealedBox = try AES.GCM.seal(
                reportData,
                using: aesKey
            )
        } catch {
            throw StreamingEncryptionError.aesEncryptionFailed(
                error.localizedDescription
            )
        }

        let aesKeyData = aesKey.withUnsafeBytes {
            Data($0)
        }

        let encryptedAESKey = try encryptAESKey(
            aesKeyData,
            publicKeyPEM: publicKeyPEM
        )

        let iv = sealedBox.nonce.withUnsafeBytes {
            Data($0)
        }

        return [
            "algorithm": algorithmName,
            "encrypted_key": encryptedAESKey.base64EncodedString(),
            "iv": iv.base64EncodedString(),
            "ciphertext": sealedBox.ciphertext.base64EncodedString(),
            "tag": sealedBox.tag.base64EncodedString()
        ]
    }

    private func encryptAESKey(
        _ aesKey: Data,
        publicKeyPEM: String
    ) throws -> Data {
        let publicKey = try createPublicKey(
            from: publicKeyPEM
        )

        let algorithm = SecKeyAlgorithm.rsaEncryptionOAEPSHA256

        guard SecKeyIsAlgorithmSupported(
            publicKey,
            .encrypt,
            algorithm
        ) else {
            throw StreamingEncryptionError.unsupportedRSAAlgorithm
        }

        var encryptionError: Unmanaged<CFError>?

        guard let encryptedData = SecKeyCreateEncryptedData(
            publicKey,
            algorithm,
            aesKey as CFData,
            &encryptionError
        ) else {
            let message = encryptionError?
                .takeRetainedValue()
                .localizedDescription ?? "RSA encryption failed."

            throw StreamingEncryptionError.rsaEncryptionFailed(message)
        }

        return encryptedData as Data
    }

    private func createPublicKey(
        from pem: String
    ) throws -> SecKey {
        let isSubjectPublicKeyInfo = pem.contains(
            "-----BEGIN PUBLIC KEY-----"
        )

        let normalizedPEM = pem
            .replacingOccurrences(
                of: "-----BEGIN PUBLIC KEY-----",
                with: ""
            )
            .replacingOccurrences(
                of: "-----END PUBLIC KEY-----",
                with: ""
            )
            .replacingOccurrences(
                of: "-----BEGIN RSA PUBLIC KEY-----",
                with: ""
            )
            .replacingOccurrences(
                of: "-----END RSA PUBLIC KEY-----",
                with: ""
            )
            .components(separatedBy: .whitespacesAndNewlines)
            .joined()

        guard let derData = Data(
            base64Encoded: normalizedPEM
        ), !derData.isEmpty else {
            throw StreamingEncryptionError.invalidPublicKeyPEM
        }

        let keyData: Data

        if isSubjectPublicKeyInfo {
            keyData = try extractRSAPublicKey(from: derData)
        } else {
            keyData = derData
        }

        let keySize = try rsaKeySizeInBits(keyData)

        let attributes: [String: Any] = [
            kSecAttrKeyType as String: kSecAttrKeyTypeRSA,
            kSecAttrKeyClass as String: kSecAttrKeyClassPublic,
            kSecAttrKeySizeInBits as String: keySize
        ]

        var keyError: Unmanaged<CFError>?

        guard let publicKey = SecKeyCreateWithData(
            keyData as CFData,
            attributes as CFDictionary,
            &keyError
        ) else {
            let message = keyError?
                .takeRetainedValue()
                .localizedDescription ?? "Failed to import RSA public key."

            throw StreamingEncryptionError.publicKeyImportFailed(message)
        }

        return publicKey
    }

    private func extractRSAPublicKey(
        from derData: Data
    ) throws -> Data {
        let bytes = [UInt8](derData)

        let outerSequence = try readDERElement(
            bytes,
            offset: 0
        )

        guard outerSequence.tag == 0x30,
              outerSequence.contentOffset +
                outerSequence.contentLength == bytes.count else {
            throw StreamingEncryptionError.invalidPublicKeyDER
        }

        let algorithmIdentifier = try readDERElement(
            bytes,
            offset: outerSequence.contentOffset
        )

        guard algorithmIdentifier.tag == 0x30 else {
            throw StreamingEncryptionError.invalidPublicKeyDER
        }

        let bitStringOffset = algorithmIdentifier.contentOffset +
            algorithmIdentifier.contentLength

        let bitString = try readDERElement(
            bytes,
            offset: bitStringOffset
        )

        guard bitString.tag == 0x03,
              bitString.contentLength > 1,
              bitString.contentOffset + bitString.contentLength ==
                outerSequence.contentOffset +
                outerSequence.contentLength else {
            throw StreamingEncryptionError.invalidPublicKeyDER
        }

        let unusedBits = bytes[bitString.contentOffset]

        guard unusedBits == 0 else {
            throw StreamingEncryptionError.invalidPublicKeyDER
        }

        let keyStart = bitString.contentOffset + 1
        let keyEnd = bitString.contentOffset + bitString.contentLength

        let keyData = Data(bytes[keyStart..<keyEnd])

        let keySize = try rsaKeySizeInBits(keyData)

        guard keySize >= 2048 else {
            throw StreamingEncryptionError.invalidRSAKeySize
        }

        return keyData
    }

    private func rsaKeySizeInBits(
        _ keyData: Data
    ) throws -> Int {
        let bytes = [UInt8](keyData)

        let sequence = try readDERElement(
            bytes,
            offset: 0
        )

        guard sequence.tag == 0x30,
              sequence.contentOffset + sequence.contentLength ==
                bytes.count else {
            throw StreamingEncryptionError.invalidPublicKeyDER
        }

        let modulus = try readDERElement(
            bytes,
            offset: sequence.contentOffset
        )

        guard modulus.tag == 0x02,
              modulus.contentLength > 0 else {
            throw StreamingEncryptionError.invalidPublicKeyDER
        }

        let modulusEnd = modulus.contentOffset + modulus.contentLength

        guard modulusEnd <= bytes.count else {
            throw StreamingEncryptionError.invalidPublicKeyDER
        }

        let modulusBytes = bytes[
            modulus.contentOffset..<modulusEnd
        ]

        // DER INTEGER values may contain leading zero bytes
        // to preserve a positive ASN.1 integer.
        let significantBytes = modulusBytes.drop(
            while: { $0 == 0 }
        )

        guard let firstByte = significantBytes.first else {
            throw StreamingEncryptionError.invalidPublicKeyDER
        }

        // Calculate the actual bit length without an unbounded loop.
        let leadingZeroBits = firstByte.leadingZeroBitCount

        return (
            (significantBytes.count - 1) * 8
        ) + (
            8 - leadingZeroBits
        )
    }

    private func readDERElement(
        _ bytes: [UInt8],
        offset: Int
    ) throws -> (
        tag: UInt8,
        contentOffset: Int,
        contentLength: Int
    ) {
        guard offset >= 0,
              offset + 2 <= bytes.count else {
            throw StreamingEncryptionError.invalidPublicKeyDER
        }

        let tag = bytes[offset]
        let firstLengthByte = bytes[offset + 1]

        var contentLength = 0
        var contentOffset = offset + 2

        if firstLengthByte & 0x80 == 0 {
            contentLength = Int(firstLengthByte)
        } else {
            let lengthByteCount = Int(firstLengthByte & 0x7F)

            guard lengthByteCount > 0,
                  lengthByteCount <= 4,
                  contentOffset + lengthByteCount <= bytes.count else {
                throw StreamingEncryptionError.invalidPublicKeyDER
            }

            for index in 0..<lengthByteCount {
                let byte = Int(bytes[contentOffset + index])

                guard contentLength <= (Int.max - byte) / 256 else {
                    throw StreamingEncryptionError.invalidPublicKeyDER
                }

                contentLength = (contentLength * 256) + byte
            }

            contentOffset += lengthByteCount
        }

        guard contentLength > 0,
              contentOffset <= bytes.count,
              contentLength <= bytes.count - contentOffset else {
            throw StreamingEncryptionError.invalidPublicKeyDER
        }

        return (
            tag: tag,
            contentOffset: contentOffset,
            contentLength: contentLength
        )
    }
}

enum StreamingEncryptionError: LocalizedError {
    case jsonSerializationFailed(String)
    case aesEncryptionFailed(String)
    case invalidPublicKeyPEM
    case invalidPublicKeyDER
    case invalidRSAKeySize
    case publicKeyImportFailed(String)
    case unsupportedRSAAlgorithm
    case rsaEncryptionFailed(String)

    var errorDescription: String? {
        switch self {
        case .jsonSerializationFailed(let message):
            return "JSON serialization failed: \(message)"

        case .aesEncryptionFailed(let message):
            return "AES-GCM encryption failed: \(message)"

        case .invalidPublicKeyPEM:
            return "Invalid RSA public key PEM format."

        case .invalidPublicKeyDER:
            return "Invalid RSA public key DER structure."

        case .invalidRSAKeySize:
            return "RSA public key must be at least 2048 bits."

        case .publicKeyImportFailed(let message):
            return "RSA public key import failed: \(message)"

        case .unsupportedRSAAlgorithm:
            return "RSA-OAEP-SHA256 is not supported by this public key."

        case .rsaEncryptionFailed(let message):
            return "RSA-OAEP encryption failed: \(message)"
        }
    }
}