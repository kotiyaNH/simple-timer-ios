package ci.kz.kotiya.admin.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ci.kz.kotiya.admin.data.AdminTab
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import kotlin.math.cos
import kotlin.math.sin

/**
 * Calm, understated Koi-pond ambient tone behind the liquid-glass layer.
 * Gentle slate-blue and warm amber drift without loud neon glows.
 */
@Composable
fun KoiAmbientBackdrop(
    backdrop: LayerBackdrop,
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
) {
    val rot by rememberInfiniteTransition(label = "koi_ambient").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 36_000, easing = LinearEasing)),
        label = "koi_rot",
    )
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .blur(80.dp)
            .layerBackdrop(backdrop),
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.maxDimension * 0.34f
        val orbs = listOf(
            Color(0xFF4882D2) to 0f,
            Color(0xFFA87D5A) to 180f,
        )
        val orbAlpha = if (darkTheme) 0.16f else 0.14f
        orbs.forEachIndexed { index, (color, phase) ->
            val angle = Math.toRadians((rot + phase).toDouble())
            val ox = cx + (size.width * 0.24f * cos(angle)).toFloat()
            val oy = cy + (size.height * 0.22f * sin(angle)).toFloat()
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(color.copy(alpha = orbAlpha), Color.Transparent),
                    center = Offset(ox, oy),
                    radius = radius,
                ),
                radius = radius,
                center = Offset(ox, oy),
            )
        }
    }
}

/**
 * Borderless, restrained liquid-glass surface using Kyant0 Backdrop:
 * clean translucency, subtle specular lens refraction, no white borders and no flashy glow.
 */
fun Modifier.liquidGlass(
    backdrop: Backdrop,
    darkTheme: Boolean,
    shape: Shape = RoundedCornerShape(22.dp),
    blurRadius: Dp = 14.dp,
    lensDepth: Dp = 16.dp,
    surfaceAlpha: Float = if (darkTheme) 0.22f else 0.56f,
    tintColor: Color? = null,
): Modifier = this.drawBackdrop(
    backdrop = backdrop,
    shape = { shape },
    effects = {
        vibrancy()
        blur(blurRadius.toPx())
        lens(lensDepth.toPx(), lensDepth.toPx())
    },
    highlight = { Highlight.Default },
    shadow = { Shadow.Default },
    innerShadow = { InnerShadow.Default },
    onDrawSurface = {
        val base = tintColor ?: if (darkTheme) Color(0xFF171B24) else Color(0xFFFFFFFF)
        drawRect(base.copy(alpha = surfaceAlpha))
    },
)

/**
 * Restrained Surface / Tinted Liquid Glass Button (borderless pill).
 */
@Composable
fun LiquidGlassButton(
    onClick: () -> Unit,
    backdrop: Backdrop,
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color? = null,
    shape: Shape = CircleShape,
    content: @Composable RowScope.() -> Unit,
) {
    val surfaceAlpha = when {
        tint != null && enabled -> if (darkTheme) 0.30f else 0.22f
        tint != null && !enabled -> 0.12f
        else -> if (darkTheme) 0.22f else 0.52f
    }
    Row(
        modifier = modifier
            .liquidGlass(
                backdrop = backdrop,
                darkTheme = darkTheme,
                shape = shape,
                blurRadius = 12.dp,
                lensDepth = 14.dp,
                surfaceAlpha = surfaceAlpha,
                tintColor = tint,
            )
            .clip(shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

private val navEntries = listOf(
    Triple(AdminTab.MESSAGES, "留言", Icons.Outlined.ChatBubbleOutline),
    Triple(AdminTab.ANNOUNCEMENT, "公告", Icons.Outlined.Campaign),
    Triple(AdminTab.SETTINGS, "设置", Icons.Outlined.Settings),
)

/**
 * Unified minimal iPhone-style horizontal Liquid Glass Dock for Phones & Portrait Tablets.
 * Contains 3 tabs with a smooth sliding glass pill + a subtle divider + integrated refresh icon.
 */
@Composable
fun LiquidBottomNavDock(
    activeTab: AdminTab,
    loading: Boolean,
    backdrop: Backdrop,
    darkTheme: Boolean,
    onSelectTab: (AdminTab) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedIndex = navEntries.indexOfFirst { it.first == activeTab }.coerceAtLeast(0)
    val bubbleTint = if (darkTheme) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.20f)
    } else {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.13f)
    }
    val dividerColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.14f)

    Row(
        modifier = modifier
            .height(62.dp)
            .liquidGlass(
                backdrop = backdrop,
                darkTheme = darkTheme,
                shape = CircleShape,
                blurRadius = 16.dp,
                lensDepth = 20.dp,
                surfaceAlpha = if (darkTheme) 0.42f else 0.68f,
            )
            .padding(horizontal = 6.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        ) {
            val tabWidth = maxWidth / navEntries.size
            val indicatorOffset by animateDpAsState(
                targetValue = tabWidth * selectedIndex,
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                label = "bottom_dock_offset",
            )

            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(tabWidth)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(bubbleTint),
            )

            Row(modifier = Modifier.fillMaxSize()) {
                navEntries.forEach { (tab, label, icon) ->
                    val selected = activeTab == tab
                    val tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .clickable { onSelectTab(tab) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
                        Text(
                            text = label,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = tint,
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .padding(horizontal = 4.dp)
                .width(1.dp)
                .height(24.dp)
                .background(dividerColor),
        )

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(enabled = !loading, onClick = onRefresh),
            contentAlignment = Alignment.Center,
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = "刷新数据",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

/**
 * Unified minimal iPhone-style vertical Liquid Glass Dock placed on the RIGHT edge for Wide Tablets (>= 840dp).
 */
@Composable
fun LiquidTabletRightDock(
    activeTab: AdminTab,
    loading: Boolean,
    backdrop: Backdrop,
    darkTheme: Boolean,
    onSelectTab: (AdminTab) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedIndex = navEntries.indexOfFirst { it.first == activeTab }.coerceAtLeast(0)
    val itemHeight = 56.dp
    val bubbleTint = if (darkTheme) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.20f)
    } else {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.13f)
    }
    val dividerColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.14f)

    Column(
        modifier = modifier
            .width(68.dp)
            .liquidGlass(
                backdrop = backdrop,
                darkTheme = darkTheme,
                shape = RoundedCornerShape(34.dp),
                blurRadius = 16.dp,
                lensDepth = 20.dp,
                surfaceAlpha = if (darkTheme) 0.42f else 0.68f,
            )
            .padding(horizontal = 7.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            val indicatorY by animateDpAsState(
                targetValue = itemHeight * selectedIndex,
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                label = "right_dock_offset",
            )

            Box(
                modifier = Modifier
                    .offset(y = indicatorY)
                    .fillMaxWidth()
                    .height(itemHeight)
                    .clip(RoundedCornerShape(22.dp))
                    .background(bubbleTint),
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                navEntries.forEach { (tab, label, icon) ->
                    val selected = activeTab == tab
                    val tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(itemHeight)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { onSelectTab(tab) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(21.dp))
                        Text(
                            text = label,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = tint,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .padding(vertical = 8.dp)
                .width(28.dp)
                .height(1.dp)
                .background(dividerColor),
        )

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(enabled = !loading, onClick = onRefresh),
            contentAlignment = Alignment.Center,
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = "同步全部数据",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
