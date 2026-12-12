import Foundation

final class RuntimeSecurityMonitor {
    typealias DetectionHandler = ([String: Any]) -> Void
    typealias ErrorHandler = (Error) -> Void

    private let jailbreakCollector: RootDetectionCollector
    private let debuggerCollector: DebuggerDetectionCollector
    private let instrumentationCollector: InstrumentationDetectionCollector

    private let monitoringInterval: TimeInterval
    private let onDetection: DetectionHandler
    private let onReportError: ErrorHandler

    private let monitoringQueue = DispatchQueue(
        label: "com.appsecurity.runtime.monitor",
        qos: .utility
    )

    private var timer: DispatchSourceTimer?
    private var isMonitoring = false

    private let stateLock = NSLock()
    private var previouslyDetected: Set<String> = []

    init(
        monitoringInterval: TimeInterval = 30,
        jailbreakCollector: RootDetectionCollector = RootDetectionCollector(),
        debuggerCollector: DebuggerDetectionCollector = DebuggerDetectionCollector(),
        instrumentationCollector: InstrumentationDetectionCollector = InstrumentationDetectionCollector(),
        onDetection: @escaping DetectionHandler,
        onReportError: @escaping ErrorHandler
    ) {
        self.monitoringInterval = max(5, monitoringInterval)
        self.jailbreakCollector = jailbreakCollector
        self.debuggerCollector = debuggerCollector
        self.instrumentationCollector = instrumentationCollector
        self.onDetection = onDetection
        self.onReportError = onReportError
    }

    func startMonitoring() {
        stateLock.lock()

        guard !isMonitoring else {
            stateLock.unlock()
            return
        }

        isMonitoring = true

        let timer = DispatchSource.makeTimerSource(
            queue: monitoringQueue
        )

        timer.schedule(
            deadline: .now(),
            repeating: monitoringInterval
        )

        timer.setEventHandler { [weak self] in
            self?.performSecurityCheck()
        }

        self.timer = timer

        stateLock.unlock()

        timer.resume()
    }

    func stopMonitoring() {
        stateLock.lock()

        guard isMonitoring else {
            stateLock.unlock()
            return
        }

        isMonitoring = false

        let currentTimer = timer
        timer = nil

        stateLock.unlock()

        currentTimer?.setEventHandler {}
        currentTimer?.cancel()
    }

    func isRunning() -> Bool {
        stateLock.lock()
        defer {
            stateLock.unlock()
        }

        return isMonitoring
    }

    private func performSecurityCheck() {
        do {
            let jailbreakReport = jailbreakCollector.collect()
            let debuggerReport = debuggerCollector.collect()
            let instrumentationReport = instrumentationCollector.collect()

            var detections: [[String: Any]] = []

            if jailbreakReport["is_jailbroken"] as? Bool == true {
                detections.append([
                    "type": "jailbreak",
                    "details": jailbreakReport
                ])
            }

            if debuggerReport["is_debugger_attached"] as? Bool == true {
                detections.append([
                    "type": "debugger",
                    "details": debuggerReport
                ])
            }

            if instrumentationReport["is_instrumentation_detected"] as? Bool == true {
                detections.append([
                    "type": "instrumentation",
                    "details": instrumentationReport
                ])
            }

            let currentDetectionTypes = Set(
                detections.compactMap {
                    $0["type"] as? String
                }
            )

            let newDetectionTypes = getNewDetections(
                currentDetectionTypes
            )

            guard !newDetectionTypes.isEmpty else {
                return
            }

            let newDetections = detections.filter {
                guard let type = $0["type"] as? String else {
                    return false
                }

                return newDetectionTypes.contains(type)
            }

            let report: [String: Any] = [
                "event": "runtime_security_detection",
                "platform": "ios",
                "timestamp": Int(
                    Date().timeIntervalSince1970 * 1000
                ),
                "detections": newDetections
            ]

            onDetection(report)

        } catch {
            onReportError(error)
        }
    }

    private func getNewDetections(
        _ currentDetections: Set<String>
    ) -> Set<String> {
        stateLock.lock()
        defer {
            stateLock.unlock()
        }

        let newDetections = currentDetections.subtracting(
            previouslyDetected
        )

        previouslyDetected = currentDetections

        return newDetections
    }
}