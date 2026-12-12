import Foundation
import MachO
import Darwin

final class InstrumentationDetectionCollector {
    private let suspiciousLibraries = [
        "frida",
        "fridagadget",
        "mobilesubstrate",
        "substrate",
        "substitute",
        "ellekit",
        "libhooker",
        "cycript",
        "libcycript"
    ]

    private let suspiciousEnvironmentVariables = [
        "DYLD_INSERT_LIBRARIES",
        "DYLD_LIBRARY_PATH",
        "FRIDA"
    ]

    func collect() -> [String: Any] {
        let detectedLibraries = checkLoadedLibraries()
        let detectedEnvironmentVariables = checkEnvironmentVariables()

        let detected = !detectedLibraries.isEmpty ||
            !detectedEnvironmentVariables.isEmpty

        return [
            "is_instrumentation_detected": detected,
            "instrumentation_detection_available": true,
            "detection_method": "loaded_libraries_and_environment",
            "suspicious_libraries": detectedLibraries,
            "suspicious_environment_variables": detectedEnvironmentVariables,
            "detection_status": detected ? "detected" : "not_detected"
        ]
    }

    private func checkLoadedLibraries() -> [String] {
        var detected: [String] = []

        let imageCount = _dyld_image_count()

        for index in 0..<imageCount {
            guard let imageName = _dyld_get_image_name(index) else {
                continue
            }

            let libraryPath = String(cString: imageName)
            let normalizedPath = libraryPath.lowercased()

            if suspiciousLibraries.contains(where: {
                normalizedPath.contains($0)
            }) {
                detected.append(libraryPath)
            }
        }

        return Array(Set(detected)).sorted()
    }

    private func checkEnvironmentVariables() -> [String] {
        let environment = ProcessInfo.processInfo.environment

        return suspiciousEnvironmentVariables.filter { key in
            guard let value = environment[key],
                  !value.isEmpty else {
                return false
            }

            return true
        }
    }
}