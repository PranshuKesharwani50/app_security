// package com.example.app_security.collectors

// import android.content.Context
// import android.net.ConnectivityManager
// import android.net.NetworkCapabilities
// import org.json.JSONObject

// class NetworkInfoCollector(private val context: Context) {

//     fun collect(): JSONObject {
//         return try {
//             val manager = context.getSystemService(
//                 Context.CONNECTIVITY_SERVICE
//             ) as ConnectivityManager

//             val network = manager.activeNetwork
//             val capabilities = network?.let {
//                 manager.getNetworkCapabilities(it)
//             }

//             JSONObject().apply {
//                 put("connected", capabilities != null)

//                 put(
//                     "wifi",
//                     capabilities?.hasTransport(
//                         NetworkCapabilities.TRANSPORT_WIFI
//                     ) == true
//                 )

//                 put(
//                     "cellular",
//                     capabilities?.hasTransport(
//                         NetworkCapabilities.TRANSPORT_CELLULAR
//                     ) == true
//                 )

//                 put(
//                     "ethernet",
//                     capabilities?.hasTransport(
//                         NetworkCapabilities.TRANSPORT_ETHERNET
//                     ) == true
//                 )

//                 put(
//                     "vpn",
//                     capabilities?.hasTransport(
//                         NetworkCapabilities.TRANSPORT_VPN
//                     ) == true
//                 )

//                 put(
//                     "bluetooth",
//                     capabilities?.hasTransport(
//                         NetworkCapabilities.TRANSPORT_BLUETOOTH
//                     ) == true
//                 )

//                 put(
//                     "validated",
//                     capabilities?.hasCapability(
//                         NetworkCapabilities.NET_CAPABILITY_VALIDATED
//                     ) == true
//                 )

//                 put("metered", manager.isActiveNetworkMetered)
//             }
//         } catch (e: Exception) {
//             JSONObject().apply {
//                 put("connected", false)
//                 put("status", "error")
//                 put("error", e.message ?: "Network information unavailable")
//             }
//         }
//     }
// }




package com.example.app_security.collectors

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import org.json.JSONObject

class NetworkInfoCollector(private val context: Context) {
    fun collect(): JSONObject {
        val manager = context.getSystemService(
            Context.CONNECTIVITY_SERVICE
        ) as ConnectivityManager

        val network = manager.activeNetwork
        val capabilities = network?.let {
            manager.getNetworkCapabilities(it)
        }

        return JSONObject().apply {
            put("connected", capabilities != null)
            put(
                "wifi",
                capabilities?.hasTransport(
                    NetworkCapabilities.TRANSPORT_WIFI
                ) == true
            )
            put(
                "cellular",
                capabilities?.hasTransport(
                    NetworkCapabilities.TRANSPORT_CELLULAR
                ) == true
            )
            put(
                "ethernet",
                capabilities?.hasTransport(
                    NetworkCapabilities.TRANSPORT_ETHERNET
                ) == true
            )
            put(
                "vpn",
                capabilities?.hasTransport(
                    NetworkCapabilities.TRANSPORT_VPN
                ) == true
            )
            put(
                "bluetooth",
                capabilities?.hasTransport(
                    NetworkCapabilities.TRANSPORT_BLUETOOTH
                ) == true
            )
            put(
                "validated",
                capabilities?.hasCapability(
                    NetworkCapabilities.NET_CAPABILITY_VALIDATED
                ) == true
            )
            put("metered", manager.isActiveNetworkMetered)
        }
    }
}