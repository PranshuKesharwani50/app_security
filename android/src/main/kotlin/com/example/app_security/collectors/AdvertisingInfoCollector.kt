// package com.example.app_security.collectors

// import android.content.Context
// import com.google.android.gms.ads.identifier.AdvertisingIdClient
// import kotlinx.coroutines.Dispatchers
// import kotlinx.coroutines.withContext
// import org.json.JSONObject

// class AdvertisingInfoCollector(private val context: Context) {

//     suspend fun collect(): JSONObject = withContext(Dispatchers.IO) {
//         try {
//             val info = AdvertisingIdClient.getAdvertisingIdInfo(context)

//             JSONObject().apply {
//                 put("advertising_id", info.id ?: JSONObject.NULL)
//                 put("limit_ad_tracking", info.isLimitAdTrackingEnabled)
//                 put("available", true)
//             }
//         } catch (e: Exception) {
//             JSONObject().apply {
//                 put("advertising_id", JSONObject.NULL)
//                 put("limit_ad_tracking", JSONObject.NULL)
//                 put("available", false)
//                 put("error", e.message ?: "Advertising ID unavailable")
//             }
//         }
//     }
// }





package com.example.app_security.collectors

import android.content.Context
import com.google.android.gms.ads.identifier.AdvertisingIdClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class AdvertisingInfoCollector(private val context: Context) {
    suspend fun collect(): JSONObject = withContext(Dispatchers.IO) {
        val info = AdvertisingIdClient.getAdvertisingIdInfo(context)
        JSONObject().apply {
            put("advertising_id", info.id ?: JSONObject.NULL)
            put("limit_ad_tracking", info.isLimitAdTrackingEnabled)
            put("available", true)
        }
    }
}