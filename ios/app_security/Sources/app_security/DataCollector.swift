import Foundation
import UIKit

final class DataCollector {
    private static let registrationURL = "https://appsecurity.shukwani.com/api/app/register_device"
    private static let publicKeyAsset = "appsecure_public"

    private let httpClient = HttpClient()
    private let deviceIdStorage = DeviceIdStorage()

    private let deviceInfoCollector = DeviceInfoCollector()
    private let hardwareInfoCollector = HardwareInfoCollector()
    private let operatingSystemCollector = OperatingSystemCollector()
    private let applicationInfoCollector = ApplicationInfoCollector()
    private let applicationIntegrityCollector = ApplicationIntegrityCollector()
    private let networkInfoCollector = NetworkInfoCollector()
    private let advertisingInfoCollector = AdvertisingInfoCollector()

    private let rootDetector = RootDetectionCollector()
    private let emulatorDetector = EmulatorDetectionCollector()
    private let debuggerDetector = DebuggerDetectionCollector()
    private let developerOptionsDetector = DeveloperOptionsCollector()
    private let instrumentationDetector = InstrumentationDetectionCollector()

    private let encryption = StreamingEncryption()

    private var runtimeMonitor: RuntimeSecurityMonitor?
    private let monitorLock = NSLock()

    func collect(
        route: String,
        completion: @escaping (Result<String, Error>) -> Void
    ) {
        do {
            try validateRoute(route)

            let (apiKey, projectId) = try getCredentials()
            let publicKey = try loadServerPublicKey()

            let advertisingInfo = advertisingInfoCollector.collect()

            networkInfoCollector.collect { [weak self] networkInfo in
                guard let self else {
                    completion(
                        .failure(DataCollectorError.instanceUnavailable)
                    )
                    return
                }

                do {
                    let report = self.buildSecurityReport(
                        networkInfo: networkInfo,
                        advertisingInfo: advertisingInfo
                    )

                    let encryptedPayload = try self.encryption.encrypt(
                        report: report,
                        publicKeyPEM: publicKey
                    )

                    let registrationClient = RegistrationClient(
                        httpClient: self.httpClient
                    )

                    registrationClient.register(
                        encryptedPayload: encryptedPayload,
                        apiKey: apiKey,
                        projectId: projectId
                    ) { [weak self] registrationResult in
                        guard let self else {
                            completion(
                                .failure(DataCollectorError.instanceUnavailable)
                            )
                            return
                        }

                        switch registrationResult {
                        case .success(let registration):
                            do {
                                try self.deviceIdStorage.saveDeviceId(
                                    registration.deviceId
                                )

                                self.startRuntimeMonitoring()

                                let verificationClient = VerificationClient(
                                    httpClient: self.httpClient
                                )

                                verificationClient.verify(
                                    route: route,
                                    token: registration.token,
                                    completion: completion
                                )

                            } catch {
                                completion(.failure(error))
                            }

                        case .failure(let error):
                            completion(.failure(error))
                        }
                    }

                } catch {
                    completion(.failure(error))
                }
            }

        } catch {
            completion(.failure(error))
        }
    }

    private func buildSecurityReport(
        networkInfo: [String: Any],
        advertisingInfo: [String: Any]
    ) -> [String: Any] {
        return [
            "device_info": deviceInfoCollector.collect(),
            "hardware_info": hardwareInfoCollector.collect(),
            "operating_system": operatingSystemCollector.collect(),
            "application_info": applicationInfoCollector.collect(),
            "application_integrity": applicationIntegrityCollector.collect(),
            "network_info": networkInfo,
            "advertising_info": advertisingInfo,
            "root_detection": rootDetector.collect(),
            "emulator_detection": emulatorDetector.collect(),
            "debugger_detection": debuggerDetector.collect(),
            "developer_options": developerOptionsDetector.collect(),
            "instrumentation_detection": instrumentationDetector.collect(),
            "reverse_engineering_detection": unsupportedDetection(
                reason: "No iOS reverse-engineering detector has been implemented yet."
            ),
            "scraping_detection": unsupportedDetection(
                reason: "No iOS scraping detector has been implemented yet."
            ),
            "runtime_tampering": unsupportedDetection(
                reason: "No iOS runtime-tampering detector has been implemented yet."
            )
        ]
    }

    private func unsupportedDetection(
        reason: String
    ) -> [String: Any] {
        return [
            "available": false,
            "detected": NSNull(),
            "detection_status": "unsupported",
            "reason": reason
        ]
    }

    private func getCredentials() throws -> (String, String) {
        guard let apiKey = Bundle.main.object(
            forInfoDictionaryKey: "APP_SECURITY_API_KEY"
        ) as? String,
        !apiKey.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty else {
            throw DataCollectorError.missingAPIKey
        }

        guard let projectId = Bundle.main.object(
            forInfoDictionaryKey: "APP_SECURITY_PROJECT_ID"
        ) as? String,
        !projectId.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty else {
            throw DataCollectorError.missingProjectId
        }

        return (apiKey, projectId)
    }

    private func loadServerPublicKey() throws -> String {
        guard let keyURL = Bundle.module.url(
            forResource: Self.publicKeyAsset,
            withExtension: "pem"
        ) else {
            throw DataCollectorError.publicKeyNotFound
        }

        let pem = try String(
            contentsOf: keyURL,
            encoding: .utf8
        )

        guard !pem.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty else {
            throw DataCollectorError.emptyPublicKey
        }

        return pem
    }

    private func validateRoute(_ route: String) throws {
        guard let components = URLComponents(string: route),
              components.scheme?.lowercased() == "https",
              let host = components.host,
              !host.isEmpty else {
            throw DataCollectorError.invalidRoute
        }

        guard components.user == nil,
              components.password == nil,
              components.fragment == nil else {
            throw DataCollectorError.invalidRoute
        }
    }

    private func startRuntimeMonitoring() {
        monitorLock.lock()
        defer {
            monitorLock.unlock()
        }

        guard runtimeMonitor == nil else {
            return
        }

        let monitor = RuntimeSecurityMonitor(
            onDetection: { report in
                // Runtime reporting will be connected to the
                // server after matching the Android implementation.
                _ = report
            },
            onReportError: { error in
                // Runtime monitoring errors are handled here.
                _ = error
            }
        )

        runtimeMonitor = monitor
        monitor.startMonitoring()
    }

    func stopRuntimeMonitoring() {
        monitorLock.lock()

        let monitor = runtimeMonitor
        runtimeMonitor = nil

        monitorLock.unlock()

        monitor?.stopMonitoring()
    }
}

enum DataCollectorError: LocalizedError {
    case instanceUnavailable
    case missingAPIKey
    case missingProjectId
    case publicKeyNotFound
    case emptyPublicKey
    case invalidRoute

    var errorDescription: String? {
        switch self {
        case .instanceUnavailable:
            return "AppSecure data collector is unavailable."

        case .missingAPIKey:
            return "APP_SECURITY_API_KEY is missing from Info.plist."

        case .missingProjectId:
            return "APP_SECURITY_PROJECT_ID is missing from Info.plist."

        case .publicKeyNotFound:
            return "appsecure_public.pem was not found in the plugin resources."

        case .emptyPublicKey:
            return "AppSecure public key is empty."

        case .invalidRoute:
            return "Invalid verification route. A valid HTTPS URL without credentials or fragments is required."
        }
    }
}