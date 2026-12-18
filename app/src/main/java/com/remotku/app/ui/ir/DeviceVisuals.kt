package com.remotku.app.ui.ir

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.remotku.app.data.ir.ac.AcFan
import com.remotku.app.data.ir.ac.AcMode
import com.remotku.app.data.ir.ac.AcState
import kotlin.math.cos
import kotlin.math.sin

/** Revolutions per second for fan speed 0 (off) … 3. */
private val FAN_RPS = floatArrayOf(0f, 0.9f, 1.7f, 2.6f)

/**
 * Standing fan drawn in white (meant for a coloured hero). Blades spin at a rate eased toward the
 * target speed, so changing speed or switching off spins up / winds down smoothly.
 */
@Composable
fun FanVisual(speed: Int, hubColor: Color, modifier: Modifier = Modifier) {
    val target = FAN_RPS[speed.coerceIn(0, FAN_RPS.lastIndex)]
    val rps = animateFloatAsState(target, tween(if (target == 0f) 1800 else 900, easing = FastOutSlowInEasing), label = "fanRps")
    var angle by remember { mutableFloatStateOf(0f) }
    val spinning by remember { derivedStateOf { rps.value > 0.001f } }
    LaunchedEffect(spinning) {
        if (!spinning) return@LaunchedEffect
        var last = withInfiniteAnimationFrameNanos { it }
        while (true) {
            withInfiniteAnimationFrameNanos { now ->
                angle = (angle + rps.value * 360f * (now - last) / 1_000_000_000f) % 360f
                last = now
            }
        }
    }
    Canvas(modifier.semantics { contentDescription = "Animasi kipas, ${FanVisualState.speedLabel(speed)}" }) {
        val cageR = size.width * 0.47f
        val center = Offset(size.width / 2f, cageR + 2.dp.toPx())
        val hubR = cageR * 0.17f
        val baseH = 12.dp.toPx()
        val motion = (rps.value / FAN_RPS.last()).coerceIn(0f, 1f)

        // Stand and base.
        drawLine(Color.White.copy(alpha = 0.85f), center, Offset(center.x, size.height - baseH / 2), 10.dp.toPx(), StrokeCap.Round)
        drawRoundRect(
            Color.White.copy(alpha = 0.92f),
            topLeft = Offset(size.width * 0.22f, size.height - baseH),
            size = Size(size.width * 0.56f, baseH),
            cornerRadius = CornerRadius(baseH / 2),
        )
        // Cage back.
        drawCircle(Color.White.copy(alpha = 0.10f + 0.10f * motion), cageR, center)

        val bladeR = cageR * 0.88f
        val blade = Path().apply {
            moveTo(0f, -hubR * 0.6f)
            cubicTo(bladeR * 0.55f, -bladeR * 0.25f, bladeR * 0.45f, -bladeR * 0.95f, bladeR * 0.04f, -bladeR)
            cubicTo(-bladeR * 0.20f, -bladeR * 0.92f, -bladeR * 0.26f, -bladeR * 0.45f, 0f, -hubR * 0.6f)
            close()
        }
        val bladeColor = Color.White.copy(alpha = 0.95f - 0.35f * motion)
        translate(center.x, center.y) {
            repeat(3) { i ->
                rotate(angle + i * 120f, pivot = Offset.Zero) { drawPath(blade, bladeColor) }
            }
        }
        // Front grille.
        val spoke = Color.White.copy(alpha = 0.28f)
        repeat(18) { i ->
            val a = Math.toRadians(i * 20.0)
            val from = Offset(center.x + cos(a).toFloat() * hubR * 1.5f, center.y + sin(a).toFloat() * hubR * 1.5f)
            val to = Offset(center.x + cos(a).toFloat() * cageR, center.y + sin(a).toFloat() * cageR)
            drawLine(spoke, from, to, 1.dp.toPx())
        }
        drawCircle(Color.White.copy(alpha = 0.30f), cageR * 0.62f, center, style = Stroke(1.2.dp.toPx()))
        drawCircle(Color.White.copy(alpha = 0.95f), cageR, center, style = Stroke(3.dp.toPx()))
        drawCircle(Color.White, hubR, center)
        drawCircle(hubColor, hubR * 0.45f, center)
    }
}

/** Mode colours: gradient for the hero, accent for the unit's LED and chips, pale tint for airflow. */
data class AcModeColors(val heroStart: Color, val heroEnd: Color, val accent: Color, val air: Color)

val AcMode.colors: AcModeColors
    get() = when (this) {
        AcMode.COOL -> AcModeColors(Color(0xFF2563EB), Color(0xFF1E3A8A), Color(0xFF2563EB), Color(0xFFBFDBFE))
        AcMode.HEAT -> AcModeColors(Color(0xFFEA580C), Color(0xFF9A3412), Color(0xFFEA580C), Color(0xFFFED7AA))
        AcMode.FAN -> AcModeColors(Color(0xFF16A34A), Color(0xFF14532D), Color(0xFF16A34A), Color(0xFFBBF7D0))
        AcMode.DRY -> AcModeColors(Color(0xFFCA8A04), Color(0xFF713F12), Color(0xFFCA8A04), Color(0xFFFEF08A))
        AcMode.AUTO -> AcModeColors(Color(0xFF7C3AED), Color(0xFF4C1D95), Color(0xFF7C3AED), Color(0xFFDDD6FE))
    }

