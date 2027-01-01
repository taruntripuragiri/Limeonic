/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.components.sliders

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.metrolist.shared.ui.sound.MetroEasterEggState
import kotlin.math.max
import kotlin.math.roundToInt

/** 5-bar waveform mark in a 1000-unit reference, matching the launcher icon geometry. */
private val WaveformMarkerOffsets = floatArrayOf(-220f, -110f, 0f, 110f, 220f)
private val WaveformMarkerHeights = floatArrayOf(240f, 350f, 500f, 350f, 240f)
private const val WAVEFORM_MARKER_BAR_WIDTH = 72f
private const val WAVEFORM_MARKER_REFERENCE_HEIGHT = 500f
private const val WAVEFORM_MARKER_ASPECT_RATIO = 512f / 500f
private val WAVEFORM_MARKER_HEIGHT = 22.dp
private val WAVEFORM_TRACK_THICKNESS = 4.dp
private val WAVEFORM_TRACK_AMPLITUDE = 5.dp
private val WAVEFORM_TRACK_WAVELENGTH = 32.dp

private fun DrawScope.drawWaveformMarker(
    centerX: Float,
    centerY: Float,
    height: Float,
    color: Color,
    alpha: Float,
) {
    val unit = height / WAVEFORM_MARKER_REFERENCE_HEIGHT
    val barWidth = WAVEFORM_MARKER_BAR_WIDTH * unit
    val cornerRadius = CornerRadius(barWidth / 2f)
    WaveformMarkerOffsets.forEachIndexed { index, offset ->
        val barHeight = WaveformMarkerHeights[index] * unit
        drawRoundRect(
            color = color,
            topLeft = Offset(centerX + offset * unit - barWidth / 2f, centerY - barHeight / 2f),
            size = Size(barWidth, barHeight),
            cornerRadius = cornerRadius,
            alpha = alpha,
        )
    }
}

@Stable
class MetroProgressTransitionState {
    internal var previousSongId: String? = null
    internal var currentTrackSongId: String? = null
    internal var lastSeenSkip = MetroEasterEggState.latestSkip
    internal var lastSongProgress: Float = 0f
    internal var isTransitioning by mutableStateOf(false)
    internal val headFraction = Animatable(0f)
    internal val alpha = Animatable(1f)
    internal var trackWidthPx: Float = 0f
}

