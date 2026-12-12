import Foundation
import Darwin

final class DebuggerDetectionCollector {
    func collect() -> [String: Any] {
        let debuggerAttached = isDebuggerAttached()

        return [
            "is_debugger_attached": debuggerAttached,
            "debugger_detection_available": true,
            "detection_method": "sysctl_p_traced",
            "detection_status": debuggerAttached ? "detected" : "not_detected"
        ]
    }

    private func isDebuggerAttached() -> Bool {
        var processInfo = kinfo_proc()
        var processInfoSize = MemoryLayout<kinfo_proc>.stride

        var mib: [Int32] = [
            CTL_KERN,
            KERN_PROC,
            KERN_PROC_PID,
            getpid()
        ]

        let result = mib.withUnsafeMutableBufferPointer { buffer in
            sysctl(
                buffer.baseAddress,
                u_int(buffer.count),
                &processInfo,
                &processInfoSize,
                nil,
                0
            )
        }

        guard result == 0 else {
            return false
        }

        return (processInfo.kp_proc.p_flag & P_TRACED) != 0
    }
}