val AcMode.icon: ImageVector
    get() = when (this) {
        AcMode.COOL -> Icons.Outlined.AcUnit
        AcMode.HEAT -> Icons.Outlined.LocalFireDepartment
        AcMode.DRY -> Icons.Outlined.WaterDrop
        AcMode.FAN -> Icons.Outlined.Air
        AcMode.AUTO -> Icons.Outlined.Autorenew
    }

val AC_OFF_GRADIENT = listOf(Color(0xFF64748B), Color(0xFF334155))

/** Wall-mounted split unit; airflow streams out while on and fades away (animation stopped) when off. */
@Composable
fun AcUnitVisual(state: AcState, modifier: Modifier = Modifier) {
    val dim by animateFloatAsState(if (state.power) 1f else 0.55f, tween(600), label = "acDim")
    val led = if (state.power) state.mode.colors.accent else Color(0xFF94A3B8)
    Column(modifier.semantics { contentDescription = if (state.power) "Animasi AC menyala, mode ${state.mode.label}" else "AC mati" }) {
        Canvas(Modifier.fillMaxWidth().height(70.dp)) {
            val left = size.width * 0.08f
            val width = size.width * 0.84f
            val bodyH = size.height - 4.dp.toPx()
            val r = CornerRadius(18.dp.toPx())
            drawRoundRect(
                Brush.verticalGradient(listOf(Color.White, Color(0xFFE2E8F0)), startY = 0f, endY = bodyH),
                topLeft = Offset(left, 0f), size = Size(width, bodyH), cornerRadius = r, alpha = dim,
            )
            // Air outlet slot and louver.
            val slotY = bodyH * 0.74f
            drawRoundRect(
                Color(0xFF334155).copy(alpha = 0.55f * dim),
                topLeft = Offset(left + width * 0.08f, slotY), size = Size(width * 0.84f, 7.dp.toPx()),
                cornerRadius = CornerRadius(4.dp.toPx()),
            )
            drawLine(Color(0xFF94A3B8).copy(alpha = dim), Offset(left + width * 0.1f, bodyH * 0.38f), Offset(left + width * 0.55f, bodyH * 0.38f), 1.5.dp.toPx())
            // Status LED with glow.
            val ledCenter = Offset(left + width * 0.88f, bodyH * 0.34f)
            if (state.power) drawCircle(led.copy(alpha = 0.25f), 9.dp.toPx(), ledCenter)
            drawCircle(led.copy(alpha = dim), 4.dp.toPx(), ledCenter)
        }
        Box(Modifier.fillMaxWidth().height(64.dp)) {
            androidx.compose.animation.AnimatedVisibility(state.power, enter = fadeIn(tween(500)), exit = fadeOut(tween(600))) {
                AirFlow(state.mode.colors.air, state.fan, state.swing, Modifier.fillMaxWidth().height(64.dp))
            }
        }
    }
}

@Composable
private fun AirFlow(color: Color, fan: AcFan, swing: Boolean, modifier: Modifier) {
    val period = when (fan) {
        AcFan.LOW -> 1500
        AcFan.MEDIUM -> 1050
        AcFan.HIGH -> 700
        AcFan.AUTO -> 1150
    }
    val transition = rememberInfiniteTransition(label = "airflow")
    val phase by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(period, easing = LinearEasing)), label = "airPhase")
    val sway by transition.animateFloat(-1f, 1f, infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "airSway")
    Canvas(modifier) {
        val lines = 5
        val dash = 14.dp.toPx()
        val gap = 10.dp.toPx()
        val drift = if (swing) sway * 14.dp.toPx() else 0f
        repeat(lines) { i ->
            val x = size.width * (0.22f + 0.14f * i)
            val spread = (i - (lines - 1) / 2f) * 7.dp.toPx()
            val path = Path().apply {
                moveTo(x, 0f)
                cubicTo(
                    x + spread * 0.3f + drift * 0.3f, size.height * 0.35f,
                    x + spread * 0.8f - 6.dp.toPx() + drift * 0.7f, size.height * 0.65f,
                    x + spread + drift, size.height,
                )
            }
            drawPath(
                path,
                Brush.verticalGradient(listOf(color, color.copy(alpha = 0f)), startY = 0f, endY = size.height),
                style = Stroke(
                    width = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                    // Decreasing phase moves the dashes along the path, i.e. away from the unit.
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, gap), (dash + gap) * (1f - phase)),
                ),
            )
        }
    }
}
