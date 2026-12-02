package app.podiumpodcasts.podium.ui.component.media

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.Player
import app.podiumpodcasts.podium.R
import app.podiumpodcasts.podium.ui.component.common.SwitchableDynamicMaterialExpressiveTheme
import app.podiumpodcasts.podium.ui.dialog.ShimmerAsyncImage
import app.podiumpodcasts.podium.ui.helper.LocalSettingsRepository
import app.podiumpodcasts.podium.ui.theme.Typography
import app.podiumpodcasts.podium.ui.vm.MediaPlayerViewModel

val LocalFloatingMediaPlayerShown = compositionLocalOf { false }
val LocalFloatingMediaPlayerHeight = compositionLocalOf { 0.dp }

val FloatingMediaPlayerHeight = 120.dp
val FloatingMediaPlayerMaxWidth = 500.dp
val FloatingMediaPlayerBreakpoint = FloatingMediaPlayerMaxWidth + 200.dp

private val ArtworkSize = 96.dp
private val PaddingStart = (FloatingMediaPlayerHeight - ArtworkSize) / 2
// same as the start so the extended pill is symmetric
private val PaddingEnd = PaddingStart
private val LabelSpacing = 16.dp

/**
 * Extended-FAB style player: the round play button turns into the spinning cover art once playback
 * starts, and the episode info extends to its right while [expanded] (collapses while scrolling down).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FloatingMediaPlayer(
    hide: Boolean = false,
    expanded: Boolean = true,
    showMediaPlayerBottomSheet: Boolean = false,
    onMediaPlayerShownChange: (shown: Boolean) -> Unit,
    onClick: () -> Unit
) {
    val settingsRepository = LocalSettingsRepository.current
    val vm = viewModel<MediaPlayerViewModel>()

    val enableArtworkColors = settingsRepository.appearance.enableArtworkColors.collectAsState(true)

    // before playback started it is only a play button for the last episode
    val started = vm.isPlayerVisible

    val showMediaPlayer = remember { mutableStateOf(false) }
    LaunchedEffect(vm.isPlayerVisible, vm.hasMediaItem, showMediaPlayerBottomSheet) {
        showMediaPlayer.value = (vm.isPlayerVisible || vm.hasMediaItem) && !showMediaPlayerBottomSheet
        onMediaPlayerShownChange(showMediaPlayer.value)
    }

    val progressState = vm.getProgressState()

    BoxWithConstraints {
        // Scaffold places this full-width FAB slot 16dp left of the screen edge, so the 32dp start
        // padding already leaves 16dp on both sides of the pill
        val labelWidth = (maxWidth.coerceAtMost(FloatingMediaPlayerMaxWidth) - 32.dp
                - PaddingStart - ArtworkSize - LabelSpacing - PaddingEnd)
            .coerceIn(96.dp, 320.dp)

        Box(
            Modifier.fillMaxSize(),
            contentAlignment = when(maxWidth > FloatingMediaPlayerBreakpoint) {
                true -> Alignment.BottomStart
                false -> Alignment.BottomEnd
            }
        ) {
            AnimatedVisibility(
                visible = showMediaPlayer.value && !hide,
                enter = fadeIn() + slideInVertically { it },
                exit = fadeOut() + slideOutVertically { it }
            ) {
                SwitchableDynamicMaterialExpressiveTheme(
                    enable = enableArtworkColors.value,
                    seedColor = Color(vm.metadataImageSeedColor ?: 1)
                ) {
                    PlayerFab(
                        modifier = Modifier.padding(start = 32.dp),
                        expanded = expanded && started,
                        onClick = { if(started) onClick() else vm.play() },
                        icon = { PlayPauseArtwork(vm) }
                    ) {
                        Column(Modifier.width(labelWidth)) {
                            Text(
                                text = (vm.mediaMetadata?.title ?: "").toString(),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                style = Typography.titleMediumEmphasized
                            )

                            Text(
                                text = (vm.mediaMetadata?.subtitle ?: "").toString(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = Typography.labelMedium
                            )

                            Spacer(Modifier.height(4.dp))

                            SquigglyProgress(
                                modifier = Modifier.fillMaxWidth(),
                                progress = { progressState.value },
                                playing = vm.isPlaying,
                                // primary on the primaryContainer FAB is barely visible
                                color = LocalContentColor.current
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Same mechanics as Material's extended FAB (width lerp + fade on the expressive fast specs),
 * but with room for a 56dp artwork instead of a 28dp icon.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PlayerFab(
    modifier: Modifier,
    expanded: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    label: @Composable () -> Unit
) {
    val transition = updateTransition(if(expanded) 1f else 0f, label = "expanded")
    val motionScheme = MotionScheme.expressive()
    val widthProgress = transition.animateFloat({ motionScheme.fastSpatialSpec() }) { it }
    val alphaProgress = transition.animateFloat({ motionScheme.fastEffectsSpec() }) { it }

    FloatingActionButton(
        modifier = modifier,
        onClick = onClick,
        shape = FloatingActionButtonDefaults.largeExtendedFabShape
    ) {
        Row(
            modifier = Modifier
                .layout { measurable, constraints ->
                    val expandedWidth = measurable.maxIntrinsicWidth(constraints.maxHeight)
                    val width = lerp(
                        FloatingMediaPlayerHeight.roundToPx(),
                        expandedWidth,
                        widthProgress.value
                    )
                    val placeable = measurable.measure(constraints)
                    layout(width, placeable.height) { placeable.place(0, 0) }
                }
                .height(FloatingMediaPlayerHeight)
                .padding(start = PaddingStart, end = PaddingEnd),
            verticalAlignment = Alignment.CenterVertically
        ) {
            icon()

            val fullyCollapsed = remember(transition) {
                derivedStateOf { transition.currentState == 0f && !transition.isRunning }
            }

            if(!fullyCollapsed.value) Row(
                Modifier.graphicsLayer { alpha = alphaProgress.value }
            ) {
                Spacer(Modifier.width(LabelSpacing))
                label()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PlayPauseArtwork(vm: MediaPlayerViewModel) {
    // spins while playing and stops where it is on pause
    val rotation = remember { Animatable(0f) }
    LaunchedEffect(vm.isPlaying) {
        while(vm.isPlaying) {
            rotation.snapTo(rotation.value % 360f)
            rotation.animateTo(rotation.value + 360f, tween(12_000, easing = LinearEasing))
        }
    }

    val label = stringResource(
        if(vm.isPlaying) R.string.common_action_pause else R.string.common_action_play
    )

    Box(
        Modifier
            .size(ArtworkSize)
            .clip(CircleShape)
            .clickable(onClickLabel = label) { if(vm.isPlaying) vm.pause() else vm.play() },
        contentAlignment = Alignment.Center
    ) {
        val artworkUri = vm.mediaMetadata?.artworkUri?.takeIf { it.toString().isNotEmpty() }

        // the restored last episode shows its cover right away (Coil serves it from its disk cache)
        Crossfade(artworkUri) { uri ->
            if(uri == null) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.PlayArrow, label, Modifier.size(48.dp))
            } else ShimmerAsyncImage(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationZ = rotation.value },
                model = uri,
                contentDescription = label,
                contentScale = ContentScale.Crop
            )
        }

        val buffering = vm.playbackState == Player.STATE_BUFFERING

        // paused, not started or buffering: dim the cover so it reads as a play button
        AnimatedVisibility(
            visible = artworkUri != null && (!vm.isPlaying || buffering),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                Crossfade(buffering) { buffering ->
                    if(buffering)
                        LoadingIndicator(Modifier.size(64.dp), color = Color.White)
                    else
                        Icon(Icons.Rounded.PlayArrow, null, Modifier.size(48.dp), tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun FloatingMediaPlayerSpacer(
    additionalHeight: Dp = 0.dp
) {
    Spacer(
        Modifier.height(LocalFloatingMediaPlayerHeight.current + additionalHeight)
    )
}
