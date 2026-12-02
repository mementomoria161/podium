package app.podiumpodcasts.podium.ui.dialog.bottomsheet.media

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.podiumpodcasts.podium.R
import app.podiumpodcasts.podium.ui.theme.Typography
import app.podiumpodcasts.podium.ui.vm.MediaPlayerViewModel

// sleep timer slider: 5-minute steps up to 90, one step past that means "end of episode"
const val SLEEP_TIMER_STEP_MINUTES = 5
const val SLEEP_TIMER_MAX_MINUTES = 90
const val SLEEP_TIMER_END_OF_EPISODE = SLEEP_TIMER_MAX_MINUTES + SLEEP_TIMER_STEP_MINUTES

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MediaPlayerSleepTimerBottomSheet(
    onDismiss: () -> Unit
) {
    val vm = viewModel<MediaPlayerViewModel>()

    // 0 = off, SLEEP_TIMER_END_OF_EPISODE = end of episode, else minutes
    var sliderValue by remember { mutableStateOf(0f) }

    val sleepTimerState = vm.getSleepTimerState()

    LaunchedEffect(sleepTimerState.value, vm.sleepTimerEndOfEpisode) {
        sliderValue = when {
            vm.sleepTimerEndOfEpisode -> SLEEP_TIMER_END_OF_EPISODE.toFloat()
            else -> sleepTimerState.value?.toFloat() ?: 0f
        }
    }

    val minutes = sliderValue.toInt()
    val isEnabled = minutes > 0

    ModalBottomSheet(
        sheetState = rememberModalBottomSheetState(),
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AnimatedContent(isEnabled) { isEnabled ->
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        modifier = Modifier.size(32.dp),
                        imageVector = Icons.Rounded.Bedtime,
                        contentDescription = stringResource(R.string.common_sleep_timer),
                        tint = when(isEnabled) {
                            true -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                    )

                    Spacer(Modifier.width(16.dp))

                    Text(
                        text = when {
                            !isEnabled -> stringResource(R.string.common_sleep_timer_off)
                            minutes >= SLEEP_TIMER_END_OF_EPISODE ->
                                stringResource(R.string.sleep_timer_end_of_episode)

                            else -> stringResource(R.string.template_min, minutes)
                        },
                        color = when(isEnabled) {
                            true -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurface
                        },
                        style = Typography.headlineMediumEmphasized
                    )
                }
            }

            Slider(
                value = sliderValue,
                valueRange = 0f..SLEEP_TIMER_END_OF_EPISODE.toFloat(),
                steps = SLEEP_TIMER_END_OF_EPISODE / SLEEP_TIMER_STEP_MINUTES - 1,
                onValueChange = { sliderValue = it },
                onValueChangeFinished = {
                    when {
                        minutes <= 0 -> vm.setSleepTimer(null)
                        minutes >= SLEEP_TIMER_END_OF_EPISODE -> vm.setSleepTimer(null, endOfEpisode = true)
                        else -> vm.setSleepTimer(System.currentTimeMillis() + minutes * 60_000L)
                    }
                }
            )
        }
    }
}
