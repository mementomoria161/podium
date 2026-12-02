package app.podiumpodcasts.podium

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import app.podiumpodcasts.podium.api.db.dao.PodcastEpisodesFilter
import app.podiumpodcasts.podium.api.db.dao.PodcastEpisodesOrder
import app.podiumpodcasts.podium.api.db.dao.PodcastEpisodesOrderBy
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

object SettingsKeys {
    val APPEARANCE_ENABLE_ARTWORK_COLORS = booleanPreferencesKey("appearance_enable_artwork_colors")
    val APPEARANCE_ENABLE_DYNAMIC_COLORS = booleanPreferencesKey("appearance_enable_dynamic_colors")
    val APPEARANCE_USE_ALTERNATIVE_BRANDING =
        booleanPreferencesKey("appearance_use_alternative_branding")

    val BEHAVIOR_PLAYER_PLAYBACK_SPEED =
        floatPreferencesKey("behavior_player_playback_speed")
    val BEHAVIOR_LIBRARY_VIEW = stringPreferencesKey("behavior_library_view")
    val BEHAVIOR_LIBRARY_ORDER_BY = stringPreferencesKey("behavior_library_order_by")
    val BEHAVIOR_LIBRARY_ORDER = stringPreferencesKey("behavior_library_order")
    val BEHAVIOR_PLAYER_AUTOPLAY = booleanPreferencesKey("behavior_player_autoplay")
    val BEHAVIOR_SLEEP_TIMER_MINUTES = intPreferencesKey("behavior_sleep_timer_minutes")
    val BEHAVIOR_SLEEP_TIMER_END_OF_EPISODE =
        booleanPreferencesKey("behavior_sleep_timer_end_of_episode")
    val BEHAVIOR_AUTO_SLEEP_TIMER = booleanPreferencesKey("behavior_auto_sleep_timer")
    val BEHAVIOR_AUTO_SLEEP_TIMER_START = intPreferencesKey("behavior_auto_sleep_timer_start")
    val BEHAVIOR_AUTO_SLEEP_TIMER_END = intPreferencesKey("behavior_auto_sleep_timer_end")
    val BEHAVIOR_EPISODE_LIST_ORDER_BY =stringPreferencesKey("behavior_episode_list_order_by")
    val BEHAVIOR_EPISODE_LIST_ORDER = stringPreferencesKey("behavior_episode_list_order")
    val BEHAVIOR_EPISODE_LIST_FILTER = stringSetPreferencesKey("behavior_episode_list_filter")
    val BEHAVIOR_EPISODE_LIST_FILTER_NOT =
        stringSetPreferencesKey("behavior_episode_list_filter_not")
    val BEHAVIOR_DISCOVER_COUNTRY_CODE =
        stringPreferencesKey("behavior_discover_country_code")
    val BEHAVIOR_PLAYER_SEEK_BACK_INCREMENT =
        longPreferencesKey("behavior_player_seek_back_increment")
    val BEHAVIOR_PLAYER_SEEK_FORWARD_INCREMENT =
        longPreferencesKey("behavior_player_seek_forward_increment")
    val BEHAVIOR_UPDATE_PODCASTS_IN_ROAMING =
        booleanPreferencesKey("behavior_update_podcasts_in_roaming")
    val BEHAVIOR_UPDATE_PODCASTS_INTERVAL_MINUTES =
        intPreferencesKey("behavior_update_podcasts_interval_minutes")
    val BEHAVIOR_DOWNLOAD_METERED = booleanPreferencesKey("behavior_download_metered")
    val BEHAVIOR_DOWNLOAD_IN_ROAMING = booleanPreferencesKey("behavior_download_in_roaming")
    val BEHAVIOR_AUTO_DOWNLOADS_APPLY_SETTINGS =
        booleanPreferencesKey("behavior_auto_downloads_apply_settings")
    val BEHAVIOR_DELETE_PLAYED_DOWNLOADS = booleanPreferencesKey("behavior_delete_played_downloads")
    val BEHAVIOR_DELETE_DOWNLOADS_AFTER_SECONDS =
        intPreferencesKey("behavior_delete_downloads_after_seconds")

    val SYNC_ENABLE = booleanPreferencesKey("sync_enable")
    val SYNC_TYPE = stringPreferencesKey("sync_type")
    val SYNC_BASE_URL = stringPreferencesKey("sync_base_url")
    val SYNC_DEVICE_CAPTION = stringPreferencesKey("sync_device_caption")
    val SYNC_DEVICE_ID = stringPreferencesKey("sync_device_id")
    val SYNC_USERNAME = stringPreferencesKey("sync_username")
    val SYNC_PASSWORD = stringPreferencesKey("sync_password")
    val SYNC_AUTH = stringPreferencesKey("sync_auth")
    val SYNC_TIMESTAMP_SUBSCRIPTIONS = longPreferencesKey("sync_timestamp_subscriptions")
    val SYNC_TIMESTAMP_EPISODE_ACTIONS = longPreferencesKey("sync_timestamp_episode_actions")

