package csm.czechsoilmap.ui.home

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.GeolocationPermissions
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.webkit.WebViewAssetLoader
import csm.czechsoilmap.MainActivity
import csm.czechsoilmap.R
import csm.czechsoilmap.databinding.FragmentHomeBinding
import csm.czechsoilmap.data.repository.SoilRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

@AndroidEntryPoint
class HomeFragment : Fragment() {

    @Inject
    lateinit var soilRepository: SoilRepository

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val homeViewModel: HomeViewModel by viewModels()

    private val requestLocationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val isGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (isGranted) {
            _binding?.activityMainWebview?.reload()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupWebView(savedInstanceState)
        checkLocationPermission()
        setupBackPressHandler()
        setupFabControls()
    }

    private fun setupFabControls() {
        binding.btnCloseLegend.setOnClickListener {
            binding.legendCard.isVisible = false
        }
    }

    private fun checkLocationPermission() {
        val hasFine = ContextCompat.checkSelfPermission(
            requireContext(), Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasFine && !hasCoarse) {
            requestLocationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun setupWebView(savedInstanceState: Bundle?) {
        val webView = binding.activityMainWebview
        val webSettings = webView.settings
        webSettings.javaScriptEnabled = true
        webSettings.domStorageEnabled = true
        webSettings.databaseEnabled = true
        webSettings.javaScriptCanOpenWindowsAutomatically = true
        webSettings.builtInZoomControls = false
        webSettings.setGeolocationEnabled(true)
        webSettings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        webSettings.allowFileAccess = true
        webSettings.userAgentString = "CzechSoilMap/0.5 (Android; https://humanearthlab.eu/)"

        val assetLoader = WebViewAssetLoader.Builder()
            .setDomain(WebViewAssetLoader.DEFAULT_DOMAIN)
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(requireContext()))
            .build()

        webView.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(
                view: WebView,
                request: WebResourceRequest
            ): WebResourceResponse? {
                val urlStr = request.url.toString()
                if (urlStr.contains("kpp.vumop.cz") || urlStr.contains("pudni_mapa50_rastr")) {
                    return WebResourceResponse("text/plain", "UTF-8", 403, "Forbidden", null, null)
                }
                if (urlStr.startsWith("https://mapy.geology.cz/") ||
                    urlStr.startsWith("https://ags.cuzk.cz/") ||
                    urlStr.startsWith("https://ags.cuzk.gov.cz/") ||
                    urlStr.startsWith("https://services.geology.gov.il/") ||
                    urlStr.startsWith("https://rest.isric.org/") ||
                    urlStr.startsWith("https://macrostrat.org/") ||
                    urlStr.startsWith("https://api.open-meteo.com/")
                ) {
                    val proxied = proxyNetworkRequest(request)
                    if (proxied != null) return proxied
                }
                return assetLoader.shouldInterceptRequest(request.url)
            }

            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ): Boolean {
                val url = request.url.toString()
                if (url.startsWith("https://${WebViewAssetLoader.DEFAULT_DOMAIN}") ||
                    url.startsWith("https://appassets.android.net")
                ) {
                    return false
                }
                try {
                    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, request.url)
                    startActivity(intent)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                return true
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                val lang = getAppLanguage()
                view?.evaluateJavascript("if (window.setAppLanguage) { window.setAppLanguage('$lang'); }", null)
                val isNight = (resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES
                view?.evaluateJavascript("if (window.setDarkMode) { window.setDarkMode($isNight); }", null)
                checkPendingSearch()
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onGeolocationPermissionsShowPrompt(
                origin: String,
                callback: GeolocationPermissions.Callback
            ) {
                val hasFine = ContextCompat.checkSelfPermission(
                    requireContext(), Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                val hasCoarse = ContextCompat.checkSelfPermission(
                    requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

                callback.invoke(origin, hasFine || hasCoarse, false)
            }
        }

        webView.addJavascriptInterface(AndroidBridge(), "AndroidBridge")

        val langCode = getAppLanguage()
        val targetUrl = "https://${WebViewAssetLoader.DEFAULT_DOMAIN}/assets/191215leaflet.html?lang=$langCode"

        if (savedInstanceState != null) {
            val restored = webView.restoreState(savedInstanceState)
            if (restored == null || webView.url.isNullOrEmpty()) {
                webView.loadUrl(targetUrl)
            }
        } else {
            webView.loadUrl(targetUrl)
        }
    }

    private fun setupBackPressHandler() {
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    val webView = _binding?.activityMainWebview
                    if (webView != null && webView.canGoBack()) {
                        webView.goBack()
                    } else {
                        isEnabled = false
                        requireActivity().onBackPressedDispatcher.onBackPressed()
                    }
                }
            }
        )
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        _binding?.activityMainWebview?.saveState(outState)
    }

