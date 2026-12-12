import Foundation
import UIKit

final class EmulatorDetectionCollector {
    func collect() -> [String: Any] {
        let simulator = isSimulator()
        let environmentIndicators = checkSimulatorEnvironment()

        return [
            "is_emulator": simulator,
            "is_simulator": simulator,
            "is_physical_device": !simulator,
            "emulator_detection_available": true,
            "detection_method": "compile_time_and_environment",
            "simulator_environment_indicators": environmentIndicators,
            "detection_status": simulator ? "detected" : "not_detected"
        ]
    }

    private func isSimulator() -> Bool {
        #if targetEnvironment(simulator)
        return true
        #else
        return false
        #endif
    }

    private func checkSimulatorEnvironment() -> [String] {
        var indicators: [String] = []

        #if targetEnvironment(simulator)
        indicators.append("target_environment_simulator")
        #endif

        let environment = ProcessInfo.processInfo.environment

        if environment["SIMULATOR_DEVICE_NAME"] != nil {
            indicators.append("simulator_device_name")
        }

        if environment["SIMULATOR_MODEL_IDENTIFIER"] != nil {
            indicators.append("simulator_model_identifier")
        }

        if environment["SIMULATOR_UDID"] != nil {
            indicators.append("simulator_udid")
        }

        return indicators
    }
}