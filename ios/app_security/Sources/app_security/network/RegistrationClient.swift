import Foundation

final class RegistrationClient {
    private let httpClient: HttpClient
    private let registrationURL = "https://appsecurity.shukwani.com/api/app/register_device"

    init(httpClient: HttpClient = HttpClient()) {
        self.httpClient = httpClient
    }

    func register(
        encryptedPayload: [String: Any],
        apiKey: String,
        projectId: String,
        completion: @escaping (Result<RegistrationResult, Error>) -> Void
    ) {
        guard !apiKey.isEmpty else {
            completion(.failure(RegistrationClientError.missingApiKey))
            return
        }

        guard !projectId.isEmpty else {
            completion(.failure(RegistrationClientError.missingProjectId))
            return
        }

        let timestamp = String(
            Int(Date().timeIntervalSince1970 * 1000)
        )

        let headers = [
            "api-key": apiKey,
            "project-id": projectId,
            "current-timestamp": timestamp
        ]

        let body: [String: Any] = [
            "data": encryptedPayload
        ]

        httpClient.postJson(
            url: registrationURL,
            headers: headers,
            body: body
        ) { result in
            switch result {
            case .success(let response):
                do {
                    let registrationResult = try self.parseResponse(response)
                    completion(.success(registrationResult))
                } catch {
                    completion(.failure(error))
                }

            case .failure(let error):
                completion(.failure(error))
            }
        }
    }

    private func parseResponse(
        _ response: [String: Any]
    ) throws -> RegistrationResult {
        guard let success = response["success"] as? Bool,
              success else {
            let message = response["message"] as? String
                ?? "Device registration was unsuccessful."

            throw RegistrationClientError.registrationFailed(message)
        }

        guard let deviceId = response["device_id"] as? String,
              !deviceId.isEmpty else {
            throw RegistrationClientError.missingDeviceId
        }

        guard let token = response["token"] as? String,
              !token.isEmpty else {
            throw RegistrationClientError.missingToken
        }

        return RegistrationResult(
            deviceId: deviceId,
            token: token
        )
    }
}

struct RegistrationResult {
    let deviceId: String
    let token: String
}

enum RegistrationClientError: LocalizedError {
    case missingApiKey
    case missingProjectId
    case registrationFailed(String)
    case missingDeviceId
    case missingToken

    var errorDescription: String? {
        switch self {
        case .missingApiKey:
            return "AppSecure API key is missing."

        case .missingProjectId:
            return "AppSecure project ID is missing."

        case .registrationFailed(let message):
            return message

        case .missingDeviceId:
            return "Registration response does not contain a valid device ID."

        case .missingToken:
            return "Registration response does not contain a valid token."
        }
    }
}