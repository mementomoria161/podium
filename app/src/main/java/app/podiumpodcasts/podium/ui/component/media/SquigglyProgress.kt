package app.podiumpodcasts.podium.ui.component.media

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.cos

// values from AOSP SystemUI (qs_media_seekbar_progress_* dimens)
private val WaveLength = 20.dp
private val LineAmplitude = 1.5.dp
private val PhaseSpeed = 8.dp // per second
private val StrokeWidth = 2.dp
private val ThumbWidth = 4.dp
private val ThumbHeight = 16.dp
private const val DisabledAlpha = 77 / 255f

// amplitude fades out over this many wavelengths around the wave end
private const val TransitionPeriods = 1.5f
private const val MinWaveEndpoint = 0.2f
private const val MatchedWaveEndpoint = 0.6f

private val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
private val StandardDecelerate = CubicBezierEasing(0f, 0f, 0f, 1f)

private fun lerpInvSat(a: Float, b: Float, v: Float) = ((v - a) / (b - a)).coerceIn(0f, 1f)

/**
 * Compose port of the media-notification progress line from Android SystemUI
 * (com.android.systemui.media.controls.ui.drawable.SquigglyProgress, Apache 2.0).
 */
@Composable
fun SquigglyProgress(
    progress: () -> Float,
    playing: Boolean,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary
) {
    val heightFraction = remember { Animatable(0f) }
    LaunchedEffect(playing) {
        if(playing) {
            delay(60)
            heightFraction.animateTo(1f, tween(800, easing = EmphasizedDecelerate))
        } else {
            heightFraction.animateTo(0f, tween(550, easing = StandardDecelerate))
        }
    }

    // phase in dp, advanced per frame while playing; only read while drawing
    val phaseOffset = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(playing) {
        if(!playing) return@LaunchedEffect
        var last = withFrameMillis { it }
        while(true) {
            val now = withFrameMillis { it }
            phaseOffset.floatValue =
                (phaseOffset.floatValue + (now - last) / 1000f * PhaseSpeed.value) % WaveLength.value
            last = now
        }
    }

    val path = remember { Path() }

    Canvas(modifier.height(ThumbHeight)) {
        val waveLength = WaveLength.toPx()
        val lineAmplitude = LineAmplitude.toPx()
        val strokeWidth = StrokeWidth.toPx()
        val phase = phaseOffset.floatValue.dp.toPx()
        val amplitudeFraction = heightFraction.value

        val p = progress().coerceIn(0f, 1f)
        val totalWidth = size.width
        val totalProgressPx = totalWidth * p
        val waveProgressPx = totalWidth * (
                if(p > MatchedWaveEndpoint) p
                else lerp(MinWaveEndpoint, MatchedWaveEndpoint, lerpInvSat(0f, MatchedWaveEndpoint, p))
                )

        val waveStart = -phase - waveLength / 2f
        val transitionLength = TransitionPeriods * waveLength

        fun amplitude(x: Float, sign: Float): Float = sign * amplitudeFraction * lineAmplitude *
                lerpInvSat(waveProgressPx + transitionLength / 2f, waveProgressPx - transitionLength / 2f, x)

        path.rewind()
        path.moveTo(waveStart, 0f)

        // build the wave half a wavelength at a time
        var currentX = waveStart
        var waveSign = 1f
        var currentAmp = amplitude(currentX, waveSign)
        val dist = waveLength / 2f
        while(currentX < totalWidth) {
            waveSign = -waveSign
            val nextX = currentX + dist
            val midX = currentX + dist / 2f
            val nextAmp = amplitude(nextX, waveSign)
            path.cubicTo(midX, currentAmp, midX, nextAmp, nextX, nextAmp)
            currentAmp = nextAmp
            currentX = nextX
        }

        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        val clipTop = lineAmplitude + strokeWidth

        translate(top = size.height / 2f) {
            clipRect(0f, -clipTop, totalProgressPx, clipTop) {
                drawPath(path, color, style = stroke)
            }
            clipRect(totalProgressPx, -clipTop, totalWidth, clipTop) {
                drawPath(path, color.copy(alpha = color.alpha * DisabledAlpha), style = stroke)
            }

            // round cap at the start of the wave
            val startAmp = cos(abs(waveStart) / waveLength * 2f * Math.PI.toFloat())
            drawCircle(color, strokeWidth / 2f, Offset(0f, startAmp * lineAmplitude * amplitudeFraction))

            // thumb (media_seekbar_thumb: 4x16dp rounded bar)
            val thumbWidth = ThumbWidth.toPx()
            drawRoundRect(
                color = color,
                topLeft = Offset(
                    (totalProgressPx - thumbWidth / 2f).coerceIn(0f, totalWidth - thumbWidth),
                    -size.height / 2f
                ),
                size = Size(thumbWidth, size.height),
                cornerRadius = CornerRadius(thumbWidth / 2f)
            )
        }
    }
}

