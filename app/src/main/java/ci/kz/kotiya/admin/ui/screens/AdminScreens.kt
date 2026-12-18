package ci.kz.kotiya.admin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ci.kz.kotiya.admin.BuildConfig
import ci.kz.kotiya.admin.data.AdminDataParser
import ci.kz.kotiya.admin.data.AdminTab
import ci.kz.kotiya.admin.data.GuestMessage
import ci.kz.kotiya.admin.data.ThemeMode
import ci.kz.kotiya.admin.ui.components.FannedGlassCardDeck
import ci.kz.kotiya.admin.ui.components.FannedGlassCardItem
import ci.kz.kotiya.admin.ui.components.liquidGlass
import com.kyant.backdrop.Backdrop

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
                .liquidGlass(backdrop, darkTheme, shape = RoundedCornerShape(28.dp))
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("管理员登录", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            Text(
                "使用 Supabase 管理员账号登录，以管理 kotiya.kz.ci 留言与公告。",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            val fieldBg = if (darkTheme) Color.White.copy(alpha = 0.08f) else Color(0xFF0E1726).copy(alpha = 0.05f)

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

            Button(
                onClick = { onLogin(email.trim(), password) },
                enabled = !busy && email.isNotBlank() && password.isNotEmpty(),
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                if (busy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    Text("登录", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
fun MessagesScreen(
    messages: List<GuestMessage>,
    loading: Boolean,
    backdrop: Backdrop,
    darkTheme: Boolean,
    onRefresh: () -> Unit,
    onDelete: (GuestMessage) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<GuestMessage?>(null) }
    val filtered = remember(messages, query) { AdminDataParser.filterMessages(messages, query) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .liquidGlass(backdrop, darkTheme, shape = CircleShape, blurRadius = 8.dp, lensDepth = 14.dp),
            ) {
                TextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("搜索留言或昵称...", fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "清空搜索")
                            }
                        }
                    },
                    singleLine = true,
                    colors = glassFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Box(
                modifier = Modifier
                    .size(52.dp)
                    .liquidGlass(backdrop, darkTheme, shape = CircleShape, blurRadius = 8.dp, lensDepth = 14.dp)
                    .clip(CircleShape)
                    .clickable(enabled = !loading, onClick = onRefresh),
                contentAlignment = Alignment.Center,
            ) {
                if (loading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Filled.Refresh, contentDescription = "刷新留言")
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = if (query.isBlank()) "共 ${messages.size} 条留言" else "匹配 ${filtered.size} / ${messages.size} 条留言",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
        )

        if (filtered.isEmpty() && !loading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 32.dp)
                    .liquidGlass(backdrop, darkTheme, shape = RoundedCornerShape(22.dp))
                    .padding(28.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (query.isBlank()) "目前还没有留言" else "没有找到包含「$query」的留言",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 112.dp),
            ) {
                items(filtered, key = { it.id }) { msg ->
                    MessageGlassCard(
                        message = msg,
                        backdrop = backdrop,
                        darkTheme = darkTheme,
                        onDeleteClick = { pendingDelete = msg },
                    )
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
private fun MessageGlassCard(
    message: GuestMessage,
    backdrop: Backdrop,
    darkTheme: Boolean,
    onDeleteClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(backdrop, darkTheme, shape = RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top,
    ) {
        val initial = message.displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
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
                )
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
            )
        }

        IconButton(onClick = onDeleteClick) {
            Icon(
                imageVector = Icons.Filled.DeleteOutline,
                contentDescription = "删除留言",
                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.85f),
            )
        }
    }
}

@Composable
fun AnnouncementScreen(
    currentAnnouncement: String,
    busy: Boolean,
    backdrop: Backdrop,
    darkTheme: Boolean,
    onRefresh: () -> Unit,
    onPublish: (String) -> Unit,
) {
    var draft by remember(currentAnnouncement) { mutableStateOf(currentAnnouncement) }
    val remaining = AdminDataParser.MAX_ANNOUNCEMENT_LENGTH - draft.length

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("首页公告横幅", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            TextButton(onClick = onRefresh, enabled = !busy) { Text("同步线上内容") }
        }

        // Live preview card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(backdrop, darkTheme, shape = RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "当前线上预览",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = draft.trim().ifEmpty { "（公告已撤下，首页不显示横幅）" },
                fontSize = 15.sp,
                color = if (draft.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onBackground,
            )
        }

        // Editor
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(backdrop, darkTheme, shape = RoundedCornerShape(22.dp))
                .padding(12.dp),
        ) {
            TextField(
                value = draft,
                onValueChange = { if (it.length <= AdminDataParser.MAX_ANNOUNCEMENT_LENGTH) draft = it },
                placeholder = { Text("输入公告内容（留空发布或点「撤下公告」即可隐藏）") },
                minLines = 4,
                maxLines = 6,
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
            Button(
                onClick = { onPublish(draft) },
                enabled = !busy,
                shape = CircleShape,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
            ) {
                if (busy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    Text("发布公告")
                }
            }

            Button(
                onClick = {
                    draft = ""
                    onPublish("")
                },
                enabled = !busy,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.22f),
                    contentColor = MaterialTheme.colorScheme.error,
                ),
                modifier = Modifier.height(48.dp),
            ) {
                Text("撤下")
            }
        }
    }
}

@Composable
fun SettingsScreen(
    email: String,
    messageCount: Int,
    hasAnnouncement: Boolean,
    themeMode: ThemeMode,
    backdrop: Backdrop,
    darkTheme: Boolean,
    onSelectTheme: (ThemeMode) -> Unit,
    onJumpTab: (AdminTab) -> Unit,
    onRefreshAll: () -> Unit,
    onLogout: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Uiverse.io fanned glass card deck adapted to quick-access dashboard cards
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

        // Theme selector
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(backdrop, darkTheme, shape = RoundedCornerShape(22.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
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

        // Info & Open-source credits
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(backdrop, darkTheme, shape = RoundedCornerShape(22.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text("站点与版本", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text("站点：kotiya.kz.ci", fontSize = 14.sp)
            Text("当前账号：${email.ifBlank { "未知" }}", fontSize = 14.sp)
            Text("版本：v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) · Compose 液态玻璃", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                "开源致谢：GPL-2.0 · Kyant0 Backdrop · Uiverse.io codebykay101 (MIT)",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        Button(
            onClick = onLogout,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.22f),
                contentColor = MaterialTheme.colorScheme.error,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            Text("退出登录", fontWeight = FontWeight.Medium)
        }
    }
}
