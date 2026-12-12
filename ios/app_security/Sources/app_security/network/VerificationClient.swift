import Foundation

final class VerificationClient {
    private let httpClient: HttpClient

    init(httpClient: HttpClient = HttpClient()) {
        self.httpClient = httpClient
    }

    func verify(
        route: String,
        token: String,
        completion: @escaping (Result<String, Error>) -> Void
    ) {
        guard !route.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty else {
            completion(.failure(VerificationClientError.invalidRoute))
            return
        }

        guard !token.isEmpty else {
            completion(.failure(VerificationClientError.missingToken))
            return
        }

        let body: [String: Any] = [
            "token": token
        ]

        httpClient.postJson(
            url: route,
            body: body
        ) { result in
            switch result {
            case .success(let response):
                do {
                    let responseData = try JSONSerialization.data(
                        withJSONObject: response,
                        options: [.sortedKeys, .fragmentsAllowed]
                    )

                    guard let responseString = String(
                        data: responseData,
                        encoding: .utf8
                    ) else {
                        throw VerificationClientError.responseEncodingFailed
                    }

                    completion(.success(responseString))
                } catch {
                    completion(.failure(error))
                }

            case .failure(let error):
                completion(.failure(error))
            }
        }
    }
}

enum VerificationClientError: LocalizedError {
    case invalidRoute
    case missingToken
    case responseEncodingFailed

    var errorDescription: String? {
        switch self {
        case .invalidRoute:
            return "Developer verification endpoint is invalid."

        case .missingToken:
            return "Verification token is missing."

        case .responseEncodingFailed:
            return "Failed to encode developer verification response."
        }
    }
}