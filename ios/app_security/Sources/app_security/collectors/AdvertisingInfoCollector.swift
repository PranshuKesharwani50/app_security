import Foundation
import UIKit
import AdSupport
import AppTrackingTransparency

final class AdvertisingInfoCollector {
    func collect() -> [String: Any] {
        let authorizationStatus = trackingAuthorizationStatus()
        let trackingAuthorized = authorizationStatus == "authorized"

        let advertisingIdentifier: String

        if trackingAuthorized {
            advertisingIdentifier = ASIdentifierManager.shared()
                .advertisingIdentifier.uuidString
        } else {
            advertisingIdentifier = ""
        }

        let vendorIdentifier = UIDevice.current.identifierForVendor?.uuidString ?? ""

        return [
            "advertising_id": advertisingIdentifier,
            "advertising_id_available": !advertisingIdentifier.isEmpty,
            "vendor_id": vendorIdentifier,
            "vendor_id_available": !vendorIdentifier.isEmpty,
            "tracking_authorization_status": authorizationStatus,
            "is_tracking_authorized": trackingAuthorized
        ]
    }

    private func trackingAuthorizationStatus() -> String {
        if #available(iOS 14, *) {
            switch ATTrackingManager.trackingAuthorizationStatus {
            case .authorized:
                return "authorized"
            case .denied:
                return "denied"
            case .restricted:
                return "restricted"
            case .notDetermined:
                return "not_determined"
            @unknown default:
                return "unknown"
            }
        } else {
            return "not_available"
        }
    }
}