    val PRIVACY_DISABLE_APPLE_PODCASTS_API =
        booleanPreferencesKey("privacy_disable_apple_podcasts_api")

    val DEBUG_ENABLE_UPDATE_NOTIFICATION = booleanPreferencesKey("debug_enable_update_notification")
    val DEBUG_ENABLE_NIGHTLY_NOTIFICATION =
        booleanPreferencesKey("debug_enable_nightly_notification")
}

class SettingsRepository(val context: Context) {

    val dataStore = context.dataStore

    val appearance = Appearance()
    val behavior = Behavior()
    val sync = Sync()
    val privacy = Privacy()
    val debug = Debug()

    inner class Appearance {
        val enableArtworkColors: Flow<Boolean> = dataStore.data
            .map { preferences ->
                preferences[SettingsKeys.APPEARANCE_ENABLE_ARTWORK_COLORS] ?: true
            }

        suspend fun setEnableArtworkColors(enable: Boolean) = dataStore.edit { preferences ->
            preferences[SettingsKeys.APPEARANCE_ENABLE_ARTWORK_COLORS] = enable
        }

        val enableDynamicColors: Flow<Boolean> = dataStore.data
            .map { preferences ->
                preferences[SettingsKeys.APPEARANCE_ENABLE_DYNAMIC_COLORS] ?: true
            }

        suspend fun setEnableDynamicColors(enable: Boolean) = dataStore.edit { preferences ->
            preferences[SettingsKeys.APPEARANCE_ENABLE_DYNAMIC_COLORS] = enable
        }

        val useAlternativeBranding: Flow<Boolean> = dataStore.data
            .map { preferences ->
                preferences[SettingsKeys.APPEARANCE_USE_ALTERNATIVE_BRANDING] ?: false
            }

        suspend fun setUseAlternativeBranding(context: Context, enable: Boolean): Preferences {
            val default = ComponentName(context.packageName, "${context.packageName}.Default")
            val alias = ComponentName(context.packageName, "${context.packageName}.Alias")

            context.packageManager.setComponentEnabledSetting(
                if(enable) alias else default,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            )

            context.packageManager.setComponentEnabledSetting(
                if(enable) default else alias,
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            )

            return dataStore.edit { preferences ->
                preferences[SettingsKeys.APPEARANCE_USE_ALTERNATIVE_BRANDING] = enable
            }
        }
    }

