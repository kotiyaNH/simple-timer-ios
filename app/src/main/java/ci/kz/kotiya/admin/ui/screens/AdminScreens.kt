package ci.kz.kotiya.admin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ci.kz.kotiya.admin.BuildConfig
import ci.kz.kotiya.admin.data.AdminDataParser
import ci.kz.kotiya.admin.data.AdminTab
import ci.kz.kotiya.admin.data.GuestMessage
import ci.kz.kotiya.admin.data.ThemeMode
import ci.kz.kotiya.admin.ui.components.FannedGlassCardDeck
import ci.kz.kotiya.admin.ui.components.FannedGlassCardItem
import ci.kz.kotiya.admin.ui.components.LiquidGlassButton
import ci.kz.kotiya.admin.ui.components.liquidGlass
import com.kyant.backdrop.Backdrop
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class WindowTier { COMPACT, MEDIUM, EXPANDED }

@Composable
private fun glassFieldColors() = TextFieldDefaults.colors(
    focusedContainerColor = Color.Transparent,
    unfocusedContainerColor = Color.Transparent,
    disabledContainerColor = Color.Transparent,
    focusedIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent,
    disabledIndicatorColor = Color.Transparent,
)

@Composable
private fun InnerTonalPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    busy: Boolean = false,
    containerColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.26f),
    contentColor: Color = MaterialTheme.colorScheme.primary,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
    Row(
        modifier = modifier
            .height(46.dp)
            .clip(CircleShape)
            .background(if (enabled) containerColor else containerColor.copy(alpha = 0.12f))
            .clickable(enabled = enabled && !busy, onClick = onClick)
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (busy) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = contentColor)
        } else {
            if (leadingIcon != null) {
                Icon(leadingIcon, contentDescription = null, tint = contentColor, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(text = text, color = contentColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun LoginScreen(
    initialEmail: String,
    busy: Boolean,
    backdrop: Backdrop,
    darkTheme: Boolean,
    onLogin: (String, String) -> Unit,
) {
    var email by remember(initialEmail) { mutableStateOf(initialEmail) }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .liquidGlass(backdrop, darkTheme, shape = RoundedCornerShape(30.dp), blurRadius = 14.dp, lensDepth = 22.dp)
                .padding(28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("管理员登录", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(
                "使用 Supabase 管理员账号登录，以管理 kotiya.kz.ci 留言与公告。",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            val fieldBg = if (darkTheme) Color.White.copy(alpha = 0.08f) else Color(0xFF0E1726).copy(alpha = 0.06f)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(fieldBg),
            ) {
                TextField(
                    value = email,
                    onValueChange = { email = it },
                    placeholder = { Text("管理员邮箱") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = glassFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(fieldBg),
            ) {
                TextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = { Text("密码") },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (showPassword) "隐藏密码" else "显示密码",
                            )
                        }
                    },
                    colors = glassFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(Modifier.height(4.dp))

            InnerTonalPillButton(
                text = "登录管理台",
                enabled = email.isNotBlank() && password.isNotEmpty(),
                busy = busy,
                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = if (darkTheme) 0.34f else 0.22f),
                contentColor = if (darkTheme) Color.White else MaterialTheme.colorScheme.primary,
                onClick = { onLogin(email.trim(), password) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun MessagesScreen(
    messages: List<GuestMessage>,
    announcement: String,
    loading: Boolean,
    tier: WindowTier,
    backdrop: Backdrop,
    darkTheme: Boolean,
    onDelete: (GuestMessage) -> Unit,
    onSnack: (String) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<GuestMessage?>(null) }
    val filtered = remember(messages, query) { AdminDataParser.filterMessages(messages, query) }
    var selectedId by remember { mutableStateOf<Int?>(null) }
    val todayPrefix = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val todayCount = remember(messages, todayPrefix) { AdminDataParser.countTodayMessages(messages, todayPrefix) }

    LaunchedEffect(filtered) {
        if (tier == WindowTier.EXPANDED && filtered.isNotEmpty()) {
            if (selectedId == null || filtered.none { it.id == selectedId }) {
                selectedId = filtered.first().id
            }
        }
    }

    val selectedMessage = remember(filtered, selectedId) {
        filtered.firstOrNull { it.id == selectedId } ?: filtered.firstOrNull()
    }

    if (tier == WindowTier.EXPANDED) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Left Master Pane: Search + Message list
            Column(
                modifier = Modifier
                    .weight(0.45f)
                    .fillMaxHeight(),
            ) {
                MessageSearchPill(
                    query = query,
                    onQueryChange = { query = it },
                    backdrop = backdrop,
                    darkTheme = darkTheme,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (query.isBlank()) "共 ${messages.size} 条留言" else "匹配 ${filtered.size} / ${messages.size} 条留言",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 6.dp, bottom = 10.dp),
                )
                if (filtered.isEmpty() && !loading) {
                    EmptyGlassBox(
                        text = if (query.isBlank()) "目前还没有留言" else "没有找到包含「$query」的留言",
                        backdrop = backdrop,
                        darkTheme = darkTheme,
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 28.dp),
                    ) {
                        items(filtered, key = { it.id }) { msg ->
                            MessageGlassCard(
                                message = msg,
                                selected = selectedMessage?.id == msg.id,
                                compactPreview = true,
                                backdrop = backdrop,
                                darkTheme = darkTheme,
                                onClick = { selectedId = msg.id },
                                onDeleteClick = { pendingDelete = msg },
                            )
                        }
                    }
                }
            }

            // Right Detail & Site Overview Pane
            Column(
                modifier = Modifier
                    .weight(0.55f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                MessageDetailGlassPanel(
                    message = selectedMessage,
                    backdrop = backdrop,
                    darkTheme = darkTheme,
                    onCopy = { text ->
                        onSnack("已复制留言内容")
                    },
                    onDeleteClick = { msg -> pendingDelete = msg },
                )

                SiteOverviewGlassCard(
                    totalMessages = messages.size,
                    todayMessages = todayCount,
                    announcement = announcement,
                    backdrop = backdrop,
                    darkTheme = darkTheme,
                )
            }
        }
    } else {
        // Phone & Portrait Tablet single-pane (centered on Medium)
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = if (tier == WindowTier.MEDIUM) 680.dp else 1000.dp)
                    .padding(horizontal = 20.dp),
            ) {
                MessageSearchPill(
                    query = query,
                    onQueryChange = { query = it },
                    backdrop = backdrop,
                    darkTheme = darkTheme,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (query.isBlank()) "共 ${messages.size} 条留言 · 今日 +$todayCount" else "匹配 ${filtered.size} / ${messages.size} 条留言",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 6.dp, bottom = 10.dp),
                )
                if (filtered.isEmpty() && !loading) {
                    EmptyGlassBox(
                        text = if (query.isBlank()) "目前还没有留言" else "没有找到包含「$query」的留言",
                        backdrop = backdrop,
                        darkTheme = darkTheme,
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 112.dp),
                    ) {
                        items(filtered, key = { it.id }) { msg ->
                            MessageGlassCard(
                                message = msg,
                                selected = false,
                                compactPreview = false,
                                backdrop = backdrop,
                                darkTheme = darkTheme,
                                onClick = null,
                                onDeleteClick = { pendingDelete = msg },
                            )
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { msg ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("删掉这条留言？") },
            text = { Text("${msg.displayName}：${msg.text}\n\n删除后网站上所有人都会同步消失。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDelete = null
                        onDelete(msg)
                    },
                ) { Text("删除", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("取消") }
            },
        )
    }
}

@Composable
private fun MessageSearchPill(
    query: String,
    onQueryChange: (String) -> Unit,
    backdrop: Backdrop,
    darkTheme: Boolean,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(backdrop, darkTheme, shape = CircleShape, blurRadius = 10.dp, lensDepth = 16.dp),
    ) {
        TextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("搜索留言或昵称...", fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Filled.Close, contentDescription = "清空搜索")
                    }
                }
            },
            singleLine = true,
            colors = glassFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun EmptyGlassBox(text: String, backdrop: Backdrop, darkTheme: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp)
            .liquidGlass(backdrop, darkTheme, shape = RoundedCornerShape(24.dp))
            .padding(28.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MessageGlassCard(
    message: GuestMessage,
    selected: Boolean,
    compactPreview: Boolean,
    backdrop: Backdrop,
    darkTheme: Boolean,
    onClick: (() -> Unit)?,
    onDeleteClick: () -> Unit,
) {
    val cardShape = RoundedCornerShape(22.dp)
    val selectedTint = if (selected) MaterialTheme.colorScheme.primary else null
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(
                backdrop = backdrop,
                darkTheme = darkTheme,
                shape = cardShape,
                blurRadius = 12.dp,
                lensDepth = 18.dp,
                surfaceAlpha = if (selected) 0.28f else if (darkTheme) 0.16f else 0.24f,
                tintColor = selectedTint,
            )
            .clip(cardShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top,
    ) {
        val initial = message.displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = initial,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = message.displayName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = message.formattedTime,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = message.text,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                maxLines = if (compactPreview) 2 else Int.MAX_VALUE,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (!compactPreview) {
            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "删除留言",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.88f),
                )
            }
        }
    }
}

