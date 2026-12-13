package csm.czechsoilmap

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.Toolbar
import androidx.core.os.LocaleListCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.color.DynamicColors
import com.google.android.material.navigation.NavigationView
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import csm.czechsoilmap.ui.components.OfflineStatusBar
import csm.czechsoilmap.ui.theme.CSMTheme
import csm.czechsoilmap.util.NetworkObserver
import csm.czechsoilmap.util.NetworkStatus
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var networkObserver: NetworkObserver

    private lateinit var appBarConfiguration: AppBarConfiguration

    var pendingSoilSearch: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        DynamicColors.applyToActivityIfAvailable(this)
        applySavedLanguage()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        val drawer: DrawerLayout = findViewById(R.id.drawer_layout)
        val navigationView: NavigationView = findViewById(R.id.nav_view)
        val bottomNav: BottomNavigationView = findViewById(R.id.bottom_navigation)

        ViewCompat.setOnApplyWindowInsetsListener(drawer) { _, insets ->
            val sysBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            toolbar.setPadding(0, sysBars.top, 0, 0)
            bottomNav.setPadding(0, 0, 0, sysBars.bottom)
            insets
        }

        appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.nav_map,
                R.id.nav_soillist,
                R.id.nav_datasources,
                R.id.nav_privacy,
                R.id.nav_license,
                R.id.nav_acknowledgment
            ),
            drawer
        )

        val navController = findNavController(R.id.nav_host_fragment)
        setupActionBarWithNavController(navController, appBarConfiguration)
        navigationView.setupWithNavController(navController)
        bottomNav.setupWithNavController(navController)

        val offlineStatusBar = findViewById<ComposeView>(R.id.offline_status_bar)
        offlineStatusBar?.setContent {
            OfflineStatusBanner(networkObserver)
        }

        initializeDrawerLangButtons(navigationView)
        handleSearchIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleSearchIntent(intent)
    }

    private fun handleSearchIntent(intent: Intent?) {
        val searchSoil = intent?.getStringExtra("SEARCH_SOIL_ON_MAP")
        if (!searchSoil.isNullOrEmpty()) {
            pendingSoilSearch = searchSoil
            try {
                val navController = findNavController(R.id.nav_host_fragment)
                navController.navigate(R.id.nav_map)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            intent.removeExtra("SEARCH_SOIL_ON_MAP")

            val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment)
            val currentFragment = navHostFragment?.childFragmentManager?.fragments?.firstOrNull()
            if (currentFragment is csm.czechsoilmap.ui.home.HomeFragment) {
                currentFragment.triggerPendingSearch()
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main, menu)
        val langItem = menu.findItem(R.id.action_language)
        val actionView = langItem?.actionView
        if (actionView != null) {
            setupLanguageToggleView(actionView)
        }
        return true
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment)
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }

    private fun applySavedLanguage() {
        val prefs = getSharedPreferences("CSM_PREFS", MODE_PRIVATE)
        val savedLang = prefs.getString("APP_LANG", null) ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (AppCompatDelegate.getApplicationLocales().toLanguageTags() != savedLang) {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(savedLang))
            }
        } else {
            val currentLang = @Suppress("DEPRECATION") resources.configuration.locale.language
            if (currentLang != savedLang) {
                val locale = Locale(savedLang)
                Locale.setDefault(locale)
                val res = resources
                val conf = res.configuration
                conf.setLocale(locale)
                @Suppress("DEPRECATION")
                res.updateConfiguration(conf, res.displayMetrics)
            }
        }
    }

    fun getCurrentLanguage(): String {
        val prefs = getSharedPreferences("CSM_PREFS", MODE_PRIVATE)
        val savedLang = prefs.getString("APP_LANG", null)
        if (!savedLang.isNullOrEmpty()) return savedLang

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            resources.configuration.locales[0].language
        } else {
            @Suppress("DEPRECATION")
            resources.configuration.locale.language
        }
    }

    private fun setupLanguageToggleView(view: View) {
        val btnCs = view.findViewById<TextView>(R.id.btn_lang_cs)
        val btnEn = view.findViewById<TextView>(R.id.btn_lang_en)

        val currentLang = getCurrentLanguage()
        updateToggleState(currentLang, btnCs, btnEn)

        btnCs?.setOnClickListener { setLanguage("cs") }
        btnEn?.setOnClickListener { setLanguage("en") }
    }

    private fun updateToggleState(currentLang: String, btnCs: TextView?, btnEn: TextView?) {
        if ("cs" == currentLang) {
            btnCs?.setBackgroundResource(R.drawable.bg_lang_btn_active)
            btnCs?.setTextColor(android.graphics.Color.parseColor("#A77622"))
            btnEn?.setBackgroundResource(R.drawable.bg_lang_btn_inactive)
            btnEn?.setTextColor(android.graphics.Color.WHITE)
        } else {
            btnCs?.setBackgroundResource(R.drawable.bg_lang_btn_inactive)
            btnCs?.setTextColor(android.graphics.Color.WHITE)
            btnEn?.setBackgroundResource(R.drawable.bg_lang_btn_active)
            btnEn?.setTextColor(android.graphics.Color.parseColor("#A77622"))
        }
    }

    private fun initializeDrawerLangButtons(container: NavigationView) {
        val headerView = container.getHeaderView(0)
        val czFlag = headerView.findViewById<ImageView>(R.id.czech_flag_image_view)
        val enFlag = headerView.findViewById<ImageView>(R.id.eng_flag_image_view)

        val currentLang = getCurrentLanguage()
        if ("cs" == currentLang) {
            czFlag?.setBackgroundResource(R.drawable.bg_lang_btn_active)
            enFlag?.setBackgroundResource(R.drawable.bg_lang_btn_inactive)
        } else {
            czFlag?.setBackgroundResource(R.drawable.bg_lang_btn_inactive)
            enFlag?.setBackgroundResource(R.drawable.bg_lang_btn_active)
        }

        czFlag?.setOnClickListener { setLanguage("cs") }
        enFlag?.setOnClickListener { setLanguage("en") }
    }

    fun setLanguage(lang: String) {
        val currentLang = getCurrentLanguage()
        if (currentLang == lang) return

        getSharedPreferences("CSM_PREFS", MODE_PRIVATE).edit().putString("APP_LANG", lang).apply()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(lang))
        } else {
            val locale = Locale(lang)
            Locale.setDefault(locale)
            val res = resources
            val conf = res.configuration
            conf.setLocale(locale)
            @Suppress("DEPRECATION")
            res.updateConfiguration(conf, res.displayMetrics)

            val refresh = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(refresh)
            finish()
        }
    }
}

@androidx.compose.runtime.Composable
private fun OfflineStatusBanner(networkObserver: NetworkObserver) {
    CSMTheme {
        val status by networkObserver.networkStatus.collectAsState(initial = NetworkStatus.Available)
        OfflineStatusBar(isOffline = status == NetworkStatus.Unavailable)
    }
}