    inner class Behavior {
        val playerPlaybackSpeed: Flow<Float> = dataStore.data
            .map { preferences ->
                preferences[SettingsKeys.BEHAVIOR_PLAYER_PLAYBACK_SPEED] ?: 1f
            }

        suspend fun setPlayerPlaybackSpeed(speed: Float) = dataStore.edit { preferences ->
            preferences[SettingsKeys.BEHAVIOR_PLAYER_PLAYBACK_SPEED] = speed
        }

        // home library: raw enum names, parsed by LibraryViewModel
        val libraryView: Flow<String?> = dataStore.data.map { it[SettingsKeys.BEHAVIOR_LIBRARY_VIEW] }
        val libraryOrderBy: Flow<String?> = dataStore.data.map { it[SettingsKeys.BEHAVIOR_LIBRARY_ORDER_BY] }
        val libraryOrder: Flow<String?> = dataStore.data.map { it[SettingsKeys.BEHAVIOR_LIBRARY_ORDER] }

        suspend fun setLibrary(view: String, orderBy: String, order: String) =
            dataStore.edit { preferences ->
                preferences[SettingsKeys.BEHAVIOR_LIBRARY_VIEW] = view
                preferences[SettingsKeys.BEHAVIOR_LIBRARY_ORDER_BY] = orderBy
                preferences[SettingsKeys.BEHAVIOR_LIBRARY_ORDER] = order
            }

        val playerAutoplay: Flow<Boolean> = dataStore.data.map { preferences ->
            preferences[SettingsKeys.BEHAVIOR_PLAYER_AUTOPLAY] ?: true
        }

        suspend fun setPlayerAutoplay(enable: Boolean) = dataStore.edit { preferences ->
            preferences[SettingsKeys.BEHAVIOR_PLAYER_AUTOPLAY] = enable
        }

        // default sleep timer, also used by the automatic sleep timer
        val sleepTimerMinutes: Flow<Int> = dataStore.data.map {
            it[SettingsKeys.BEHAVIOR_SLEEP_TIMER_MINUTES] ?: 30
        }
        val sleepTimerEndOfEpisode: Flow<Boolean> = dataStore.data.map {
            it[SettingsKeys.BEHAVIOR_SLEEP_TIMER_END_OF_EPISODE] ?: false
        }

        suspend fun setSleepTimer(minutes: Int, endOfEpisode: Boolean) = dataStore.edit {
            it[SettingsKeys.BEHAVIOR_SLEEP_TIMER_MINUTES] = minutes
            it[SettingsKeys.BEHAVIOR_SLEEP_TIMER_END_OF_EPISODE] = endOfEpisode
        }

        val autoSleepTimer: Flow<Boolean> = dataStore.data.map {
            it[SettingsKeys.BEHAVIOR_AUTO_SLEEP_TIMER] ?: false
        }

        suspend fun setAutoSleepTimer(enable: Boolean) = dataStore.edit {
            it[SettingsKeys.BEHAVIOR_AUTO_SLEEP_TIMER] = enable
        }

        // minutes of the day
        val autoSleepTimerStart: Flow<Int> = dataStore.data.map {
            it[SettingsKeys.BEHAVIOR_AUTO_SLEEP_TIMER_START] ?: (22 * 60)
        }
        val autoSleepTimerEnd: Flow<Int> = dataStore.data.map {
            it[SettingsKeys.BEHAVIOR_AUTO_SLEEP_TIMER_END] ?: (6 * 60)
        }

        suspend fun setAutoSleepTimerStart(minuteOfDay: Int) = dataStore.edit {
            it[SettingsKeys.BEHAVIOR_AUTO_SLEEP_TIMER_START] = minuteOfDay
        }

        suspend fun setAutoSleepTimerEnd(minuteOfDay: Int) = dataStore.edit {
            it[SettingsKeys.BEHAVIOR_AUTO_SLEEP_TIMER_END] = minuteOfDay
        }

        val episodeListOrderBy: Flow<PodcastEpisodesOrderBy> =dataStore.data.map { preferences ->
            PodcastEpisodesOrderBy.entries.find { it.name == preferences[SettingsKeys.BEHAVIOR_EPISODE_LIST_ORDER_BY] }
                ?: PodcastEpisodesOrderBy.DATE
        }

        val episodeListOrder: Flow<PodcastEpisodesOrder> = dataStore.data.map { preferences ->
            PodcastEpisodesOrder.entries.find { it.name == preferences[SettingsKeys.BEHAVIOR_EPISODE_LIST_ORDER] }
                ?: PodcastEpisodesOrder.DESCENDING
        }

        val episodeListFilter: Flow<Set<PodcastEpisodesFilter>> = dataStore.data.map { preferences ->
            val names = preferences[SettingsKeys.BEHAVIOR_EPISODE_LIST_FILTER] ?: emptySet()
            PodcastEpisodesFilter.entries.filter { it.name in names }.toSet()
        }

        val episodeListFilterNot: Flow<Set<PodcastEpisodesFilter>> = dataStore.data.map { preferences ->
            val names = preferences[SettingsKeys.BEHAVIOR_EPISODE_LIST_FILTER_NOT] ?: emptySet()
            PodcastEpisodesFilter.entries.filter { it.name in names }.toSet()
        }

        suspend fun setEpisodeList(
            orderBy: PodcastEpisodesOrderBy,
            order: PodcastEpisodesOrder,
            filter: Set<PodcastEpisodesFilter>,
            filterNot: Set<PodcastEpisodesFilter>
        ) = dataStore.edit { preferences ->
            preferences[SettingsKeys.BEHAVIOR_EPISODE_LIST_ORDER_BY] = orderBy.name
            preferences[SettingsKeys.BEHAVIOR_EPISODE_LIST_ORDER] = order.name
            preferences[SettingsKeys.BEHAVIOR_EPISODE_LIST_FILTER] = filter.map { it.name }.toSet()
            preferences[SettingsKeys.BEHAVIOR_EPISODE_LIST_FILTER_NOT] = filterNot.map { it.name }.toSet()
        }

        fun getDiscoverCountryCode(default: String): Flow<String> {
            return dataStore.data.map { preferences ->
                preferences[SettingsKeys.BEHAVIOR_DISCOVER_COUNTRY_CODE]
                    ?: default
            }
        }

        suspend fun setDiscoverCountryCode(cc: String) = dataStore.edit { preferences ->
            preferences[SettingsKeys.BEHAVIOR_DISCOVER_COUNTRY_CODE] = cc
        }

        val playerSeekBackIncrement: Flow<Long> = dataStore.data
            .map { preferences ->
                preferences[SettingsKeys.BEHAVIOR_PLAYER_SEEK_BACK_INCREMENT] ?: 10000
            }

        suspend fun setPlayerSeekBackIncrement(increment: Long) = dataStore.edit { preferences ->
            preferences[SettingsKeys.BEHAVIOR_PLAYER_SEEK_BACK_INCREMENT] = increment
        }

        val playerSeekForwardIncrement: Flow<Long> = dataStore.data
            .map { preferences ->
                preferences[SettingsKeys.BEHAVIOR_PLAYER_SEEK_FORWARD_INCREMENT] ?: 10000
            }

        suspend fun setPlayerSeekForwardIncrement(increment: Long) = dataStore.edit { preferences ->
            preferences[SettingsKeys.BEHAVIOR_PLAYER_SEEK_FORWARD_INCREMENT] = increment
        }

        val updatePodcastsInRoaming: Flow<Boolean> = dataStore.data
            .map { preferences ->
                preferences[SettingsKeys.BEHAVIOR_UPDATE_PODCASTS_IN_ROAMING] ?: false
            }

        suspend fun setUpdatePodcastsInRoaming(enable: Boolean) = dataStore.edit { preferences ->
            preferences[SettingsKeys.BEHAVIOR_UPDATE_PODCASTS_IN_ROAMING] = enable
        }

        val updatePodcastsIntervalMinutes: Flow<Int> = dataStore.data
            .map { preferences ->
                preferences[SettingsKeys.BEHAVIOR_UPDATE_PODCASTS_INTERVAL_MINUTES] ?: 60
            }

        suspend fun setUpdatePodcastsIntervalMinutes(minutes: Int) = dataStore.edit { preferences ->
            preferences[SettingsKeys.BEHAVIOR_UPDATE_PODCASTS_INTERVAL_MINUTES] = minutes
        }

        val downloadMetered: Flow<Boolean> = dataStore.data
            .map { preferences -> preferences[SettingsKeys.BEHAVIOR_DOWNLOAD_METERED] ?: false }

        suspend fun setDownloadMetered(enable: Boolean) = dataStore.edit { preferences ->
            preferences[SettingsKeys.BEHAVIOR_DOWNLOAD_METERED] = enable
        }

        val downloadInRoaming: Flow<Boolean> = dataStore.data
            .map { preferences -> preferences[SettingsKeys.BEHAVIOR_DOWNLOAD_IN_ROAMING] ?: false }

        suspend fun setDownloadInRoaming(enable: Boolean) = dataStore.edit { preferences ->
            preferences[SettingsKeys.BEHAVIOR_DOWNLOAD_IN_ROAMING] = enable
        }

        val applySettingsForAutoDownloads: Flow<Boolean> = dataStore.data
            .map { preferences ->
                preferences[SettingsKeys.BEHAVIOR_AUTO_DOWNLOADS_APPLY_SETTINGS] ?: false
            }

        suspend fun setApplySettingsForAutoDownloads(enable: Boolean) =
            dataStore.edit { preferences ->
                preferences[SettingsKeys.BEHAVIOR_AUTO_DOWNLOADS_APPLY_SETTINGS] = enable
            }

        val deletePlayedDownloads: Flow<Boolean> = dataStore.data
            .map { preferences ->
                preferences[SettingsKeys.BEHAVIOR_DELETE_PLAYED_DOWNLOADS] ?: false
            }

        suspend fun setDeletePlayedDownloads(enabled: Boolean) = dataStore.edit { preferences ->
            preferences[SettingsKeys.BEHAVIOR_DELETE_PLAYED_DOWNLOADS] = enabled
        }

        val deleteDownloadsAfterSeconds: Flow<Int> = dataStore.data
            .map { preferences ->
                preferences[SettingsKeys.BEHAVIOR_DELETE_DOWNLOADS_AFTER_SECONDS] ?: -1
            }

        suspend fun setDeleteDownloadsAfterSeconds(seconds: Int) = dataStore.edit { preferences ->
            preferences[SettingsKeys.BEHAVIOR_DELETE_DOWNLOADS_AFTER_SECONDS] = seconds
        }
    }