@Composable
private fun MessageDetailGlassPanel(
    message: GuestMessage?,
    backdrop: Backdrop,
    darkTheme: Boolean,
    onCopy: (String) -> Unit,
    onDeleteClick: (GuestMessage) -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(backdrop, darkTheme, shape = RoundedCornerShape(28.dp), blurRadius = 14.dp, lensDepth = 22.dp)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        if (message == null) {
            Text("选择左侧留言查看完整内容", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 15.sp)
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val initial = message.displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.26f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(initial, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(message.displayName, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text("ID #${message.id} · ${message.formattedTime}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Text(
                text = message.text,
                fontSize = 18.sp,
                lineHeight = 28.sp,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                InnerTonalPillButton(
                    text = "删除留言",
                    leadingIcon = Icons.Filled.DeleteOutline,
                    containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.24f),
                    contentColor = MaterialTheme.colorScheme.error,
                    onClick = { onDeleteClick(message) },
                )
                InnerTonalPillButton(
                    text = "复制正文",
                    leadingIcon = Icons.Filled.ContentCopy,
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.20f),
                    contentColor = MaterialTheme.colorScheme.primary,
                    onClick = {
                        clipboard.setText(AnnotatedString(message.text))
                        onCopy(message.text)
                    },
                )
            }
        }
    }
}

