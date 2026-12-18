package ci.kz.kotiya.admin.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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
 * Ambient luminous orbs behind the liquid-glass layer so refraction and highlights stay visible
 * without washing out the glass surfaces.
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
        animationSpec = infiniteRepeatable(tween(durationMillis = 26_000, easing = LinearEasing)),
        label = "koi_rot",
    )
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .blur(64.dp)
            .layerBackdrop(backdrop),
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.maxDimension * 0.28f
        val colors = listOf(
            Color(0xFF409CFF),
            Color(0xFFFFAA28),
            Color(0xFF7850FF),
        )
        val orbAlpha = if (darkTheme) 0.34f else 0.26f
        colors.forEachIndexed { index, color ->
            val angle = Math.toRadians((rot + index * 120f).toDouble())
            val ox = cx + (radius * 0.56f * cos(angle)).toFloat()
            val oy = cy + (radius * 0.56f * sin(angle)).toFloat()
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
 * translucent, refractive, soft inner specular highlight, no white borders or opaque milky wash.
 */
fun Modifier.liquidGlass(
    backdrop: Backdrop,
    darkTheme: Boolean,
    shape: Shape = RoundedCornerShape(22.dp),
    blurRadius: Dp = 10.dp,
    lensDepth: Dp = 20.dp,
    surfaceAlpha: Float = if (darkTheme) 0.24f else 0.32f,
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
        val tint = if (darkTheme) Color(0xFF101826) else Color(0xFFF6FAFF)
        drawRect(tint.copy(alpha = surfaceAlpha))
    },
)
