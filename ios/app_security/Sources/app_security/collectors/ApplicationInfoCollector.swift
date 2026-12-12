import Foundation
import UIKit

final class ApplicationInfoCollector {
    func collect() -> [String: Any] {
        let bundle = Bundle.main
        let info = bundle.infoDictionary ?? [:]
        let application = UIApplication.shared

        return [
            "app_name": info["CFBundleDisplayName"] as? String
                ?? info["CFBundleName"] as? String
                ?? "unknown",
            "bundle_identifier": bundle.bundleIdentifier ?? "unknown",
            "app_version": info["CFBundleShortVersionString"] as? String
                ?? "unknown",
            "build_number": info["CFBundleVersion"] as? String
                ?? "unknown",
            "executable_name": info["CFBundleExecutable"] as? String
                ?? "unknown",
            "minimum_os_version": info["MinimumOSVersion"] as? String
                ?? "unknown",
            "app_path": bundle.bundlePath,
            "has_app_store_receipt": hasAppStoreReceipt(),
            "application_state": applicationState(application.applicationState)
        ]
    }

    private func hasAppStoreReceipt() -> Bool {
        guard let receiptURL = Bundle.main.appStoreReceiptURL else {
            return false
        }

        return FileManager.default.fileExists(
            atPath: receiptURL.path
        )
    }

    private func applicationState(
        _ state: UIApplication.State
    ) -> String {
        switch state {
        case .active:
            return "active"
        case .inactive:
            return "inactive"
        case .background:
            return "background"
        @unknown default:
            return "unknown"
        }
    }
}