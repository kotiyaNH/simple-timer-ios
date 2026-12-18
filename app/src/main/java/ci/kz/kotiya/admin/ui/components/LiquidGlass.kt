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
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.ui.graphics.vector.ImageVector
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
 * Multi-layered Koi-pond ambient light field behind the liquid-glass layer.
 * Designed so large tablet screens and floating controls visibly refract rich luminous gradients.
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
        animationSpec = infiniteRepeatable(tween(durationMillis = 28_000, easing = LinearEasing)),
        label = "koi_rot",
    )
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .blur(68.dp)
            .layerBackdrop(backdrop),
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.maxDimension * 0.30f
        val orbs = listOf(
            Color(0xFF38A1FF) to 0f,
            Color(0xFFFFA52B) to 90f,
            Color(0xFF28D5C4) to 180f,
            Color(0xFF7B5CFF) to 270f,
        )
        val orbAlpha = if (darkTheme) 0.40f else 0.32f
        orbs.forEachIndexed { index, (color, phase) ->
            val angle = Math.toRadians((rot + phase).toDouble())
            val orbitX = size.width * if (index % 2 == 0) 0.28f else 0.20f
            val orbitY = size.height * if (index % 2 == 0) 0.20f else 0.28f
            val ox = cx + (orbitX * cos(angle)).toFloat()
            val oy = cy + (orbitY * sin(angle)).toFloat()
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
 * Borderless liquid-glass surface using Kyant0 Backdrop:
 * translucent, refractive lens edge, subtle specular highlight, no white borders and no milky wash.
 */
fun Modifier.liquidGlass(
    backdrop: Backdrop,
    darkTheme: Boolean,
    shape: Shape = RoundedCornerShape(24.dp),
    blurRadius: Dp = 12.dp,
    lensDepth: Dp = 20.dp,
    surfaceAlpha: Float = if (darkTheme) 0.16f else 0.24f,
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
        val base = tintColor ?: if (darkTheme) Color(0xFF0E1624) else Color(0xFFF7FAFF)
        drawRect(base.copy(alpha = surfaceAlpha))
    },
)

/**
 * Kyant0-style Surface / Tinted Liquid Glass Button (borderless pill with lens refraction).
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
        tint != null && enabled -> if (darkTheme) 0.42f else 0.56f
        tint != null && !enabled -> 0.18f
        else -> if (darkTheme) 0.18f else 0.28f
    }
    Row(
        modifier = modifier
            .liquidGlass(
                backdrop = backdrop,
                darkTheme = darkTheme,
                shape = shape,
                blurRadius = 10.dp,
                lensDepth = 18.dp,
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

/**
 * Compact circular Liquid Glass Icon Button (inspired by iOS 26 detached glass action buttons).
 */
@Composable
fun LiquidCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    backdrop: Backdrop,
    darkTheme: Boolean,
    loading: Boolean = false,
    tint: Color? = null,
    iconTint: Color = MaterialTheme.colorScheme.onBackground,
    size: Dp = 56.dp,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(size)
            .liquidGlass(
                backdrop = backdrop,
                darkTheme = darkTheme,
                shape = CircleShape,
                blurRadius = 10.dp,
                lensDepth = 22.dp,
                surfaceAlpha = if (tint != null) 0.34f else if (darkTheme) 0.18f else 0.28f,
                tintColor = tint,
            )
            .clip(CircleShape)
            .clickable(enabled = !loading, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (loading) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = iconTint)
        } else {
            Icon(imageVector = icon, contentDescription = contentDescription, tint = iconTint)
        }
    }
}

private val navEntries = listOf(
    Triple(AdminTab.MESSAGES, "留言", Icons.Filled.ChatBubble),
    Triple(AdminTab.ANNOUNCEMENT, "公告", Icons.Filled.Campaign),
    Triple(AdminTab.SETTINGS, "设置", Icons.Filled.Settings),
)

/**
 * Floating horizontal Liquid Glass bottom dock (Phone & Portrait Tablet) with sliding glass bubble
 * indicator + detached circular refresh action button (iOS 26 / Kyant0 style).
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
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .height(62.dp)
                .liquidGlass(
                    backdrop = backdrop,
                    darkTheme = darkTheme,
                    shape = CircleShape,
                    blurRadius = 12.dp,
                    lensDepth = 24.dp,
                    surfaceAlpha = if (darkTheme) 0.20f else 0.30f,
                )
                .padding(5.dp),
        ) {
            val tabWidth = maxWidth / navEntries.size
            val indicatorOffset by animateDpAsState(
                targetValue = tabWidth * selectedIndex,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
                label = "bottom_pill_offset",
            )
            val bubbleTint = if (darkTheme) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
            } else {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
            }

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
                        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(21.dp))
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = tint,
                        )
                    }
                }
            }
        }

        LiquidCircleIconButton(
            icon = Icons.Filled.Refresh,
            contentDescription = "刷新数据",
            backdrop = backdrop,
            darkTheme = darkTheme,
            loading = loading,
            size = 62.dp,
            onClick = onRefresh,
        )
    }
}

/**
 * Floating vertical Liquid Glass navigation rail for Wide Tablets (>= 840dp).
 */
@Composable
fun LiquidTabletNavRail(
    activeTab: AdminTab,
    loading: Boolean,
    backdrop: Backdrop,
    darkTheme: Boolean,
    onSelectTab: (AdminTab) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedIndex = navEntries.indexOfFirst { it.first == activeTab }.coerceAtLeast(0)
    val itemHeight = 68.dp

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .width(78.dp)
                .liquidGlass(
                    backdrop = backdrop,
                    darkTheme = darkTheme,
                    shape = RoundedCornerShape(32.dp),
                    blurRadius = 12.dp,
                    lensDepth = 24.dp,
                    surfaceAlpha = if (darkTheme) 0.20f else 0.30f,
                )
                .padding(6.dp),
        ) {
            val indicatorY by animateDpAsState(
                targetValue = itemHeight * selectedIndex,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
                label = "rail_pill_offset",
            )
            val bubbleTint = if (darkTheme) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
            } else {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
            }

            Box(
                modifier = Modifier
                    .offset(y = indicatorY)
                    .fillMaxWidth()
                    .height(itemHeight)
                    .clip(RoundedCornerShape(24.dp))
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
                            .clip(RoundedCornerShape(24.dp))
                            .clickable { onSelectTab(tab) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(23.dp))
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = tint,
                            modifier = Modifier.padding(top = 3.dp),
                        )
                    }
                }
            }
        }

        LiquidCircleIconButton(
            icon = Icons.Filled.Refresh,
            contentDescription = "同步全部数据",
            backdrop = backdrop,
            darkTheme = darkTheme,
            loading = loading,
            size = 58.dp,
            onClick = onRefresh,
        )
    }
}
