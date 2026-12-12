import Foundation
import Darwin
import MachO

final class RootDetectionCollector {
    private let suspiciousPaths = [
        "/Applications/Cydia.app",
        "/Applications/Sileo.app",
        "/Applications/Zebra.app",
        "/Applications/Installer.app",
        "/Library/MobileSubstrate/MobileSubstrate.dylib",
        "/Library/MobileSubstrate/DynamicLibraries",
        "/usr/libexec/cydia",
        "/usr/bin/ssh",
        "/usr/sbin/sshd",
        "/etc/apt",
        "/private/var/lib/apt",
        "/private/var/lib/cydia",
        "/var/lib/dpkg",
        "/var/cache/apt",
        "/var/mobile/Library/SBSettings",
        "/private/var/stash",
        "/private/var/tmp/cydia.log",
        "/usr/lib/libhooker.dylib",
        "/usr/lib/libsubstitute.dylib"
    ]

    private let suspiciousLibraries = [
        "MobileSubstrate",
        "SubstrateLoader",
        "Substitute",
        "libhooker",
        "TweakInject",
        "ElleKit",
        "FridaGadget"
    ]

    func collect() -> [String: Any] {
        let detectedPaths = checkSuspiciousPaths()
        let detectedLibraries = checkSuspiciousLibraries()

        let isJailbroken = !detectedPaths.isEmpty ||
            !detectedLibraries.isEmpty

        return [
            "is_jailbroken": isJailbroken,
            "jailbreak_detection_available": true,
            "detection_method": "filesystem_and_loaded_libraries",
            "suspicious_paths": detectedPaths,
            "suspicious_libraries": detectedLibraries,
            "detection_status": isJailbroken ? "detected" : "not_detected"
        ]
    }

    private func checkSuspiciousPaths() -> [String] {
        return suspiciousPaths.filter {
            FileManager.default.fileExists(atPath: $0)
        }
    }

    private func checkSuspiciousLibraries() -> [String] {
        var detectedLibraries: [String] = []

        let imageCount = _dyld_image_count()

        for index in 0..<imageCount {
            guard let imageName = _dyld_get_image_name(index) else {
                continue
            }

            let libraryPath = String(cString: imageName)

            for suspiciousLibrary in suspiciousLibraries {
                if libraryPath.localizedCaseInsensitiveContains(
                    suspiciousLibrary
                ) {
                    detectedLibraries.append(libraryPath)
                    break
                }
            }
        }

        return Array(Set(detectedLibraries)).sorted()
    }
}