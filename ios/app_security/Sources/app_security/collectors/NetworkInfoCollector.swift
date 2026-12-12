import Foundation
import Network

final class NetworkInfoCollector {
    func collect(
        completion: @escaping ([String: Any]) -> Void
    ) {
        let monitor = NWPathMonitor()
        let monitorQueue = DispatchQueue(
            label: "com.appsecurity.network.collector"
        )

        let lock = NSLock()
        var completed = false

        func finish(_ result: [String: Any]) {
            lock.lock()

            guard !completed else {
                lock.unlock()
                return
            }

            completed = true
            lock.unlock()

            monitor.pathUpdateHandler = nil
            monitor.cancel()

            DispatchQueue.main.async {
                completion(result)
            }
        }

        monitor.pathUpdateHandler = { path in
            let result: [String: Any] = [
                "available": true,
                "is_connected": path.status == .satisfied,
                "connection_status": self.connectionStatus(path.status),
                "connection_type": self.connectionType(path),
                "is_wifi": path.usesInterfaceType(.wifi),
                "is_cellular": path.usesInterfaceType(.cellular),
                "is_wired_ethernet": path.usesInterfaceType(.wiredEthernet),
                "is_expensive": path.isExpensive,
                "is_constrained": path.isConstrained,
                "available_interfaces": self.availableInterfaces(path)
            ]

            finish(result)
        }

        monitor.start(queue: monitorQueue)

        monitorQueue.asyncAfter(deadline: .now() + 5) {
            finish([
                "available": false,
                "is_connected": NSNull(),
                "connection_status": "unknown",
                "connection_type": "unknown",
                "is_wifi": NSNull(),
                "is_cellular": NSNull(),
                "is_wired_ethernet": NSNull(),
                "is_expensive": NSNull(),
                "is_constrained": NSNull(),
                "available_interfaces": [],
                "error": "Network information collection timed out."
            ])
        }
    }

    private func connectionStatus(
        _ status: NWPath.Status
    ) -> String {
        switch status {
        case .satisfied:
            return "connected"
        case .unsatisfied:
            return "disconnected"
        case .requiresConnection:
            return "requires_connection"
        @unknown default:
            return "unknown"
        }
    }

    private func connectionType(_ path: NWPath) -> String {
        if path.usesInterfaceType(.wifi) {
            return "wifi"
        }

        if path.usesInterfaceType(.cellular) {
            return "cellular"
        }

        if path.usesInterfaceType(.wiredEthernet) {
            return "ethernet"
        }

        if path.usesInterfaceType(.loopback) {
            return "loopback"
        }

        return "other"
    }

    private func availableInterfaces(
        _ path: NWPath
    ) -> [String] {
        return Array(
            Set(path.availableInterfaces.map {
                interfaceName($0.type)
            })
        ).sorted()
    }

    private func interfaceName(
        _ type: NWInterface.InterfaceType
    ) -> String {
        switch type {
        case .wifi:
            return "wifi"
        case .cellular:
            return "cellular"
        case .wiredEthernet:
            return "ethernet"
        case .loopback:
            return "loopback"
        case .other:
            return "other"
        @unknown default:
            return "unknown"
        }
    }
}