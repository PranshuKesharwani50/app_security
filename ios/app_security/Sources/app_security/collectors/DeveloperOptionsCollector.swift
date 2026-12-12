import Foundation

final class DeveloperOptionsCollector {
    func collect() -> [String: Any] {
        return [
            "developer_options_available": false,
            "developer_options_enabled": NSNull(),
            "developer_mode_available": false,
            "developer_mode_enabled": NSNull(),
            "detection_status": "unsupported",
            "platform": "ios",
            "reason": "iOS does not expose public APIs to inspect Developer Mode or developer options."
        ]
    }
}