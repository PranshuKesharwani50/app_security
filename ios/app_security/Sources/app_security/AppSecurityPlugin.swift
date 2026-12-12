import Flutter
import UIKit

public class AppSecurityPlugin: NSObject, FlutterPlugin, AppSecurityPluginApi {
    private let dataCollector: DataCollector

    override init() {
        self.dataCollector = DataCollector()
        super.init()
    }

    public static func register(with registrar: FlutterPluginRegistrar) {
        let instance = AppSecurityPlugin()
        AppSecurityPluginApiSetup.setUp(
            binaryMessenger: registrar.messenger(),
            api: instance
        )
    }

    public func getPlatformVersion() throws -> String {
        return "iOS \(UIDevice.current.systemVersion)"
    }

    public func initialize(route: String) async throws -> String {
        return try await withCheckedThrowingContinuation { continuation in
            dataCollector.collect(route: route) { result in
                continuation.resume(with: result)
            }
        }
    }
}