package ci.kz.kotiya.admin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ci.kz.kotiya.admin.data.AdminPrefs
import ci.kz.kotiya.admin.data.AdminTab
import ci.kz.kotiya.admin.data.ApiResult
import ci.kz.kotiya.admin.data.GuestMessage
import ci.kz.kotiya.admin.data.SupabaseClient
import ci.kz.kotiya.admin.data.ThemeMode
import ci.kz.kotiya.admin.ui.components.KoiAmbientBackdrop
import ci.kz.kotiya.admin.ui.components.LiquidBottomNavDock
import ci.kz.kotiya.admin.ui.components.LiquidTabletRightDock
import ci.kz.kotiya.admin.ui.screens.AnnouncementScreen
import ci.kz.kotiya.admin.ui.screens.LoginScreen
import ci.kz.kotiya.admin.ui.screens.MessagesScreen
import ci.kz.kotiya.admin.ui.screens.SettingsScreen
import ci.kz.kotiya.admin.ui.screens.WindowTier
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            enableEdgeToEdge()
        } catch (_: Throwable) {
            // Ignore on OEM ROMs where edge-to-edge throws
        }
        setContent { KotiyaAdminApp() }
    }
}

@Composable
fun KotiyaAdminApp() {
    val context = LocalContext.current
    val prefs = remember { AdminPrefs(context) }
    val client = remember { SupabaseClient(prefs) }
    val scope = rememberCoroutineScope()

    var token by remember { mutableStateOf(prefs.token) }
    var email by remember { mutableStateOf(prefs.email) }
    var themeMode by remember { mutableStateOf(prefs.themeMode) }
    var activeTab by remember { mutableStateOf(AdminTab.MESSAGES) }

    var messages by remember { mutableStateOf<List<GuestMessage>>(emptyList()) }
    var announcement by remember { mutableStateOf("") }
    var loadingMessages by remember { mutableStateOf(false) }
    var busyAuthOrAnnouncement by remember { mutableStateOf(false) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = Color(0xFF60A5FA),
            background = Color(0xFF0F1218),
            surface = Color(0xFF171B24),
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF2563EB),
            background = Color(0xFFEEF2F7),
            surface = Color(0xFFFFFFFF),
        )
    }

    fun handleUnauthorized() {
        prefs.clearSession()
        token = null
        snackbarMessage = "登录已过期，请重新登录"
    }

    fun loadMessages() {
        scope.launch {
            loadingMessages = true
            when (val res = client.fetchMessages()) {
                is ApiResult.Success -> messages = res.data
                ApiResult.Unauthorized -> handleUnauthorized()
                is ApiResult.Error -> snackbarMessage = res.message
            }
            loadingMessages = false
        }
    }

    fun loadAnnouncement() {
        scope.launch {
            busyAuthOrAnnouncement = true
            when (val res = client.fetchAnnouncement()) {
                is ApiResult.Success -> announcement = res.data
                ApiResult.Unauthorized -> handleUnauthorized()
                is ApiResult.Error -> snackbarMessage = res.message
            }
            busyAuthOrAnnouncement = false
        }
    }

    fun refreshAll() {
        loadMessages()
        loadAnnouncement()
    }

    LaunchedEffect(token) {
        if (token != null) {
            refreshAll()
        }
    }

    MaterialTheme(colorScheme = colorScheme) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
            val baseBg = MaterialTheme.colorScheme.background
            // ambientBackdrop records ONLY the background Canvas so foreground cards safely refract it.
            val ambientBackdrop = rememberLayerBackdrop {
                drawRect(baseBg)
                drawContent()
            }
            // navBackdrop records background + foreground content so the sibling floating dock/rail safely refracts both.
            val navBackdrop = rememberLayerBackdrop {
                drawRect(baseBg)
                drawContent()
            }

            val widthDp = LocalConfiguration.current.screenWidthDp
            val tier = when {
                widthDp >= 840 -> WindowTier.EXPANDED
                widthDp >= 600 -> WindowTier.MEDIUM
                else -> WindowTier.COMPACT
            }
            val showRail = tier == WindowTier.EXPANDED && token != null

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(baseBg),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .layerBackdrop(navBackdrop),
                ) {
                    KoiAmbientBackdrop(backdrop = ambientBackdrop, darkTheme = darkTheme)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .padding(end = if (showRail) 96.dp else 0.dp),
                    ) {
                        Text(
                            text = "kotiya 管理",
                            fontSize = if (tier == WindowTier.EXPANDED) 30.sp else 26.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(
                                start = if (tier == WindowTier.EXPANDED) 24.dp else 20.dp,
                                top = 16.dp,
                            ),
                        )
                        Text(
                            text = "kotiya.kz.ci · 极简液态玻璃 v${BuildConfig.VERSION_NAME}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(
                                start = if (tier == WindowTier.EXPANDED) 24.dp else 20.dp,
                                bottom = 14.dp,
                            ),
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                        ) {
                            when {
                                token == null -> LoginScreen(
                                    initialEmail = email,
                                    busy = busyAuthOrAnnouncement,
                                    backdrop = ambientBackdrop,
                                    darkTheme = darkTheme,
                                    onLogin = { inputEmail, inputPassword ->
                                        scope.launch {
                                            busyAuthOrAnnouncement = true
                                            when (val res = client.login(inputEmail, inputPassword)) {
                                                is ApiResult.Success -> {
                                                    email = inputEmail
                                                    token = res.data
                                                    snackbarMessage = "登录成功"
                                                }
                                                ApiResult.Unauthorized -> handleUnauthorized()
                                                is ApiResult.Error -> snackbarMessage = res.message
                                            }
                                            busyAuthOrAnnouncement = false
                                        }
                                    },
                                )

                                activeTab == AdminTab.MESSAGES -> MessagesScreen(
                                    messages = messages,
                                    announcement = announcement,
                                    loading = loadingMessages,
                                    tier = tier,
                                    backdrop = ambientBackdrop,
                                    darkTheme = darkTheme,
                                    onDelete = { msg ->
                                        scope.launch {
                                            when (val res = client.deleteMessage(msg.id)) {
                                                is ApiResult.Success -> {
                                                    messages = messages.filterNot { it.id == msg.id }
                                                    snackbarMessage = "留言已删除"
                                                }
                                                ApiResult.Unauthorized -> handleUnauthorized()
                                                is ApiResult.Error -> snackbarMessage = res.message
                                            }
                                        }
                                    },
                                    onSnack = { snackbarMessage = it },
                                )

                                activeTab == AdminTab.ANNOUNCEMENT -> AnnouncementScreen(
                                    currentAnnouncement = announcement,
                                    busy = busyAuthOrAnnouncement,
                                    tier = tier,
                                    backdrop = ambientBackdrop,
                                    darkTheme = darkTheme,
                                    onRefresh = { loadAnnouncement() },
                                    onPublish = { draft ->
                                        scope.launch {
                                            busyAuthOrAnnouncement = true
                                            when (val res = client.publishAnnouncement(draft)) {
                                                is ApiResult.Success -> {
                                                    announcement = res.data
                                                    snackbarMessage = if (res.data.isEmpty()) "公告已撤下" else "公告已发布"
                                                }
                                                ApiResult.Unauthorized -> handleUnauthorized()
                                                is ApiResult.Error -> snackbarMessage = res.message
                                            }
                                            busyAuthOrAnnouncement = false
                                        }
                                    },
                                )

                                else -> SettingsScreen(
                                    email = email,
                                    messageCount = messages.size,
                                    hasAnnouncement = announcement.isNotBlank(),
                                    themeMode = themeMode,
                                    tier = tier,
                                    backdrop = ambientBackdrop,
                                    darkTheme = darkTheme,
                                    onSelectTheme = { mode ->
                                        themeMode = mode
                                        prefs.themeMode = mode
                                    },
                                    onJumpTab = { target -> activeTab = target },
                                    onRefreshAll = {
                                        refreshAll()
                                        snackbarMessage = "正在同步站点数据..."
                                    },
                                    onLogout = {
                                        prefs.clearSession()
                                        token = null
                                        messages = emptyList()
                                        announcement = ""
                                    },
                                )
                            }
                        }
                    }
                }

                if (token != null) {
                    val isRefreshing = loadingMessages || busyAuthOrAnnouncement
                    if (showRail) {
                        LiquidTabletRightDock(
                            activeTab = activeTab,
                            loading = isRefreshing,
                            backdrop = navBackdrop,
                            darkTheme = darkTheme,
                            onSelectTab = { activeTab = it },
                            onRefresh = {
                                refreshAll()
                                snackbarMessage = "正在刷新站点数据..."
                            },
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 16.dp),
                        )
                    } else {
                        LiquidBottomNavDock(
                            activeTab = activeTab,
                            loading = isRefreshing,
                            backdrop = navBackdrop,
                            darkTheme = darkTheme,
                            onSelectTab = { activeTab = it },
                            onRefresh = {
                                refreshAll()
                                snackbarMessage = "正在刷新站点数据..."
                            },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(horizontal = 20.dp, vertical = 14.dp)
                                .fillMaxWidth()
                                .widthIn(max = 380.dp),
                        )
                    }
                }

                snackbarMessage?.let { text ->
                    Snackbar(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(
                                bottom = if (showRail) 24.dp else 94.dp,
                                start = 20.dp,
                                end = if (showRail) 112.dp else 20.dp,
                            ),
                        action = {
                            TextButton(onClick = { snackbarMessage = null }) { Text("知道了") }
                        },
                    ) { Text(text) }
                }
            }
        }
    }
}
