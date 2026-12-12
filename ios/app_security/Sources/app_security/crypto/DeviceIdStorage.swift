import Foundation
import Security

final class DeviceIdStorage {
    private let service: String
    private let account = "app_security_device_id"

    init(service: String = Bundle.main.bundleIdentifier ?? "com.appsecurity") {
        self.service = service
    }

    func saveDeviceId(_ deviceId: String) throws {
        guard !deviceId.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty else {
            throw DeviceIdStorageError.invalidDeviceId
        }

        guard let data = deviceId.data(using: .utf8) else {
            throw DeviceIdStorageError.encodingFailed
        }

        let query: [String: Any] = [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrService as String: service,
            kSecAttrAccount as String: account
        ]

        let attributes: [String: Any] = [
            kSecValueData as String: data,
            kSecAttrAccessible as String: kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly
        ]

        let updateStatus = SecItemUpdate(
            query as CFDictionary,
            attributes as CFDictionary
        )

        if updateStatus == errSecSuccess {
            return
        }

        guard updateStatus == errSecItemNotFound else {
            throw DeviceIdStorageError.keychainError(updateStatus)
        }

        var insertQuery = query
        attributes.forEach { key, value in
            insertQuery[key] = value
        }

        let saveStatus = SecItemAdd(
            insertQuery as CFDictionary,
            nil
        )

        guard saveStatus == errSecSuccess else {
            throw DeviceIdStorageError.keychainError(saveStatus)
        }
    }

    func getDeviceId() throws -> String? {
        let query: [String: Any] = [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrService as String: service,
            kSecAttrAccount as String: account,
            kSecReturnData as String: true,
            kSecMatchLimit as String: kSecMatchLimitOne
        ]

        var result: CFTypeRef?

        let status = SecItemCopyMatching(
            query as CFDictionary,
            &result
        )

        if status == errSecItemNotFound {
            return nil
        }

        guard status == errSecSuccess else {
            throw DeviceIdStorageError.keychainError(status)
        }

        guard let data = result as? Data,
              let deviceId = String(data: data, encoding: .utf8) else {
            throw DeviceIdStorageError.decodingFailed
        }

        return deviceId
    }

    func deleteDeviceId() throws {
        let query: [String: Any] = [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrService as String: service,
            kSecAttrAccount as String: account
        ]

        let status = SecItemDelete(query as CFDictionary)

        guard status == errSecSuccess || status == errSecItemNotFound else {
            throw DeviceIdStorageError.keychainError(status)
        }
    }
}

enum DeviceIdStorageError: LocalizedError {
    case invalidDeviceId
    case encodingFailed
    case decodingFailed
    case keychainError(OSStatus)

    var errorDescription: String? {
        switch self {
        case .invalidDeviceId:
            return "Device ID cannot be empty."
        case .encodingFailed:
            return "Failed to encode device ID."
        case .decodingFailed:
            return "Failed to decode stored device ID."
        case .keychainError(let status):
            let message = SecCopyErrorMessageString(status, nil) as String?
            return message ?? "Keychain operation failed with status: \(status)"
        }
    }
}