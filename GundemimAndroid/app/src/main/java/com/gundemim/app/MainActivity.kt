package com.gundemim.app

import android.Manifest
import android.content.pm.PackageManager
import android.webkit.GeolocationPermissions
import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.os.Build
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private lateinit var web: WebView
    private val worker = Executors.newSingleThreadExecutor()
    private var pendingGeoOrigin: String? = null
    private var pendingGeoCallback: GeolocationPermissions.Callback? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(16, 26, 44)
        window.navigationBarColor = android.graphics.Color.rgb(16, 26, 44)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) window.decorView.systemUiVisibility = 0
        web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.allowFileAccess = true
        web.settings.setGeolocationEnabled(true)
        web.webChromeClient = object : WebChromeClient() {
            override fun onGeolocationPermissionsShowPrompt(origin: String, callback: GeolocationPermissions.Callback) {
                val fine = checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                val coarse = checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                if (fine || coarse) callback.invoke(origin, true, false)
                else {
                    pendingGeoOrigin = origin
                    pendingGeoCallback = callback
                    requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 410)
                }
            }
        }
        web.webViewClient = WebViewClient()
        web.addJavascriptInterface(AppBridge(), "AndroidApp")
        setContentView(web)
        web.loadUrl("file:///android_asset/index.html")
    }

    @Deprecated("Deprecated in Android API 23")
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 410) {
            val granted = grantResults.any { it == PackageManager.PERMISSION_GRANTED }
            pendingGeoOrigin?.let { pendingGeoCallback?.invoke(it, granted, false) }
            pendingGeoCallback = null
            pendingGeoOrigin = null
        }
    }

    inner class AppBridge {
        @JavascriptInterface
        fun loadNews(category: String) {
            worker.execute {
                val result = JSONArray()
                val query = when (category.lowercase()) {
                    "hepsi" -> "Türkiye dünya ekonomi spor futbol basketbol teknoloji bilim son dakika haberleri"
                    "türkiye" -> "Türkiye son dakika siyaset gündem yerel haberler"
                    "dünya" -> "dünya uluslararası son dakika haberleri"
                    "ekonomi" -> "Türkiye ekonomi piyasalar enflasyon döviz altın"
                    "spor" -> "Türkiye spor futbol Süper Lig milli takım basketbol voleybol transfer"
                    "teknoloji" -> "teknoloji bilim yapay zeka uzay siber güvenlik haberleri"
                    else -> "Türkiye son dakika gündem haberleri"
                }
                val encoded = URLEncoder.encode(query, "UTF-8")
                val feed = "https://news.google.com/rss/search?q=$encoded&hl=tr&gl=TR&ceid=TR:tr"
                try {
                    val connection = URL(feed).openConnection() as HttpURLConnection
                    connection.connectTimeout = 12000
                    connection.readTimeout = 12000
                    connection.setRequestProperty("User-Agent", "Mozilla/5.0 GundemimAndroid")
                    connection.inputStream.use { input ->
                        val parser = XmlPullParserFactory.newInstance().newPullParser()
                        parser.setInput(input, "UTF-8")
                        var event = parser.eventType
                        var inItem = false
                        var title = ""
                        var link = ""
                        var pubDate = ""
                        var description = ""
                        while (event != XmlPullParser.END_DOCUMENT && result.length() < 25) {
                            when (event) {
                                XmlPullParser.START_TAG -> when (parser.name.lowercase()) {
                                    "item" -> { inItem = true; title = ""; link = ""; pubDate = ""; description = "" }
                                    "title" -> if (inItem) title = parser.nextText()
                                    "link" -> if (inItem) link = parser.nextText()
                                    "pubdate" -> if (inItem) pubDate = parser.nextText()
                                    "description" -> if (inItem) description = parser.nextText()
                                }
                                XmlPullParser.END_TAG -> if (parser.name.equals("item", true) && inItem) {
                                    if (title.isNotBlank() && link.isNotBlank()) {
                                        result.put(JSONObject()
                                            .put("title", title.replace(Regex("<[^>]*>"), "").trim())
                                            .put("link", link)
                                            .put("date", pubDate)
                                            .put("description", description.replace(Regex("<[^>]*>"), " ").trim()))
                                    }
                                    inItem = false
                                }
                            }
                            event = parser.next()
                        }
                    }
                    connection.disconnect()
                } catch (_: Exception) { }
                runOnUiThread {
                    web.evaluateJavascript("window.onNewsLoaded(${JSONObject.quote(category)},${JSONObject.quote(result.toString())})", null)
                }
            }
        }

        @JavascriptInterface
        fun loadWeather(latitude: Double, longitude: Double, city: String) {
            worker.execute {
                var payload = JSONObject().put("error", "Hava durumu alınamadı").put("city", city)
                try {
                    val endpoint = "https://api.open-meteo.com/v1/forecast?latitude=$latitude&longitude=$longitude&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m&hourly=temperature_2m,precipitation_probability&daily=weather_code,temperature_2m_max,temperature_2m_min&forecast_days=3&timezone=auto"
                    val connection = URL(endpoint).openConnection() as HttpURLConnection
                    connection.connectTimeout = 12000
                    connection.readTimeout = 12000
                    val body = connection.inputStream.bufferedReader().use { it.readText() }
                    payload = JSONObject(body).put("city", city)
                    connection.disconnect()
                } catch (_: Exception) { }
                runOnUiThread {
                    web.evaluateJavascript("window.onWeatherLoaded(${JSONObject.quote(payload.toString())})", null)
                }
            }
        }

        @JavascriptInterface
        fun loadEarthquakes() {
            worker.execute {
                val result = JSONArray()
                try {
                    val connection = URL("https://earthquake.usgs.gov/earthquakes/feed/v1.0/summary/all_day.geojson").openConnection() as HttpURLConnection
                    connection.connectTimeout = 12000
                    connection.readTimeout = 12000
                    val body = connection.inputStream.bufferedReader().use { it.readText() }
                    val features = JSONObject(body).optJSONArray("features") ?: JSONArray()
                    for (i in 0 until minOf(features.length(), 30)) {
                        val feature = features.optJSONObject(i) ?: continue
                        val properties = feature.optJSONObject("properties") ?: continue
                        val geometry = feature.optJSONObject("geometry")?.optJSONArray("coordinates") ?: JSONArray()
                        result.put(JSONObject()
                            .put("magnitude", properties.optDouble("mag", 0.0))
                            .put("place", properties.optString("place", "Konum bilgisi yok"))
                            .put("time", properties.optLong("time", 0L))
                            .put("url", properties.optString("url", ""))
                            .put("depth", if (geometry.length() > 2) geometry.optDouble(2, 0.0) else 0.0))
                    }
                    connection.disconnect()
                } catch (_: Exception) { }
                runOnUiThread {
                    web.evaluateJavascript("window.onEarthquakesLoaded(" + JSONObject.quote(result.toString()) + ")", null)
                }
            }
        }
    }

    @Deprecated("Deprecated in Android API 33")
    override fun onBackPressed() {
        if (web.canGoBack()) web.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        web.destroy()
        worker.shutdown()
        super.onDestroy()
    }
}
