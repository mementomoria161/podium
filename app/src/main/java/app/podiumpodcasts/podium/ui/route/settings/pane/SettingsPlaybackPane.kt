package app.podiumpodcasts.podium.ui.route.settings.pane

import android.annotation.SuppressLint
import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import app.podiumpodcasts.podium.ui.component.settings.SettingsHeader
import app.podiumpodcasts.podium.ui.component.settings.SettingsListItem
import app.podiumpodcasts.podium.ui.component.settings.SettingsSwitchListItem
import app.podiumpodcasts.podium.ui.component.settings.SettingsSliderListItem
import app.podiumpodcasts.podium.ui.dialog.bottomsheet.media.SLEEP_TIMER_END_OF_EPISODE
import app.podiumpodcasts.podium.ui.dialog.bottomsheet.media.SLEEP_TIMER_MAX_MINUTES
import app.podiumpodcasts.podium.ui.dialog.bottomsheet.media.SLEEP_TIMER_STEP_MINUTES
import kotlin.math.roundToInt
import java.util.Calendar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.podiumpodcasts.podium.R
import app.podiumpodcasts.podium.ui.component.settings.SettingsSecondsSliderListItem
import app.podiumpodcasts.podium.ui.custom.icons.Forward
import app.podiumpodcasts.podium.ui.helper.LocalDatabase
import app.podiumpodcasts.podium.ui.helper.LocalSettingsRepository
import app.podiumpodcasts.podium.ui.route.settings.SettingsPaneKey
import app.podiumpodcasts.podium.ui.vm.MediaPlayerViewModel
import app.podiumpodcasts.podium.ui.vm.SettingsViewModel
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@SuppressLint("ParcelCreator")
@Serializable
class SettingsPlaybackKey : SettingsPaneKey()

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SettingsPlaybackPane(
    navigationIcon: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()

    val db = LocalDatabase.current
    val settingsRepository = LocalSettingsRepository.current

    val vm = viewModel { SettingsViewModel(db, settingsRepository) }
    val mediaPlayerViewModel = viewModel<MediaPlayerViewModel>()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = navigationIcon,

                title = {
                    Text(stringResource(R.string.route_settings_playback))
                }
            )
        }
    ) {
        LazyColumn(
            Modifier
                .padding(it)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),

            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
        ) {
            item {
                val increment = vm.repository.behavior.playerSeekBackIncrement.collectAsState(10000)

                val seconds = remember { mutableStateOf(10) }
                LaunchedEffect(increment.value) { seconds.value = (increment.value / 1000).toInt() }

                SettingsSecondsSliderListItem(
                    icon = {
                        Icon(
                            Icons.Rounded.Replay,
                            stringResource(R.string.route_settings_player_seek_back_increment)
                        )
                    },
                    label = stringResource(R.string.route_settings_player_seek_back_increment),

                    value = seconds.value,
                    onValueChange = { seconds.value = it },

                    min = 1,
                    max = 120,

                    onValueChangeFinished = {
                        scope.launch {
                            vm.repository.behavior.setPlayerSeekBackIncrement(seconds.value * 1000L)
                            mediaPlayerViewModel.updateSeekBackIncrement(seconds.value * 1000L)
                        }
                    },

                    index = 0,
                    count = 2
                )
            }

            item {
                val increment =
                    vm.repository.behavior.playerSeekForwardIncrement.collectAsState(10000)

                val seconds = remember { mutableStateOf(10) }
                LaunchedEffect(increment.value) { seconds.value = (increment.value / 1000).toInt() }

                SettingsSecondsSliderListItem(
                    icon = {
                        Icon(
                            Icons.Rounded.Forward,
                            stringResource(R.string.route_settings_player_seek_forward_increment)
                        )
                    },
                    label = stringResource(R.string.route_settings_player_seek_forward_increment),

                    value = seconds.value,
                    onValueChange = { seconds.value = it },

                    min = 1,
                    max = 120,

                    onValueChangeFinished = {
                        scope.launch {
                            vm.repository.behavior.setPlayerSeekForwardIncrement(seconds.value * 1000L)
                            mediaPlayerViewModel.updateSeekForwardIncrement(seconds.value * 1000L)
                        }
                    },

                    index = 1,
                    count = 2
                )
            }

            item { Spacer(Modifier.height(32.dp)) }

            item { SettingsHeader(stringResource(R.string.route_settings_sleep_timer)) }

            item {
                val behavior = vm.repository.behavior
                val enabled = behavior.autoSleepTimer.collectAsState(false)
                val start = behavior.autoSleepTimerStart.collectAsState(22 * 60)
                val end = behavior.autoSleepTimerEnd.collectAsState(6 * 60)
                val savedMinutes = behavior.sleepTimerMinutes.collectAsState(30)
                val savedEndOfEpisode = behavior.sleepTimerEndOfEpisode.collectAsState(false)

                // same scale as the player's sleep timer: one step past the max is "end of episode"
                val duration = remember { mutableIntStateOf(30) }
                LaunchedEffect(savedMinutes.value, savedEndOfEpisode.value) {
                    duration.intValue = if(savedEndOfEpisode.value) SLEEP_TIMER_END_OF_EPISODE
                    else savedMinutes.value.coerceIn(SLEEP_TIMER_STEP_MINUTES, SLEEP_TIMER_MAX_MINUTES)
                }

                Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                    SettingsSwitchListItem(
                        checked = enabled.value,
                        onCheckedChange = { scope.launch { behavior.setAutoSleepTimer(it) } },

                        icon = { Icon(Icons.Rounded.NightsStay, null) },
                        label = stringResource(R.string.route_settings_auto_sleep_timer),
                        description = stringResource(R.string.route_settings_auto_sleep_timer_description),

                        index = 0,
                        count = 4
                    )

                    TimeListItem(
                        icon = Icons.Rounded.Bedtime,
                        label = stringResource(R.string.route_settings_auto_sleep_timer_start),
                        minuteOfDay = start.value,
                        onChange = { scope.launch { behavior.setAutoSleepTimerStart(it) } },
                        enabled = enabled.value,
                        index = 1,
                        count = 4
                    )

                    TimeListItem(
                        icon = Icons.Rounded.WbSunny,
                        label = stringResource(R.string.route_settings_auto_sleep_timer_end),
                        minuteOfDay = end.value,
                        onChange = { scope.launch { behavior.setAutoSleepTimerEnd(it) } },
                        enabled = enabled.value,
                        index = 2,
                        count = 4
                    )

                    SettingsSliderListItem(
                        icon = { Icon(Icons.Rounded.Timer, null) },
                        label = stringResource(R.string.sleep_timer_duration),

                        value = duration.intValue.toFloat(),
                        onValueChange = { duration.intValue = it.roundToInt() },
                        enabled = enabled.value,
                        valueRange = SLEEP_TIMER_STEP_MINUTES.toFloat()..SLEEP_TIMER_END_OF_EPISODE.toFloat(),
                        steps = SLEEP_TIMER_END_OF_EPISODE / SLEEP_TIMER_STEP_MINUTES - 2,
                        onValueChangeFinished = {
                            val endOfEpisode = duration.intValue >= SLEEP_TIMER_END_OF_EPISODE
                            scope.launch {
                                behavior.setSleepTimer(
                                    if(endOfEpisode) savedMinutes.value else duration.intValue,
                                    endOfEpisode
                                )
                            }
                        },

                        supportingContent = {
                            Text(
                                if(duration.intValue >= SLEEP_TIMER_END_OF_EPISODE)
                                    stringResource(R.string.sleep_timer_end_of_episode)
                                else stringResource(R.string.template_min, duration.intValue)
                            )
                        },

                        index = 3,
                        count = 4
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeListItem(
    icon: ImageVector,
    label: String,
    minuteOfDay: Int,
    onChange: (minuteOfDay: Int) -> Unit,
    enabled: Boolean,
    index: Int,
    count: Int
) {
    val context = LocalContext.current
    var showPicker by remember { mutableStateOf(false) }

    SettingsListItem(
        icon = { Icon(icon, null) },
        label = label,
        description = DateFormat.getTimeFormat(context).format(
            Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, minuteOfDay / 60)
                set(Calendar.MINUTE, minuteOfDay % 60)
            }.time
        ),
        enabled = enabled,
        index = index,
        count = count,
        onClick = { showPicker = true }
    )

    if(showPicker) {
        val state = rememberTimePickerState(
            initialHour = minuteOfDay / 60,
            initialMinute = minuteOfDay % 60,
            is24Hour = DateFormat.is24HourFormat(context)
        )

        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text(label) },
            text = { TimePicker(state) },
            confirmButton = {
                TextButton(onClick = {
                    onChange(state.hour * 60 + state.minute)
                    showPicker = false
                }) { Text(stringResource(android.R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text(stringResource(android.R.string.cancel))
                }
            }
        )
    }
}