import Foundation

final class ApplicationIntegrityCollector {
    func collect() -> [String: Any] {
        let bundle = Bundle.main
        let fileManager = FileManager.default
        let bundlePath = bundle.bundlePath
        let executablePath = bundle.executableURL?.path

        let signaturePath = (
            bundlePath as NSString
        ).appendingPathComponent("_CodeSignature/CodeResources")

        let provisioningProfilePath = (
            bundlePath as NSString
        ).appendingPathComponent("embedded.mobileprovision")

        let signatureResourceExists = fileManager.fileExists(
            atPath: signaturePath
        )

        let provisioningProfileExists = fileManager.fileExists(
            atPath: provisioningProfilePath
        )

        let executableExists: Bool

        if let executablePath {
            executableExists = fileManager.fileExists(
                atPath: executablePath
            )
        } else {
            executableExists = false
        }

        return [
            "bundle_identifier": bundle.bundleIdentifier ?? "unknown",
            "bundle_path": bundlePath,
            "executable_path": executablePath ?? "unknown",
            "signature_resource_exists": signatureResourceExists,
            "provisioning_profile_exists": provisioningProfileExists,
            "executable_exists": executableExists,
            "bundle_in_application_directory": isInApplicationDirectory(
                bundlePath
            ),
            "integrity_check_status": "basic_indicators_only"
        ]
    }

    private func isInApplicationDirectory(_ path: String) -> Bool {
        let standardizedPath = URL(
            fileURLWithPath: path
        ).standardizedFileURL.path

        let applicationDirectory = URL(
            fileURLWithPath: "/private/var/containers/Bundle/Application",
            isDirectory: true
        ).standardizedFileURL.path

        return standardizedPath.hasPrefix(
            applicationDirectory + "/"
        )
    }
}