    inner class Sync {
        val enable: Flow<Boolean> = dataStore.data.map { preferences ->
            preferences[SettingsKeys.SYNC_ENABLE] ?: false
        }

        suspend fun setEnable(enable: Boolean) = dataStore.edit { preferences ->
            preferences[SettingsKeys.SYNC_ENABLE] = enable
        }

        val type: Flow<String> = dataStore.data.map { preferences ->
            preferences[SettingsKeys.SYNC_TYPE] ?: "gpodder"
        }

        suspend fun setType(type: String) = dataStore.edit { preferences ->
            preferences[SettingsKeys.SYNC_TYPE] = type
        }

        val baseUrl: Flow<String> = dataStore.data.map { preferences ->
            preferences[SettingsKeys.SYNC_BASE_URL] ?: "https://gpodder.net"
        }

        suspend fun setBaseUrl(baseUrl: String) = dataStore.edit { preferences ->
            preferences[SettingsKeys.SYNC_BASE_URL] = baseUrl
        }

        val deviceId: Flow<String> = dataStore.data.map { preferences ->
            preferences[SettingsKeys.SYNC_DEVICE_ID] ?: ""
        }

        suspend fun setDeviceId(deviceId: String) = dataStore.edit { preferences ->
            preferences[SettingsKeys.SYNC_DEVICE_ID] = deviceId
        }

        val deviceCaption: Flow<String> = dataStore.data.map { preferences ->
            preferences[SettingsKeys.SYNC_DEVICE_CAPTION] ?: ""
        }

        suspend fun setDeviceCaption(deviceCaption: String) = dataStore.edit { preferences ->
            preferences[SettingsKeys.SYNC_DEVICE_CAPTION] = deviceCaption
        }

        val username: Flow<String> = dataStore.data.map { preferences ->
            preferences[SettingsKeys.SYNC_USERNAME] ?: ""
        }

        suspend fun setUsername(username: String) = dataStore.edit { preferences ->
            preferences[SettingsKeys.SYNC_USERNAME] = username
        }

        val password: Flow<String> = dataStore.data.map { preferences ->
            preferences[SettingsKeys.SYNC_PASSWORD] ?: ""
        }

        suspend fun setPassword(password: String) = dataStore.edit { preferences ->
            preferences[SettingsKeys.SYNC_PASSWORD] = password
        }

        val auth: Flow<String> = dataStore.data.map { preferences ->
            preferences[SettingsKeys.SYNC_AUTH] ?: ""
        }

        suspend fun setAuth(auth: String) = dataStore.edit { preferences ->
            preferences[SettingsKeys.SYNC_AUTH] = auth
        }

        val timestampSubscriptions: Flow<Long> = dataStore.data.map { preferences ->
            preferences[SettingsKeys.SYNC_TIMESTAMP_SUBSCRIPTIONS] ?: 0L
        }

        suspend fun setTimestampSubscriptions(timestamp: Long) = dataStore.edit { preferences ->
            preferences[SettingsKeys.SYNC_TIMESTAMP_SUBSCRIPTIONS] = timestamp
        }

        val timestampEpisodeActions: Flow<Long> = dataStore.data.map { preferences ->
            preferences[SettingsKeys.SYNC_TIMESTAMP_EPISODE_ACTIONS] ?: 0L
        }

        suspend fun setTimestampEpisodeActions(timestamp: Long) = dataStore.edit { preferences ->
            preferences[SettingsKeys.SYNC_TIMESTAMP_EPISODE_ACTIONS] = timestamp
        }
    }

