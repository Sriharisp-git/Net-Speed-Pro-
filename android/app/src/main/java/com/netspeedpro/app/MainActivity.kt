package com.netspeedpro.app

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.telephony.*
import android.webkit.*
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : Activity() {
    private lateinit var web: WebView
    private val requestCode = 700

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.allowFileAccess = true
        web.settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        web.addJavascriptInterface(AndroidBridge(), "AndroidBridge")
        web.webViewClient = WebViewClient()
        setContentView(web)
        web.loadUrl("file:///android_asset/index.html")
        requestPermissions(
            arrayOf(
                Manifest.permission.READ_PHONE_STATE,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ),
            requestCode
        )
    }

    inner class AndroidBridge {
        @SuppressLint("MissingPermission")
        @JavascriptInterface
        fun getNetworkSnapshot(): String {
            val out = JSONObject()
            try {
                val tm = getSystemService(TELEPHONY_SERVICE) as TelephonyManager
                val operator = tm.networkOperatorName ?: "Unknown"
                out.put("operator", operator)

                val cells = if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    tm.allCellInfo
                } else {
                    null
                }

                var bestDbm: Int? = null
                var bestId: String? = null
                var bestRadio = "Unknown"

                cells?.forEach { cell ->
                    val strength = cell.cellSignalStrength.dbm
                    if (bestDbm == null || strength > bestDbm!!) {
                        bestDbm = strength
                        when (cell) {
                            is CellInfoLte -> {
                                bestRadio = "4G LTE"
                                bestId = cell.cellIdentity.ci.toString()
                            }
                            is CellInfoNr -> {
                                bestRadio = "5G NR"
                                val nrId = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                    cell.cellIdentity as? CellIdentityNr
                                } else {
                                    null
                                }
                                bestId = nrId?.nci
                                    ?.takeIf { it != CellInfo.UNAVAILABLE.toLong() }
                                    ?.toString() ?: "Unavailable"
                            }
                            is CellInfoWcdma -> {
                                bestRadio = "3G"
                                bestId = cell.cellIdentity.cid.toString()
                            }
                            is CellInfoGsm -> {
                                bestRadio = "2G"
                                bestId = cell.cellIdentity.cid.toString()
                            }
                            else -> {
                                bestRadio = "Cellular"
                                bestId = "Unavailable"
                            }
                        }
                    }
                }

                if (bestDbm != null) out.put("dbm", bestDbm)
                if (bestId != null) out.put("cellId", bestId)
                out.put("radio", bestRadio)

                val sims = JSONArray()
                val sm = getSystemService(TELEPHONY_SUBSCRIPTION_SERVICE) as SubscriptionManager
                if (checkSelfPermission(Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED) {
                    sm.activeSubscriptionInfoList?.forEach { info ->
                        val s = JSONObject()
                        s.put("operator", info.carrierName?.toString() ?: "Unknown")
                        s.put("slot", info.simSlotIndex)
                        sims.put(s)
                    }
                }
                out.put("sims", sims)
            } catch (e: Exception) {
                out.put("error", e.message ?: "Permission or device limitation")
            }
            return out.toString()
        }
    }
}
