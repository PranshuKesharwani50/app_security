// package com.example.app_security.models

// data class CollectionResult(
//     val success: Boolean,
//     val report: SecurityReport?,
//     val error: String? = null
// ) {
//     companion object {
//         fun success(report: SecurityReport): CollectionResult {
//             return CollectionResult(
//                 success = true,
//                 report = report
//             )
//         }

//         fun failure(error: String): CollectionResult {
//             return CollectionResult(
//                 success = false,
//                 report = null,
//                 error = error
//             )
//         }
//     }
// }





package com.example.app_security.models

data class CollectionResult(
    val success: Boolean,
    val report: SecurityReport?,
    val error: String? = null
) {
    companion object {
        fun success(report: SecurityReport): CollectionResult {
            return CollectionResult(
                success = true,
                report = report
            )
        }

        fun failure(error: String): CollectionResult {
            return CollectionResult(
                success = false,
                report = null,
                error = error
            )
        }
    }
}