@Composable
internal fun MetroProgress(
    progress: () -> Float,
    bufferedFraction: () -> Float,
    color: Color,
    isDragging: Boolean,
    animate: Boolean,
    songId: String? = null,
    transitionState: MetroProgressTransitionState = remember { MetroProgressTransitionState() },
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val containerHeight = 48.dp
    val trackThicknessPx = with(density) { WAVEFORM_TRACK_THICKNESS.toPx() }
    val waveAmplitudePx = with(density) { WAVEFORM_TRACK_AMPLITUDE.toPx() }
    val waveWavelengthPx = with(density) { WAVEFORM_TRACK_WAVELENGTH.toPx() }
    val markerHeightPx = with(density) { WAVEFORM_MARKER_HEIGHT.toPx() }
    val markerWidthPx = markerHeightPx * WAVEFORM_MARKER_ASPECT_RATIO

    val wavePath = remember { Path() }

    LaunchedEffect(isDragging) {
        if (isDragging && transitionState.isTransitioning) {
            transitionState.headFraction.stop()
            transitionState.alpha.stop()
            transitionState.alpha.snapTo(1f)
            transitionState.isTransitioning = false
        }
    }

    LaunchedEffect(songId) {
        // The queue key can arrive after the song during restoration or a track change.
        songId ?: return@LaunchedEffect
        val prev = transitionState.previousSongId
        transitionState.previousSongId = songId
        if (prev != null && prev != songId) {
            val skip = MetroEasterEggState.latestSkip
            val backward = skip !== transitionState.lastSeenSkip && skip.backwardDestination == songId
            transitionState.lastSeenSkip = skip
            if (animate && !isDragging) {
                val startPosition = transitionState.lastSongProgress
                var completed = false
                transitionState.isTransitioning = true
                try {
                    if (backward) {
                        // Going back to a previous track: fade out cleanly in place without shooting forward or moonwalking.
                        transitionState.headFraction.snapTo(startPosition)
                        transitionState.alpha.snapTo(1f)
                        transitionState.alpha.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(durationMillis = 200),
                        )
                        transitionState.headFraction.snapTo(0f)
                        transitionState.alpha.snapTo(1f)
                    } else if (transitionState.trackWidthPx > 0f) {
                        // Track completion or skip forward: continue forward from current position, exit right, start at 0.0f.
                        val markerWidthFraction = markerWidthPx / transitionState.trackWidthPx
                        val target = 1.0f + markerWidthFraction
                        if (startPosition < target) {
                            val distance = (target - startPosition).coerceAtLeast(0.15f)
                            val duration = (distance * 450f).toInt().coerceIn(280, 650)

                            transitionState.alpha.snapTo(1f)
                            transitionState.headFraction.snapTo(startPosition)
                            transitionState.headFraction.animateTo(
                                targetValue = target,
                                animationSpec = tween(durationMillis = duration, easing = FastOutLinearInEasing),
                            )
                        }
                        transitionState.headFraction.snapTo(0f)
                    } else {
                        transitionState.headFraction.snapTo(0f)
                        transitionState.alpha.snapTo(1f)
                    }
                    completed = true
                } finally {
                    // A rapid skip cancels this before its own transition starts, and that one continues from here.
                    transitionState.currentTrackSongId = songId
                    transitionState.lastSongProgress = if (completed) 0f else transitionState.headFraction.value
                    transitionState.isTransitioning = false
                }
            } else {
                transitionState.currentTrackSongId = songId
                transitionState.lastSongProgress = 0f
            }
        } else {
            transitionState.currentTrackSongId = songId
        }
    }

    Canvas(
        modifier =
            modifier
                .fillMaxWidth()
                .height(containerHeight)
                .onSizeChanged { size ->
                    transitionState.trackWidthPx = size.width.toFloat()
                },
    ) {
        val currentProgress =
            if (!isDragging && transitionState.isTransitioning) {
                transitionState.headFraction.value
            } else {
                val p = progress().coerceIn(0f, 1f)
                if (songId == transitionState.currentTrackSongId) {
                    transitionState.lastSongProgress = p
                }
                p
            }
        val markerAlpha = if (!isDragging && transitionState.isTransitioning) transitionState.alpha.value else 1f

        val centerY = size.height / 2f
        val trackThickness = trackThicknessPx
        val playedTrackColor = color
        val inactiveTrackColor = color.copy(alpha = 0.28f)
        val bufferedTrackColor = color.copy(alpha = 0.45f)

        val headX = size.width * currentProgress
        val clampedHeadX = headX.coerceIn(0f, size.width)
        val safeBuffered = (bufferedFraction().takeIf { it.isFinite() } ?: 0f).coerceIn(0f, 1f)
        val bufferedX = size.width * safeBuffered

        // Waveform track: a continuous rounded wave, segmented by progress.
        val halfStroke = trackThickness / 2f
        val startX = minOf(halfStroke, size.width / 2f)
        val endX = maxOf(size.width - halfStroke, startX)
        val trackLength = endX - startX
        if (trackLength > 0f) {
            val amplitude = waveAmplitudePx.coerceAtMost(size.height / 2f - halfStroke)
            val cycleCount = max(1, (trackLength / waveWavelengthPx).roundToInt())
            val halfWave = trackLength / (cycleCount * 2f)
            wavePath.rewind()
            wavePath.moveTo(startX, centerY)
            var anchorX = startX
            var controlY = centerY - amplitude
            repeat(cycleCount * 2) {
                wavePath.quadraticTo(anchorX + halfWave / 2f, controlY, anchorX + halfWave, centerY)
                anchorX += halfWave
                controlY = if (controlY < centerY) centerY + amplitude else centerY - amplitude
            }
            val waveStroke = Stroke(width = trackThickness, cap = StrokeCap.Round)

            fun drawWaveSegment(
                left: Float,
                right: Float,
                tint: Color,
            ) {
                if (right <= left) return
                clipRect(left = left, top = 0f, right = right, bottom = size.height) {
                    drawPath(path = wavePath, color = tint, style = waveStroke)
                }
            }

            drawWaveSegment(0f, size.width, inactiveTrackColor)
            if (bufferedX > clampedHeadX) {
                drawWaveSegment(clampedHeadX, bufferedX, bufferedTrackColor.copy(alpha = bufferedTrackColor.alpha * markerAlpha))
            }
            if (clampedHeadX > 0f) {
                drawWaveSegment(0f, clampedHeadX, playedTrackColor.copy(alpha = playedTrackColor.alpha * markerAlpha))
            }
        }

        // 4. Waveform marker, pinned fully inside the track at both ends and sliding out right on track change.
        if (markerAlpha > 0f && size.width > 0f) {
            val markerHalfWidth = markerWidthPx / 2f
            val centerLimit = (size.width - markerHalfWidth).coerceAtLeast(markerHalfWidth)
            val markerCenterX =
                if (currentProgress > 1f) {
                    centerLimit + (currentProgress - 1f) * size.width
                } else {
                    headX.coerceIn(markerHalfWidth, centerLimit)
                }
            clipRect(left = 0f, top = 0f, right = size.width, bottom = size.height) {
                drawWaveformMarker(
                    centerX = markerCenterX,
                    centerY = centerY,
                    height = markerHeightPx,
                    color = playedTrackColor,
                    alpha = markerAlpha,
                )
            }
        }
    }
}
