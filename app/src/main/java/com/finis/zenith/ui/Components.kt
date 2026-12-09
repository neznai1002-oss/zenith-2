package com.finis.zenith.ui

import android.content.Context
import android.content.Intent
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finis.zenith.ui.theme.AccentCyan
import com.finis.zenith.ui.theme.AccentGradient
import com.finis.zenith.ui.theme.AccentIndigo
import com.finis.zenith.ui.theme.BgObsidian
import com.finis.zenith.ui.theme.CardBorder
import com.finis.zenith.ui.theme.CardSurface
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val AMBIENT_AGSL = """
uniform float2 uResolution;
uniform float uTime;

half4 main(float2 fragCoord) {
    float2 uv = fragCoord / max(uResolution, float2(1.0));
    float w1 = sin(uv.x * 3.1 + uTime * 0.6) * cos(uv.y * 2.5 - uTime * 0.45);
    float w2 = cos((uv.x - uv.y) * 3.8 + uTime * 0.5);
    float g1 = smoothstep(-0.35, 1.0, w1) * (1.0 - uv.y * 0.65);
    float g2 = smoothstep(-0.3, 1.0, w2) * (0.35 + uv.y * 0.65);
    half3 base = half3(0.027, 0.035, 0.059);
    half3 indigo = half3(0.18, 0.19, 0.52);
    half3 cyan = half3(0.05, 0.36, 0.46);
    half3 col = base + indigo * half(g1 * 0.55) + cyan * half(g2 * 0.42);
    return half4(col, 1.0);
}
"""

@Composable
fun AnimatedObsidianBackground(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "bg_loop")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bg_phase"
    )

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val shader = remember { RuntimeShader(AMBIENT_AGSL) }
        Canvas(modifier = modifier.fillMaxSize()) {
            shader.setFloatUniform("uResolution", size.width, size.height)
            shader.setFloatUniform("uTime", phase * 2f)
            drawRect(brush = ShaderBrush(shader))
        }
    } else {
        Canvas(modifier = modifier.fillMaxSize()) {
            drawRect(BgObsidian)
            val cx1 = size.width * (0.28f + 0.18f * sin(phase))
            val cy1 = size.height * (0.22f + 0.10f * cos(phase))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(AccentIndigo.copy(alpha = 0.24f), Color.Transparent),
                    center = Offset(cx1, cy1),
                    radius = size.maxDimension * 0.55f
                ),
                center = Offset(cx1, cy1),
                radius = size.maxDimension * 0.55f
            )
            val cx2 = size.width * (0.74f + 0.16f * cos(phase))
            val cy2 = size.height * (0.78f + 0.12f * sin(phase))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(AccentCyan.copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(cx2, cy2),
                    radius = size.maxDimension * 0.52f
                ),
                center = Offset(cx2, cy2),
                radius = size.maxDimension * 0.52f
            )
        }
    }
}

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(shape)
            .border(1.dp, CardBorder, shape)
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        renderEffect = android.graphics.RenderEffect
                            .createBlurEffect(28f, 28f, Shader.TileMode.CLAMP)
                            .asComposeRenderEffect()
                    }
            ) {
                AnimatedObsidianBackground()
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color(0xCC0D121D))
            )
        } else {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xF0131927), Color(0xF50B0F19))
                        )
                    )
            )
        }
        content()
    }
}

fun Modifier.springPress(enabled: Boolean = true, onClick: () -> Unit): Modifier = composed {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "press_scale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interaction,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
}

@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .springPress(enabled = enabled, onClick = onClick)
            .clip(shape)
            .then(
                if (enabled) Modifier.background(AccentGradient)
                else Modifier.background(Color(0xFF1E2536))
            )
            .padding(horizontal = 18.dp, vertical = 13.dp)
    ) {
        Text(
            text = text,
            color = if (enabled) Color.White else Color(0xFF64748B),
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
        )
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    delayMs: Int = 0,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val enter = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        if (delayMs > 0) delay(delayMs.toLong())
        enter.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }
    val shape = RoundedCornerShape(18.dp)
    val baseMod = modifier
        .graphicsLayer {
            val v = enter.value.coerceIn(0f, 1.05f)
            alpha = v.coerceIn(0f, 1f)
            translationY = (1f - v) * 26f
            scaleX = 0.96f + 0.04f * v
            scaleY = 0.96f + 0.04f * v
        }
        .then(if (onClick != null) Modifier.springPress(onClick = onClick) else Modifier)
        .clip(shape)
        .background(CardSurface.copy(alpha = 0.88f))
        .border(1.dp, CardBorder, shape)
        .padding(16.dp)

    Column(modifier = baseMod, content = content)
}

@Composable
fun TypingDots() {
    val transition = rememberInfiniteTransition(label = "dots")
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        repeat(3) { idx ->
            val alpha by transition.animateFloat(
                initialValue = 0.25f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 520, delayMillis = idx * 160),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dot_$idx"
            )
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(AccentCyan.copy(alpha = alpha))
            )
        }
    }
}

fun openExternalUrl(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "Не удалось открыть ссылку", Toast.LENGTH_SHORT).show()
    }
}
