import Foundation
import UIKit
import Darwin

final class HardwareInfoCollector {
    func collect() -> [String: Any] {
        let device = UIDevice.current
        let screen = UIScreen.main
        let processInfo = ProcessInfo.processInfo

        return [
            "hardware_identifier": hardwareIdentifier(),
            "hardware_model": hardwareModel(),
            "cpu_architecture": cpuArchitecture(),
            "cpu_core_count": processInfo.processorCount,
            "active_cpu_core_count": processInfo.activeProcessorCount,
            "physical_memory_bytes": processInfo.physicalMemory,
            "screen_width": screen.bounds.width,
            "screen_height": screen.bounds.height,
            "screen_scale": screen.scale,
            "battery_level": batteryLevel(device),
            "battery_state": batteryState(device)
        ]
    }

    private func hardwareIdentifier() -> String {
        var systemInfo = utsname()
        uname(&systemInfo)

        let capacity = MemoryLayout.size(
            ofValue: systemInfo.machine
        )

        return withUnsafePointer(to: &systemInfo.machine) { pointer in
            pointer.withMemoryRebound(
                to: CChar.self,
                capacity: capacity
            ) {
                String(cString: $0)
            }
        }
    }

    private func hardwareModel() -> String {
        return sysctlString("hw.model") ?? "unknown"
    }

    private func cpuArchitecture() -> String {
        #if arch(arm64)
        return "arm64"
        #elseif arch(x86_64)
        return "x86_64"
        #else
        return "unknown"
        #endif
    }

    private func sysctlString(_ name: String) -> String? {
        var size = 0

        guard sysctlbyname(name, nil, &size, nil, 0) == 0,
              size > 0 else {
            return nil
        }

        var value = [CChar](
            repeating: 0,
            count: size
        )

        guard sysctlbyname(name, &value, &size, nil, 0) == 0 else {
            return nil
        }

        return String(cString: value)
    }

    private func batteryLevel(_ device: UIDevice) -> Any {
        guard device.batteryLevel >= 0 else {
            return NSNull()
        }

        return Double(device.batteryLevel)
    }

    private func batteryState(_ device: UIDevice) -> String {
        switch device.batteryState {
        case .charging:
            return "charging"
        case .full:
            return "full"
        case .unplugged:
            return "unplugged"
        case .unknown:
            return "unknown"
        @unknown default:
            return "unknown"
        }
    }
}