    inner class Privacy {
        val disableApplePodcastsApi: Flow<Boolean> = dataStore.data
            .map { preferences ->
                preferences[SettingsKeys.PRIVACY_DISABLE_APPLE_PODCASTS_API] ?: false
            }

        suspend fun setDisableApplePodcastsApi(disable: Boolean) = dataStore.edit { preferences ->
            preferences[SettingsKeys.PRIVACY_DISABLE_APPLE_PODCASTS_API] = disable
        }
    }

    inner class Debug {
        val enableUpdateNotification: Flow<Boolean> = dataStore.data
            .map { preferences ->
                preferences[SettingsKeys.DEBUG_ENABLE_UPDATE_NOTIFICATION] ?: false
            }

        suspend fun setEnableUpdateNotification(enable: Boolean) = dataStore.edit { preferences ->
            preferences[SettingsKeys.DEBUG_ENABLE_UPDATE_NOTIFICATION] = enable
        }

        val enableNightlyNotification: Flow<Boolean> = dataStore.data
            .map { preferences ->
                preferences[SettingsKeys.DEBUG_ENABLE_NIGHTLY_NOTIFICATION] ?: false
            }

        suspend fun setEnableNightlyNotification(enable: Boolean) = dataStore.edit { preferences ->
            preferences[SettingsKeys.DEBUG_ENABLE_NIGHTLY_NOTIFICATION] = enable
        }
    }
}