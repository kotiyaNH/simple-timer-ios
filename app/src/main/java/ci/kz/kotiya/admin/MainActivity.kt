package ci.kz.kotiya.admin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import ci.kz.kotiya.admin.ui.components.liquidGlass
import ci.kz.kotiya.admin.ui.screens.AnnouncementScreen
import ci.kz.kotiya.admin.ui.screens.LoginScreen
import ci.kz.kotiya.admin.ui.screens.MessagesScreen
import ci.kz.kotiya.admin.ui.screens.SettingsScreen
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        runCatching { enableEdgeToEdge() }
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
            primary = Color(0xFF56B0FF),
            background = Color(0xFF0B1220),
            surface = Color(0xFF131D2E),
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF1769C6),
            background = Color(0xFFEAF2F7),
            surface = Color(0xFFF6FAFF),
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

    LaunchedEffect(token) {
        if (token != null) {
            loadMessages()
            loadAnnouncement()
        }
    }

    MaterialTheme(colorScheme = colorScheme) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
            val baseBg = MaterialTheme.colorScheme.background
            // ambientBackdrop records ONLY the background Canvas so foreground cards can safely refract it.
            val ambientBackdrop = rememberLayerBackdrop {
                drawRect(baseBg)
                drawContent()
            }
            // navBackdrop records background + foreground content so the sibling floating nav bar can safely refract both.
            val navBackdrop = rememberLayerBackdrop {
                drawRect(baseBg)
                drawContent()
            }
            val wideScreen = LocalConfiguration.current.screenWidthDp >= 840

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
                            .padding(end = if (wideScreen && token != null) 104.dp else 0.dp),
                    ) {
                        Text(
                            text = "kotiya 管理",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 20.dp, top = 16.dp),
                        )
                        Text(
                            text = "kotiya.kz.ci · 液态玻璃版 v${BuildConfig.VERSION_NAME}",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 20.dp, bottom = 14.dp),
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
                                    loading = loadingMessages,
                                    backdrop = ambientBackdrop,
                                    darkTheme = darkTheme,
                                    onRefresh = { loadMessages() },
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
                                )

                                activeTab == AdminTab.ANNOUNCEMENT -> AnnouncementScreen(
                                    currentAnnouncement = announcement,
                                    busy = busyAuthOrAnnouncement,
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
                                    backdrop = ambientBackdrop,
                                    darkTheme = darkTheme,
                                    onSelectTheme = { mode ->
                                        themeMode = mode
                                        prefs.themeMode = mode
                                    },
                                    onJumpTab = { target -> activeTab = target },
                                    onRefreshAll = {
                                        loadMessages()
                                        loadAnnouncement()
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
                    val navItems = listOf(
                        Triple(AdminTab.MESSAGES, "留言", Icons.Filled.ChatBubble),
                        Triple(AdminTab.ANNOUNCEMENT, "公告", Icons.Filled.Campaign),
                        Triple(AdminTab.SETTINGS, "设置", Icons.Filled.Settings),
                    )
                    if (wideScreen) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(16.dp)
                                .width(76.dp)
                                .liquidGlass(navBackdrop, darkTheme, shape = RoundedCornerShape(28.dp), blurRadius = 10.dp, lensDepth = 24.dp)
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            navItems.forEach { (tab, label, icon) ->
                                GlassNavItem(label, icon, activeTab == tab) { activeTab = tab }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(horizontal = 24.dp, vertical = 14.dp)
                                .fillMaxWidth()
                                .height(64.dp)
                                .liquidGlass(navBackdrop, darkTheme, shape = CircleShape, blurRadius = 10.dp, lensDepth = 24.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            navItems.forEach { (tab, label, icon) ->
                                GlassNavItem(label, icon, activeTab == tab) { activeTab = tab }
                            }
                        }
                    }
                }

                snackbarMessage?.let { text ->
                    Snackbar(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 92.dp, start = 20.dp, end = 20.dp),
                        action = {
                            TextButton(onClick = { snackbarMessage = null }) { Text("知道了") }
                        },
                    ) { Text(text) }
                }
            }
        }
    }
}

@Composable
private fun GlassNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tint)
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = tint,
        )
    }
}
