package csm.czechsoilmap

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Divider
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.os.LocaleListCompat
import androidx.fragment.app.FragmentContainerView
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.google.android.material.color.DynamicColors
import csm.czechsoilmap.data.cache.OfflineRegionManager
import csm.czechsoilmap.ui.components.OfflineRegionDialog
import csm.czechsoilmap.ui.components.OfflineStatusBar
import csm.czechsoilmap.ui.theme.CSMTheme
import csm.czechsoilmap.util.NetworkObserver
import csm.czechsoilmap.util.NetworkStatus
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var networkObserver: NetworkObserver

    @Inject
    lateinit var offlineRegionManager: OfflineRegionManager

    var pendingSoilSearch: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        DynamicColors.applyToActivityIfAvailable(this)
        applySavedLanguage()
        super.onCreate(savedInstanceState)

        setContent {
            CSMTheme {
                MainAppScreen(
                    activity = this,
                    networkObserver = networkObserver,
                    offlineRegionManager = offlineRegionManager,
                    onLanguageChange = { setLanguage(it) },
                    getCurrentLang = { getCurrentLanguage() }
                )
            }
        }

        handleSearchIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleSearchIntent(intent)
    }

    fun getNavHostFragment(): NavHostFragment? {
        return supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as? NavHostFragment
    }

    private fun handleSearchIntent(intent: Intent?) {
        val searchSoil = intent?.getStringExtra("SEARCH_SOIL_ON_MAP")
        if (!searchSoil.isNullOrEmpty()) {
            pendingSoilSearch = searchSoil
            try {
                getNavHostFragment()?.navController?.navigate(R.id.nav_map)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            intent.removeExtra("SEARCH_SOIL_ON_MAP")

            val currentFragment = getNavHostFragment()?.childFragmentManager?.fragments?.firstOrNull()
            if (currentFragment is csm.czechsoilmap.ui.home.HomeFragment) {
                currentFragment.triggerPendingSearch()
            }
        }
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

        return resources.configuration.locales[0].language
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

data class NavItemData(
    val id: Int,
    val titleRes: Int,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainAppScreen(
    activity: MainActivity,
    networkObserver: NetworkObserver,
    offlineRegionManager: OfflineRegionManager,
    onLanguageChange: (String) -> Unit,
    getCurrentLang: () -> String
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var currentDestId by remember { mutableIntStateOf(R.id.nav_map) }
    var showOfflineDialog by remember { mutableStateOf(false) }
    val currentLang = getCurrentLang()

    if (showOfflineDialog) {
        OfflineRegionDialog(
            offlineRegionManager = offlineRegionManager,
            onDismissRequest = { showOfflineDialog = false }
        )
    }

    val navItems = listOf(
        NavItemData(id = R.id.nav_map, titleRes = R.string.menu_map, icon = Icons.Default.Home),
        NavItemData(id = R.id.nav_soillist, titleRes = R.string.menu_soillist, icon = Icons.Default.List),
        NavItemData(id = R.id.nav_datasources, titleRes = R.string.menu_datasources, icon = Icons.Default.Info),
        NavItemData(id = R.id.nav_privacy, titleRes = R.string.menu_privacy, icon = Icons.Default.Lock),
        NavItemData(id = R.id.nav_license, titleRes = R.string.menu_license, icon = Icons.Default.Info),
        NavItemData(id = R.id.nav_acknowledgment, titleRes = R.string.menu_acknowledgment, icon = Icons.Default.Star)
    )

    fun getNavController(): NavController? {
        val navHostFragment = activity.supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as? NavHostFragment
        return navHostFragment?.navController
    }

    // Sync current destination state with NavController
    DisposableEffect(Unit) {
        val controller = getNavController()
        val listener = NavController.OnDestinationChangedListener { _, destination, _ ->
            currentDestId = destination.id
        }
        controller?.addOnDestinationChangedListener(listener)
        onDispose {
            controller?.removeOnDestinationChangedListener(listener)
        }
    }

    val currentTitleRes = navItems.find { it.id == currentDestId }?.titleRes ?: R.string.app_name

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = rememberDrawablePainter(drawableId = R.mipmap.ic_launcher_round),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = stringResource(id = R.string.nav_header_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(id = R.string.nav_header_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    LanguageToggleRow(
                        currentLang = currentLang,
                        onLanguageChange = onLanguageChange
                    )
                }

                Divider(modifier = Modifier.padding(horizontal = 16.dp))
                Spacer(modifier = Modifier.height(8.dp))

                val scrollState = rememberScrollState()
                Column(modifier = Modifier.verticalScroll(scrollState)) {
                    navItems.forEach { item ->
                        NavigationDrawerItem(
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(stringResource(id = item.titleRes)) },
                            selected = currentDestId == item.id,
                            onClick = {
                                scope.launch { drawerState.close() }
                                if (currentDestId != item.id) {
                                    getNavController()?.navigate(item.id)
                                }
                            },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(id = currentTitleRes),
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = stringResource(id = R.string.navigation_drawer_open)
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { showOfflineDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Stáhnout offline oblast"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Offline Status Banner
                val networkStatus by networkObserver.networkStatus.collectAsState(initial = NetworkStatus.Available)
                OfflineStatusBar(isOffline = networkStatus == NetworkStatus.Unavailable)

                // Host Fragment for Map WebView and Compose Screens
                AndroidView(
                    factory = { context ->
                        FragmentContainerView(context).apply {
                            id = R.id.nav_host_fragment
                            if (activity.supportFragmentManager.findFragmentById(id) == null) {
                                val host = NavHostFragment.create(R.navigation.mobile_navigation)
                                activity.supportFragmentManager.beginTransaction()
                                    .replace(id, host)
                                    .setPrimaryNavigationFragment(host)
                                    .commit()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun LanguageToggleRow(
    currentLang: String,
    onLanguageChange: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.padding(horizontal = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(2.dp)
        ) {
            LanguageChip(
                label = "CZ",
                isSelected = currentLang == "cs",
                onClick = { onLanguageChange("cs") }
            )
            LanguageChip(
                label = "EN",
                isSelected = currentLang == "en",
                onClick = { onLanguageChange("en") }
            )
        }
    }
}

@Composable
private fun LanguageChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun rememberDrawablePainter(drawableId: Int): Painter {
    val context = LocalContext.current
    val drawable = remember(drawableId, context) {
        ContextCompat.getDrawable(context, drawableId)
    }
    return remember(drawable) {
        object : Painter() {
            override val intrinsicSize: Size
                get() = if (drawable != null && drawable.intrinsicWidth > 0 && drawable.intrinsicHeight > 0) {
                    Size(drawable.intrinsicWidth.toFloat(), drawable.intrinsicHeight.toFloat())
                } else {
                    Size.Unspecified
                }

            override fun DrawScope.onDraw() {
                if (drawable == null) return
                val width = size.width.toInt().coerceAtLeast(1)
                val height = size.height.toInt().coerceAtLeast(1)
                drawable.setBounds(0, 0, width, height)
                drawIntoCanvas { canvas ->
                    drawable.draw(canvas.nativeCanvas)
                }
            }
        }
    }
}
