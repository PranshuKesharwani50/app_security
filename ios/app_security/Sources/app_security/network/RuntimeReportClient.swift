import Foundation

final class RuntimeReportClient {
    private let httpClient: HttpClient
    private let apiKey: String
    private let projectId: String

    private let reportURL = "https://appsecurity.shukwanigroup.com/api/app/report_device"

    init(
        httpClient: HttpClient = HttpClient(),
        apiKey: String,
        projectId: String
    ) {
        self.httpClient = httpClient
        self.apiKey = apiKey
        self.projectId = projectId
    }

    func reportDevice(
        deviceId: String,
        completion: @escaping (Result<Bool, Error>) -> Void
    ) {
        guard !apiKey.isEmpty else {
            completion(.failure(RuntimeReportClientError.missingApiKey))
            return
        }

        guard !projectId.isEmpty else {
            completion(.failure(RuntimeReportClientError.missingProjectId))
            return
        }

        guard !deviceId.isEmpty else {
            completion(.failure(RuntimeReportClientError.missingDeviceId))
            return
        }

        let headers = [
            "api_key": apiKey,
            "project_id": projectId
        ]

        let body: [String: Any] = [
            "device_id": deviceId
        ]

        httpClient.postJson(
            url: reportURL,
            headers: headers,
            body: body
        ) { result in
            switch result {
            case .success:
                completion(.success(true))

            case .failure(let error):
                completion(.failure(error))
            }
        }
    }
}

enum RuntimeReportClientError: LocalizedError {
    case missingApiKey
    case missingProjectId
    case missingDeviceId

    var errorDescription: String? {
        switch self {
        case .missingApiKey:
            return "AppSecure API key is missing."

        case .missingProjectId:
            return "AppSecure project ID is missing."

        case .missingDeviceId:
            return "Device ID is missing."
        }
    }
}