import Foundation

final class HttpClient {
    private let session: URLSession
    private let timeoutInterval: TimeInterval

    init(
        timeoutInterval: TimeInterval = 30,
        session: URLSession = .shared
    ) {
        self.timeoutInterval = timeoutInterval
        self.session = session
    }

    func postJson(
        url: String,
        headers: [String: String] = [:],
        body: [String: Any],
        completion: @escaping (Result<[String: Any], Error>) -> Void
    ) {
        do {
            let request = try createRequest(
                url: url,
                headers: headers,
                body: body
            )

            session.dataTask(with: request) { data, response, error in
                if let error {
                    completion(
                        .failure(
                            HttpClientError.networkError(
                                error.localizedDescription
                            )
                        )
                    )
                    return
                }

                guard let httpResponse = response as? HTTPURLResponse else {
                    completion(
                        .failure(HttpClientError.invalidResponse)
                    )
                    return
                }

                guard let data else {
                    completion(
                        .failure(HttpClientError.emptyResponse)
                    )
                    return
                }

                guard (200...299).contains(httpResponse.statusCode) else {
                    let responseBody = String(
                        data: data,
                        encoding: .utf8
                    ) ?? ""

                    completion(
                        .failure(
                            HttpClientError.httpError(
                                statusCode: httpResponse.statusCode,
                                response: responseBody
                            )
                        )
                    )
                    return
                }

                do {
                    let json = try JSONSerialization.jsonObject(
                        with: data,
                        options: [.fragmentsAllowed]
                    )

                    guard let dictionary = json as? [String: Any] else {
                        throw HttpClientError.invalidJSONResponse
                    }

                    completion(.success(dictionary))
                } catch let error as HttpClientError {
                    completion(.failure(error))
                } catch {
                    completion(
                        .failure(
                            HttpClientError.jsonParsingFailed(
                                error.localizedDescription
                            )
                        )
                    )
                }
            }.resume()
        } catch {
            completion(.failure(error))
        }
    }

    private func createRequest(
        url: String,
        headers: [String: String],
        body: [String: Any]
    ) throws -> URLRequest {
        guard let requestURL = URL(string: url),
              let scheme = requestURL.scheme?.lowercased(),
              scheme == "https",
              requestURL.host != nil else {
            throw HttpClientError.invalidURL
        }

        var request = URLRequest(
            url: requestURL,
            timeoutInterval: timeoutInterval
        )

        request.httpMethod = "POST"
        request.setValue(
            "application/json; charset=utf-8",
            forHTTPHeaderField: "Content-Type"
        )
        request.setValue(
            "application/json",
            forHTTPHeaderField: "Accept"
        )

        headers.forEach { key, value in
            request.setValue(
                value,
                forHTTPHeaderField: key
            )
        }

        do {
            request.httpBody = try JSONSerialization.data(
                withJSONObject: body,
                options: [.sortedKeys, .fragmentsAllowed]
            )
        } catch {
            throw HttpClientError.jsonSerializationFailed(
                error.localizedDescription
            )
        }

        return request
    }
}

enum HttpClientError: LocalizedError {
    case invalidURL
    case networkError(String)
    case invalidResponse
    case emptyResponse
    case invalidJSONResponse
    case jsonSerializationFailed(String)
    case jsonParsingFailed(String)
    case httpError(statusCode: Int, response: String)

    var errorDescription: String? {
        switch self {
        case .invalidURL:
            return "Invalid URL. A valid HTTPS URL is required."

        case .networkError(let message):
            return "Network request failed: \(message)"

        case .invalidResponse:
            return "Invalid HTTP response."

        case .emptyResponse:
            return "Server returned an empty response."

        case .invalidJSONResponse:
            return "Server response is not a valid JSON object."

        case .jsonSerializationFailed(let message):
            return "Request JSON serialization failed: \(message)"

        case .jsonParsingFailed(let message):
            return "Response JSON parsing failed: \(message)"

        case .httpError(let statusCode, let response):
            return "HTTP error \(statusCode): \(response)"
        }
    }
}