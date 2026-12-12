import Foundation
import UIKit

final class OperatingSystemCollector {
    func collect() -> [String: Any] {
        let processInfo = ProcessInfo.processInfo
        let os = processInfo.operatingSystemVersion

        return [
            "platform": "iOS",
            "system_name": UIDevice.current.systemName,
            "system_version": UIDevice.current.systemVersion,
            "major_version": os.majorVersion,
            "minor_version": os.minorVersion,
            "patch_version": os.patchVersion,
            "kernel_version": processInfo.operatingSystemVersionString,
            "system_uptime": processInfo.systemUptime,
            "timezone": TimeZone.current.identifier,
            "timezone_offset_seconds": TimeZone.current.secondsFromGMT(),
            "locale": Locale.current.identifier,
            "preferred_languages": Locale.preferredLanguages,
            "is_simulator": isSimulator()
        ]
    }

    private func isSimulator() -> Bool {
        #if targetEnvironment(simulator)
        return true
        #else
        return false
        #endif
    }
}