@Composable
private fun SiteOverviewGlassCard(
    totalMessages: Int,
    todayMessages: Int,
    announcement: String,
    backdrop: Backdrop,
    darkTheme: Boolean,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(backdrop, darkTheme, shape = RoundedCornerShape(26.dp), blurRadius = 14.dp, lensDepth = 20.dp)
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            OverviewStatColumn("总留言数", "$totalMessages", Modifier.weight(1f))
            OverviewStatColumn("今日新增", "+$todayMessages", Modifier.weight(1f))
            OverviewStatColumn("公告状态", if (announcement.isNotBlank()) "展示中" else "已撤下", Modifier.weight(1f))
        }
        Text(
            text = if (announcement.isNotBlank()) "当前公告：$announcement" else "当前首页未展示公告横幅",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun OverviewStatColumn(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun AnnouncementScreen(
    currentAnnouncement: String,
    busy: Boolean,
    tier: WindowTier,
    backdrop: Backdrop,
    darkTheme: Boolean,
    onRefresh: () -> Unit,
    onPublish: (String) -> Unit,
) {
    var draft by remember(currentAnnouncement) { mutableStateOf(currentAnnouncement) }
    val remaining = AdminDataParser.MAX_ANNOUNCEMENT_LENGTH - draft.length

    val editorSection: @Composable (Modifier) -> Unit = { mod ->
        Column(modifier = mod, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("首页公告横幅", fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                TextButton(onClick = onRefresh, enabled = !busy) { Text("同步线上内容") }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(backdrop, darkTheme, shape = RoundedCornerShape(24.dp))
                    .padding(14.dp),
            ) {
                TextField(
                    value = draft,
                    onValueChange = { if (it.length <= AdminDataParser.MAX_ANNOUNCEMENT_LENGTH) draft = it },
                    placeholder = { Text("输入公告内容（留空发布或点「撤下」即可隐藏）") },
                    minLines = 5,
                    maxLines = 8,
                    colors = glassFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = "${draft.length} / ${AdminDataParser.MAX_ANNOUNCEMENT_LENGTH}（剩余 $remaining 字）",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(end = 8.dp, bottom = 4.dp),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LiquidGlassButton(
                    onClick = { onPublish(draft) },
                    enabled = !busy,
                    backdrop = backdrop,
                    darkTheme = darkTheme,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                ) {
                    if (busy) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.primary)
                    } else {
                        Text("发布公告", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    }
                }

                LiquidGlassButton(
                    onClick = {
                        draft = ""
                        onPublish("")
                    },
                    enabled = !busy,
                    backdrop = backdrop,
                    darkTheme = darkTheme,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.height(48.dp),
                ) {
                    Text("撤下", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    val previewSection: @Composable (Modifier) -> Unit = { mod ->
        Column(modifier = mod, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("首页横幅实时预览", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            BannerPreviewCard(
                title = "深色主题效果",
                content = draft,
                previewDark = true,
                backdrop = backdrop,
                darkTheme = darkTheme,
            )
            BannerPreviewCard(
                title = "浅色主题效果",
                content = draft,
                previewDark = false,
                backdrop = backdrop,
                darkTheme = darkTheme,
            )
        }
    }

    if (tier == WindowTier.EXPANDED) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            editorSection(
                Modifier
                    .weight(0.52f)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 28.dp),
            )
            previewSection(
                Modifier
                    .weight(0.48f)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 28.dp),
            )
        }
    } else {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = if (tier == WindowTier.MEDIUM) 680.dp else 1000.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                BannerPreviewCard(
                    title = "当前线上预览",
                    content = draft,
                    previewDark = darkTheme,
                    backdrop = backdrop,
                    darkTheme = darkTheme,
                )
                editorSection(Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun BannerPreviewCard(
    title: String,
    content: String,
    previewDark: Boolean,
    backdrop: Backdrop,
    darkTheme: Boolean,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(backdrop, darkTheme, shape = RoundedCornerShape(22.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(title, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(if (previewDark) Color(0xFF0E1728) else Color(0xFFEAF2F8))
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Text(
                text = content.trim().ifEmpty { "（公告已撤下，首页不显示横幅）" },
                fontSize = 14.sp,
                color = if (content.isBlank()) {
                    if (previewDark) Color(0xFF8A99B0) else Color(0xFF6B7C93)
                } else {
                    if (previewDark) Color.White else Color(0xFF0F172A)
                },
            )
        }
    }
}

@Composable
fun SettingsScreen(
    email: String,
    messageCount: Int,
    hasAnnouncement: Boolean,
    themeMode: ThemeMode,
    tier: WindowTier,
    backdrop: Backdrop,
    darkTheme: Boolean,
    onSelectTheme: (ThemeMode) -> Unit,
    onJumpTab: (AdminTab) -> Unit,
    onRefreshAll: () -> Unit,
    onLogout: () -> Unit,
) {
    val deckAndTheme: @Composable (Modifier) -> Unit = { mod ->
        Column(modifier = mod, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            FannedGlassCardDeck(
                items = listOf(
                    FannedGlassCardItem(
                        label = "留言板",
                        badge = "$messageCount 条",
                        icon = Icons.Filled.ChatBubble,
                        restingAngle = -15f,
                        onClick = { onJumpTab(AdminTab.MESSAGES) },
                    ),
                    FannedGlassCardItem(
                        label = "公告栏",
                        badge = if (hasAnnouncement) "展示中" else "已撤下",
                        icon = Icons.Filled.Campaign,
                        restingAngle = 5f,
                        onClick = { onJumpTab(AdminTab.ANNOUNCEMENT) },
                    ),
                    FannedGlassCardItem(
                        label = "同步数据",
                        badge = "kotiya",
                        icon = Icons.Filled.Public,
                        restingAngle = 25f,
                        onClick = onRefreshAll,
                    ),
                ),
                backdrop = backdrop,
                darkTheme = darkTheme,
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(backdrop, darkTheme, shape = RoundedCornerShape(24.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("外观主题", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ThemeMode.entries.forEach { mode ->
                        val selected = themeMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
                                    else Color.Transparent,
                                )
                                .clickable { onSelectTheme(mode) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = mode.label,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }

    val infoAndLogout: @Composable (Modifier) -> Unit = { mod ->
        Column(modifier = mod, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(backdrop, darkTheme, shape = RoundedCornerShape(24.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("站点与版本", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Text("站点：kotiya.kz.ci", fontSize = 14.sp)
                Text("当前账号：${email.ifBlank { "未知" }}", fontSize = 14.sp)
                Text(
                    "版本：v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) · 平板自适应 + 液态玻璃",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    "开源致谢：GPL-2.0 · Kyant0 Backdrop · Uiverse.io codebykay101 (MIT)",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            LiquidGlassButton(
                onClick = onLogout,
                backdrop = backdrop,
                darkTheme = darkTheme,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Text("退出登录", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (tier == WindowTier.EXPANDED) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            deckAndTheme(
                Modifier
                    .weight(0.50f)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 28.dp),
            )
            infoAndLogout(
                Modifier
                    .weight(0.50f)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 28.dp),
            )
        }
    } else {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = if (tier == WindowTier.MEDIUM) 680.dp else 1000.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                deckAndTheme(Modifier.fillMaxWidth())
                infoAndLogout(Modifier.fillMaxWidth())
            }
        }
    }
}
