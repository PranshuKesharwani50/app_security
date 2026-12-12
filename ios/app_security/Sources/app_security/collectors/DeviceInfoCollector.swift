import Foundation
import UIKit

final class DeviceInfoCollector {

    func collect() -> [String: Any] {
        let device = UIDevice.current
        let processInfo = ProcessInfo.processInfo

        return [
            "manufacturer": "Apple",
            "device_name": device.name,
            "device_model": device.model,
            "localized_model": device.localizedModel,
            "system_name": device.systemName,
            "system_version": device.systemVersion,
            "device_orientation": orientationName(device.orientation),
            "is_physical_device": isPhysicalDevice(),
            "processor_count": processInfo.processorCount,
            "active_processor_count": processInfo.activeProcessorCount,
            "physical_memory": processInfo.physicalMemory,
            "system_uptime": processInfo.systemUptime,
            "device_category": deviceCategory()
        ]
    }

    private func isPhysicalDevice() -> Bool {
        #if targetEnvironment(simulator)
        return false
        #else
        return true
        #endif
    }

    private func orientationName(
        _ orientation: UIDeviceOrientation
    ) -> String {
        switch orientation {
        case .portrait:
            return "portrait"
        case .portraitUpsideDown:
            return "portrait_upside_down"
        case .landscapeLeft:
            return "landscape_left"
        case .landscapeRight:
            return "landscape_right"
        case .faceUp:
            return "face_up"
        case .faceDown:
            return "face_down"
        case .unknown:
            return "unknown"
        @unknown default:
            return "unknown"
        }
    }

    private func deviceCategory() -> String {
        switch UIDevice.current.userInterfaceIdiom {
        case .phone:
            return "phone"
        case .pad:
            return "tablet"
        case .tv:
            return "tv"
        case .carPlay:
            return "carplay"
        case .mac:
            return "mac"
        case .vision:
            return "vision"
        default:
            return "unknown"
        }
    }
}