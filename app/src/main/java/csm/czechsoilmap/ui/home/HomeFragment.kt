package csm.czechsoilmap.ui.home

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.Intent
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
import csm.czechsoilmap.data.cache.TileCacheManager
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

    @Inject
    lateinit var tileCacheManager: TileCacheManager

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
        observeTransectService()
    }

    private fun observeTransectService() {
        viewLifecycleOwner.lifecycleScope.launch {
            csm.czechsoilmap.service.TransectTrackingService.trackState.collect { points ->
                if (points.isNotEmpty()) {
                    val jsonArray = org.json.JSONArray()
                    for (p in points) {
                        val pt = org.json.JSONArray()
                        pt.put(p.longitude)
                        pt.put(p.latitude)
                        jsonArray.put(pt)
                    }
                    val jsonStr = jsonArray.toString()
                    _binding?.activityMainWebview?.evaluateJavascript(
                        "if (window.updateNativeTrackPoints) { window.updateNativeTrackPoints($jsonStr); }",
                        null
                    )
                }
            }
        }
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
        webSettings.cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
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

    fun triggerPendingSearch() {
        checkPendingSearch()
    }

    private fun checkPendingSearch() {
        val mainAct = activity as? MainActivity ?: return
        val soil = mainAct.pendingSoilSearch ?: return
        val webView = _binding?.activityMainWebview ?: return
        val escapedSoil = soil.replace("\\", "\\\\").replace("'", "\\'").replace("\n", " ").replace("\r", " ")
        webView.evaluateJavascript(
            "(function() { if (window.searchSoilOnMap) { window.searchSoilOnMap('$escapedSoil'); return true; } return false; })()"
        ) { result ->
            if (result == "true" || result == "\"true\"") {
                mainAct.pendingSoilSearch = null
            }
        }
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

        val isOffline = isNetworkUnavailable()
        return tileCacheManager.fetchTile(urlStr, request.requestHeaders, isOffline)
    }

    private fun isNetworkUnavailable(): Boolean {
        val cm = context?.getSystemService(Context.CONNECTIVITY_SERVICE) as? android.net.ConnectivityManager ?: return false
        val activeNet = cm.activeNetwork ?: return true
        val caps = cm.getNetworkCapabilities(activeNet) ?: return true
        return !caps.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET) ||
               !caps.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
    inner class AndroidBridge {
        @JavascriptInterface
        fun getLanguage(): String = getAppLanguage()

        @JavascriptInterface
        fun startBackgroundTracking(trackName: String) {
            val ctx = context ?: return
            val intent = Intent(ctx, csm.czechsoilmap.service.TransectTrackingService::class.java).apply {
                action = csm.czechsoilmap.service.TransectTrackingService.ACTION_START
                putExtra(csm.czechsoilmap.service.TransectTrackingService.EXTRA_TRACK_NAME, trackName)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ctx.startForegroundService(intent)
            } else {
                ctx.startService(intent)
            }
        }

        @JavascriptInterface
        fun stopBackgroundTracking(): String {
            val ctx = context ?: return "[]"
            val points = csm.czechsoilmap.service.TransectTrackingService.activePoints()
            val intent = Intent(ctx, csm.czechsoilmap.service.TransectTrackingService::class.java).apply {
                action = csm.czechsoilmap.service.TransectTrackingService.ACTION_STOP
            }
            ctx.startService(intent)

            val jsonArray = org.json.JSONArray()
            for (p in points) {
                val ptObj = org.json.JSONArray()
                ptObj.put(p.longitude)
                ptObj.put(p.latitude)
                jsonArray.put(ptObj)
            }
            return jsonArray.toString()
        }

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
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            homeViewModel.backupRecordsFromJson(jsonString)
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