    override fun onDestroyView() {
        _binding?.activityMainWebview?.apply {
            stopLoading()
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()
            destroy()
        }
        _binding = null
        super.onDestroyView()
    }

    override fun onResume() {
        super.onResume()
        val lang = getAppLanguage()
        _binding?.activityMainWebview?.evaluateJavascript("if (window.setAppLanguage) { window.setAppLanguage('$lang'); }", null)
        val isNight = (resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES
        _binding?.activityMainWebview?.evaluateJavascript("if (window.setDarkMode) { window.setDarkMode($isNight); }", null)
        checkPendingSearch()
    }

    private fun checkPendingSearch() {
        val mainAct = activity as? MainActivity ?: return
        val soil = mainAct.pendingSoilSearch ?: return
        mainAct.pendingSoilSearch = null
        _binding?.activityMainWebview?.evaluateJavascript(
            "if (window.searchSoilOnMap) { window.searchSoilOnMap('$soil'); }",
            null
        )
    }

    private fun getAppLanguage(): String {
        val context = context ?: return "en"
        val prefs = context.getSharedPreferences("CSM_PREFS", Context.MODE_PRIVATE)
        val lang = prefs.getString("APP_LANG", null)
            ?: resources.configuration.locales[0].language
        return if (lang.startsWith("cs")) "cs" else "en"
    }

    private fun proxyNetworkRequest(request: WebResourceRequest): WebResourceResponse? {
        val urlStr = request.url.toString()
        val method = request.method.uppercase()

        if (method == "OPTIONS") {
            val corsHeaders = mapOf(
                "Access-Control-Allow-Origin" to "*",
                "Access-Control-Allow-Methods" to "GET, POST, OPTIONS",
                "Access-Control-Allow-Headers" to "*"
            )
            return WebResourceResponse("text/plain", "UTF-8", 200, "OK", corsHeaders, java.io.ByteArrayInputStream(ByteArray(0)))
        }

        return try {
            val url = java.net.URL(urlStr)
            val connection = (url.openConnection() as java.net.HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 10000
                readTimeout = 15000
                instanceFollowRedirects = true
                var hasUserAgent = false
                request.requestHeaders?.forEach { (headerName, headerValue) ->
                    if (!headerName.equals("Host", ignoreCase = true) &&
                        !headerName.equals("Origin", ignoreCase = true) &&
                        !headerName.equals("Accept-Encoding", ignoreCase = true)
                    ) {
                        if (headerName.equals("User-Agent", ignoreCase = true)) {
                            hasUserAgent = true
                        }
                        setRequestProperty(headerName, headerValue)
                    }
                }
                setRequestProperty("Accept-Encoding", "identity")
                if (!hasUserAgent) {
                    setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36 CzechSoilMap/0.5")
                }
            }

            val statusCode = connection.responseCode
            val reasonPhrase = connection.responseMessage ?: "OK"
            var mimeType = connection.contentType ?: "text/plain"
            var encoding = "UTF-8"
            if (mimeType.contains(";")) {
                val parts = mimeType.split(";")
                mimeType = parts[0].trim()
                for (i in 1 until parts.size) {
                    val p = parts[i].trim()
                    if (p.lowercase().startsWith("charset=")) {
                        encoding = p.substring(8).trim()
                    }
                }
            }

            var stream: java.io.InputStream = if (statusCode >= 400) {
                connection.errorStream ?: connection.inputStream
            } else {
                connection.inputStream
            }

            val contentEncoding = connection.contentEncoding
            if (contentEncoding != null && contentEncoding.equals("gzip", ignoreCase = true)) {
                stream = java.util.zip.GZIPInputStream(stream)
            }

            val responseHeaders = mutableMapOf<String, String>()
            connection.headerFields?.forEach { (headerName, headerValues) ->
                if (headerName != null && headerValues.isNotEmpty()) {
                    if (!headerName.equals("Content-Encoding", ignoreCase = true) &&
                        !headerName.equals("Content-Length", ignoreCase = true)
                    ) {
                        responseHeaders[headerName] = headerValues[0]
                    }
                }
            }
            responseHeaders["Access-Control-Allow-Origin"] = "*"
            responseHeaders["Access-Control-Allow-Methods"] = "GET, POST, OPTIONS"
            responseHeaders["Access-Control-Allow-Headers"] = "*"
            WebResourceResponse(mimeType, encoding, statusCode, if (reasonPhrase.isBlank()) "OK" else reasonPhrase, responseHeaders, stream)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    inner class AndroidBridge {
        @JavascriptInterface
        fun getLanguage(): String = getAppLanguage()

        @JavascriptInterface
        fun setLanguage(lang: String) {
            activity?.runOnUiThread {
                (activity as? MainActivity)?.setLanguage(lang)
            }
        }

        @JavascriptInterface
        fun toggleLegend() {
            activity?.runOnUiThread {
                _binding?.legendCard?.let { card ->
                    card.isVisible = !card.isVisible
                }
            }
        }

        @JavascriptInterface
        fun backupData(jsonString: String) {
            viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
                try {
                    val appContext = context?.applicationContext ?: return@launch
                    val backupFile = File(appContext.getExternalFilesDir(null), "csm_field_backup.json")
                    backupFile.writeText(jsonString)

                    // Also save JSON records to Room DB
                    val jsonObj = org.json.JSONObject(jsonString)
                    if (jsonObj.has("records")) {
                        val recordsArray = jsonObj.getJSONArray("records")
                        for (i in 0 until recordsArray.length()) {
                            val item = recordsArray.getJSONObject(i)
                            val lat = item.optDouble("lat", item.optDouble("latitude", 0.0))
                            val lng = item.optDouble("lng", item.optDouble("longitude", 0.0))
                            val title = item.optString("title", item.optString("name", "Terénní bod"))
                            val notes = item.optString("notes", "")
                            val soilType = item.optString("soilType", "")

                            soilRepository.insertRecord(
                                csm.czechsoilmap.data.local.entity.FieldRecordEntity(
                                    title = title,
                                    latitude = lat,
                                    longitude = lng,
                                    soilType = soilType,
                                    notes = notes
                                )
                            )
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        @JavascriptInterface
        fun saveFile(filename: String, mimeType: String, base64Data: String) {
            viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
                try {
                    val decodedBytes = Base64.decode(base64Data, Base64.DEFAULT)
                    val appContext = context?.applicationContext ?: return@launch

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val values = ContentValues().apply {
                            put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                        }
                        val resolver = appContext.contentResolver
                        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                        if (uri != null) {
                            resolver.openOutputStream(uri)?.use { os ->
                                os.write(decodedBytes)
                            }
                        } else {
                            throw Exception("Failed to create MediaStore entry")
                        }
                    } else {
                        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                        if (!downloadsDir.exists()) {
                            downloadsDir.mkdirs()
                        }
                        val outFile = File(downloadsDir, filename)
                        FileOutputStream(outFile).use { fos ->
                            fos.write(decodedBytes)
                        }
                    }

                    withContext(Dispatchers.Main) {
                        val message = getString(R.string.file_saved, filename)
                        Toast.makeText(appContext, message, Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        val errorMsg = getString(R.string.file_save_error, e.message ?: "")
                        Toast.makeText(context ?: return@withContext, errorMsg, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }
}
