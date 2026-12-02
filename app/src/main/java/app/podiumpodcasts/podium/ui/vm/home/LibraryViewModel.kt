package app.podiumpodcasts.podium.ui.vm.home

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.cachedIn
import app.podiumpodcasts.podium.SettingsRepository
import app.podiumpodcasts.podium.api.db.AppDatabase
import app.podiumpodcasts.podium.api.db.dao.PodcastEpisodesOrder
import app.podiumpodcasts.podium.api.db.dao.PodcastEpisodesOrderBy
import app.podiumpodcasts.podium.api.db.model.SystemLists
import app.podiumpodcasts.podium.ui.component.model.podcast.PodcastSearchFilterOrderBarState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

enum class LibraryView { ALL, FAVORITES, HISTORY, DOWNLOADS }

private data class LibraryQuery(
    val search: String,
    val byTitle: Boolean,
    val ascending: Boolean,
    val byLastPlayed: Boolean
)

class LibraryViewModel(
    val db: AppDatabase,
    val settingsRepository: SettingsRepository
) : ViewModel() {

    val state = PodcastSearchFilterOrderBarState()
    val view = mutableStateOf(LibraryView.ALL)

    init {
        val behavior = settingsRepository.behavior

        // persisted app-wide; read synchronously so the home screen doesn't flash the default view
        runBlocking {
            view.value = LibraryView.entries.find { it.name == behavior.libraryView.first() } ?: LibraryView.ALL
            state.orderBy.value = PodcastEpisodesOrderBy.entries
                .find { it.name == behavior.libraryOrderBy.first() } ?: PodcastEpisodesOrderBy.DATE
            state.order.value = PodcastEpisodesOrder.entries
                .find { it.name == behavior.libraryOrder.first() } ?: PodcastEpisodesOrder.DESCENDING
        }

        viewModelScope.launch {
            snapshotFlow { Triple(view.value, state.orderBy.value, state.order.value) }
                .distinctUntilChanged()
                .drop(1)
                .collect { (view, orderBy, order) ->
                    behavior.setLibrary(view.name, orderBy.name, order.name)
                }
        }
    }

    private val query = snapshotFlow {
        LibraryQuery(
            search = state.searchQuery.value,
            byTitle = state.orderBy.value == PodcastEpisodesOrderBy.TITLE,
            ascending = state.order.value == PodcastEpisodesOrder.ASCENDING,
            byLastPlayed = state.orderBy.value == PodcastEpisodesOrderBy.LAST_PLAYED
        )
    }.distinctUntilChanged()

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun <T : Any> pager(source: (LibraryQuery) -> PagingSource<Int, T>) =
        query.flatMapLatest { q -> Pager(PagingConfig(pageSize = 30)) { source(q) }.flow }
            .cachedIn(viewModelScope)

    val subscriptions = pager { db.podcastSubscriptions().search(it.search, it.byTitle, it.byLastPlayed, it.ascending) }
    val favorites = pager {
        db.listItems().search(SystemLists.FAVORITES.id, it.search, it.byTitle, it.ascending)
    }
    val history = pager { db.podcastHistory().search(it.search, it.byTitle, it.ascending) }
    val downloads = pager { db.podcastEpisodeDownloads().search(it.search, it.byTitle, it.ascending) }

}
