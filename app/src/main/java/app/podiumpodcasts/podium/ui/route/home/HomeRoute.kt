package app.podiumpodcasts.podium.ui.route.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Podcasts
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import app.podiumpodcasts.podium.R
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.ui.platform.LocalContext
import androidx.paging.compose.itemKey
import app.podiumpodcasts.podium.api.db.dao.PodcastEpisodesOrderBy
import app.podiumpodcasts.podium.api.db.model.PodcastEpisodeBundle
import app.podiumpodcasts.podium.api.db.model.PodcastEpisodeDownloadState
import app.podiumpodcasts.podium.ui.component.model.podcast.PodcastSearchFilterOrderBar
import app.podiumpodcasts.podium.ui.dialog.bottomsheet.podcast.LibraryViewBottomSheet
import app.podiumpodcasts.podium.ui.formatFileSize
import app.podiumpodcasts.podium.ui.formatPubDate
import app.podiumpodcasts.podium.ui.vm.home.LibraryView
import app.podiumpodcasts.podium.ui.vm.home.LibraryViewModel
import app.podiumpodcasts.podium.api.db.model.PodcastEpisodeModel
import app.podiumpodcasts.podium.api.db.model.ListItemModelBundle
import app.podiumpodcasts.podium.api.db.model.SystemLists
import app.podiumpodcasts.podium.ui.theme.Typography
import app.podiumpodcasts.podium.ui.vm.list.ListViewModel
import app.podiumpodcasts.podium.ui.component.layout.InfoLayout
import app.podiumpodcasts.podium.ui.component.layout.Section
import app.podiumpodcasts.podium.ui.component.layout.SectionCarousel
import app.podiumpodcasts.podium.ui.component.media.FloatingMediaPlayerSpacer
import app.podiumpodcasts.podium.ui.component.model.PodcastCard
import app.podiumpodcasts.podium.ui.component.model.SubscriptionCard
import app.podiumpodcasts.podium.ui.component.model.episode.PodcastEpisodeListItem
import app.podiumpodcasts.podium.ui.helper.LocalDatabase
import app.podiumpodcasts.podium.ui.helper.LocalSettingsRepository
import app.podiumpodcasts.podium.ui.helper.PagerScaffold
import app.podiumpodcasts.podium.ui.vm.home.ContinuePlayingViewModel
import app.podiumpodcasts.podium.ui.vm.home.NewEpisodesViewModel
import app.podiumpodcasts.podium.ui.vm.home.SubscriptionsViewModel

@OptIn(
    ExperimentalMaterial3Api::class, ExperimentalMaterial3AdaptiveApi::class,
    ExperimentalMaterial3ExpressiveApi::class
)
@Composable
fun HomeRoute(
    onSettings: () -> Unit,

    onClickContinuePlaying: () -> Unit,
    onClickNewEpisodes: () -> Unit,
    onClickList: (listId: Int) -> Unit,

    onClickAddPodcast: () -> Unit,

    onClickDiscover: () -> Unit,

    onClickPodcast: (origin: String) -> Unit,
    onClickEpisode: (episode: PodcastEpisodeModel) -> Unit
) {
    val db = LocalDatabase.current

    val settingsRepository = LocalSettingsRepository.current

    val useAlternativeBranding = settingsRepository.appearance.useAlternativeBranding
        .collectAsState(false)

    val subscriptionsVm = viewModel { SubscriptionsViewModel(db) }
    val continuePlayingVm = viewModel { ContinuePlayingViewModel(db) }
    val newEpisodesVm = viewModel { NewEpisodesViewModel(db) }
    val favoritesVm = viewModel(key = "HOME_FAVORITES") { ListViewModel(db, SystemLists.FAVORITES.id) }
    val hearLaterVm = viewModel(key = "HOME_HEAR_LATER") { ListViewModel(db, SystemLists.HEAR_LATER.id) }
    val libraryVm = viewModel { LibraryViewModel(db, settingsRepository) }

    val disableApplePodcastsApi = settingsRepository.privacy.disableApplePodcastsApi
        .collectAsState(false)

    val subscriptionsPager = subscriptionsVm.subscriptions.collectAsLazyPagingItems()
    val continuePlayingPager = continuePlayingVm.continuePlaying.collectAsLazyPagingItems()
    val newEpisodesPager = newEpisodesVm.newEpisodes.collectAsLazyPagingItems()
    val favoritesPager = favoritesVm.items.collectAsLazyPagingItems()
    val hearLaterPager = hearLaterVm.items.collectAsLazyPagingItems()

    val librarySubscriptions = libraryVm.subscriptions.collectAsLazyPagingItems()
    val libraryFavorites = libraryVm.favorites.collectAsLazyPagingItems()
    val libraryHistory = libraryVm.history.collectAsLazyPagingItems()
    val libraryDownloads = libraryVm.downloads.collectAsLazyPagingItems()

    val loaded = remember { mutableStateOf(false) }
    LaunchedEffect(
        subscriptionsPager.loadState.isIdle,
        continuePlayingPager.loadState.isIdle,
        newEpisodesPager.loadState.isIdle,
        favoritesPager.loadState.isIdle,
        hearLaterPager.loadState.isIdle
    ) {
        if(!subscriptionsPager.loadState.isIdle) return@LaunchedEffect
        if(!continuePlayingPager.loadState.isIdle) return@LaunchedEffect
        if(!newEpisodesPager.loadState.isIdle) return@LaunchedEffect
        if(!favoritesPager.loadState.isIdle) return@LaunchedEffect
        if(!hearLaterPager.loadState.isIdle) return@LaunchedEffect
        loaded.value = true
    }

    val listState = rememberLazyListState()

    BoxWithConstraints {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ) { inset ->
            Box(
                Modifier.fillMaxSize()
            ) {
                PagerScaffold(
                    subscriptionsPager,
                    continuePlayingPager,
                    newEpisodesPager,
                    favoritesPager,
                    hearLaterPager,
                    isEmpty = {
                        InfoLayout(
                            modifier = Modifier.padding(inset),
                            icon = Icons.Rounded.Podcasts,
                            title = {
                                stringResource(R.string.route_home_empty_title)
                            },
                            content = {
                                Text(
                                    text = stringResource(R.string.route_home_empty_text),
                                    textAlign = TextAlign.Center
                                )

                                Spacer(Modifier.height(32.dp))

                                Button(
                                    onClick = {
                                        if(disableApplePodcastsApi.value) onClickAddPodcast() else onClickDiscover()
                                    }
                                ) {
                                    Icon(
                                        if(disableApplePodcastsApi.value) Icons.Rounded.Add else Icons.Rounded.Explore,
                                        contentDescription = null,
                                        modifier = Modifier.size(ButtonDefaults.IconSize),
                                    )

                                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))

                                    Text(
                                        stringResource(
                                            if(disableApplePodcastsApi.value) R.string.common_action_add
                                            else R.string.route_discover
                                        )
                                    )
                                }
                            }
                        )
                    }
                ) {
                    Box(
                        Modifier.fillMaxSize()
                    ) {
                        if(loaded.value) LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            state = listState,
                            contentPadding = inset
                        ) {
                            item(
                                key = "HEADER"
                            ) {
                                Row(
                                    Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        modifier = Modifier.weight(1f),
                                        text = when(useAlternativeBranding.value) {
                                            false -> stringResource(R.string.app_name)
                                            true -> stringResource(R.string.app_name_alternative)
                                        },
                                        style = Typography.headlineSmall
                                    )

                                    // no extra spacing: the buttons' touch-target padding is gap enough
                                    Row {
                                        // Discover is unavailable without the Apple Podcasts API, so fall back to adding by URL
                                        if(disableApplePodcastsApi.value)
                                            HeaderButton(Icons.Rounded.Add, stringResource(R.string.common_action_add), onClickAddPodcast)
                                        else
                                            HeaderButton(Icons.Rounded.Explore, stringResource(R.string.route_discover), onClickDiscover)
                                        HeaderButton(Icons.Rounded.Settings, stringResource(R.string.route_settings), onSettings)
                                    }
                                }
                            }

                            if(continuePlayingPager.itemCount > 0) item(
                                key = "CONTINUE_PLAYING"
                            ) {
                                Section(
                                    modifier = Modifier.animateItem(),
                                    title = stringResource(R.string.route_continue_playing),
                                    badge = {
                                        Badge {
                                            Text(
                                                text = continuePlayingPager.itemCount.toString()
                                            )
                                        }
                                    },
                                    onClickExpand = { onClickContinuePlaying() }
                                ) {
                                    val backgroundColor = MaterialTheme.colorScheme.surfaceContainer

                                    val count = continuePlayingPager.itemCount.coerceAtMost(2)

                                    Column(
                                        Modifier
                                            .padding(start = 16.dp, end = 16.dp)
                                            .drawWithContent {
                                                drawContent()

                                                if(continuePlayingPager.itemCount > 2) drawRect(
                                                    Brush.verticalGradient(
                                                        listOf(
                                                            Color.Transparent,
                                                            backgroundColor
                                                        )
                                                    )
                                                )
                                            },
                                        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
                                    ) {
                                        repeat(count) {
                                            val item = continuePlayingPager[it] ?: return@repeat

                                            PodcastEpisodeListItem(
                                                bundle = item.toPodcastEpisodeBundle(),

                                                descriptionText = item.episode.podcastTitle,

                                                index = it,
                                                count = count,

                                                colors = ListItemDefaults.segmentedColors(
                                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                                ),

                                                onClick = {
                                                    onClickEpisode(item.episode)
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            if(newEpisodesPager.itemCount > 0) item(
                                key = "NEW_EPISODES"
                            ) {
                                Section(
                                    modifier = Modifier.animateItem(),
                                    title = stringResource(R.string.route_new_episodes),
                                    badge = {
                                        Badge {
                                            Text(
                                                text = newEpisodesPager.itemCount.toString()
                                            )
                                        }
                                    },
                                    onClickExpand = { onClickNewEpisodes() }
                                ) {
                                    val backgroundColor = MaterialTheme.colorScheme.surfaceContainer

                                    val count = newEpisodesPager.itemCount.coerceAtMost(2)

                                    Column(
                                        Modifier
                                            .padding(start = 16.dp, end = 16.dp)
                                            .drawWithContent {
                                                drawContent()

                                                if(newEpisodesPager.itemCount > 2) drawRect(
                                                    Brush.verticalGradient(
                                                        listOf(
                                                            Color.Transparent,
                                                            backgroundColor
                                                        )
                                                    )
                                                )
                                            },
                                        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
                                    ) {
                                        repeat(count) {
                                            val item = newEpisodesPager[it] ?: return@repeat

                                            PodcastEpisodeListItem(
                                                bundle = item,

                                                descriptionText = item.episode.podcastTitle,

                                                index = it,
                                                count = count,

                                                colors = ListItemDefaults.segmentedColors(
                                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                                ),

                                                onClick = {
                                                    onClickEpisode(item.episode)
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            if(hearLaterPager.itemCount > 0) item(
                                key = "HEAR_LATER"
                            ) {
                                ListCarousel(
                                    modifier = Modifier.animateItem(),
                                    title = stringResource(R.string.system_lists_hear_later_label),
                                    pager = hearLaterPager,
                                    onClickExpand = { onClickList(SystemLists.HEAR_LATER.id) },
                                    onClickPodcast = onClickPodcast,
                                    onClickEpisode = onClickEpisode
                                )
                            }

                            item(
                                key = "LIBRARY_BAR"
                            ) {
                                PodcastSearchFilterOrderBar(
                                    modifier = Modifier
                                        .animateItem()
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    state = libraryVm.state,
                                    orderByOptions = listOfNotNull(
                                        PodcastEpisodesOrderBy.DATE,
                                        PodcastEpisodesOrderBy.TITLE,
                                        PodcastEpisodesOrderBy.LAST_PLAYED.takeIf { libraryVm.view.value == LibraryView.ALL }
                                    ),
                                    filterActive = libraryVm.view.value != LibraryView.ALL,
                                    filterSheet = { onDismiss ->
                                        LibraryViewBottomSheet(view = libraryVm.view, onDismiss = onDismiss)
                                    }
                                )
                            }

                            when(libraryVm.view.value) {
                                LibraryView.ALL -> item(
                                    key = "LIBRARY_ALL"
                                ) {
                                    LibraryGrid(Modifier.animateItem(), librarySubscriptions.itemCount) { index ->
                                        librarySubscriptions[index]?.let { bundle ->
                                            SubscriptionCard(
                                                bundle = bundle,
                                                onClick = { onClickPodcast(bundle.podcast.origin) }
                                            )
                                        }
                                    }
                                }

                                LibraryView.FAVORITES -> item(
                                    key = "LIBRARY_FAVORITES"
                                ) {
                                    LibraryGrid(Modifier.animateItem(), libraryFavorites.itemCount) { index ->
                                        libraryFavorites[index]?.let { item ->
                                            // lists can hold episodes and podcasts
                                            item.episode?.let { episode ->
                                                PodcastCard(
                                                    imageUrl = episode.imageUrl,
                                                    title = episode.title,
                                                    subtitle = episode.podcastTitle,
                                                    onClick = { onClickEpisode(episode) }
                                                )
                                            } ?: item.podcast?.let { podcast ->
                                                PodcastCard(
                                                    podcast = podcast,
                                                    onClick = { onClickPodcast(podcast.origin) }
                                                )
                                            }
                                        }
                                    }
                                }

                                LibraryView.HISTORY -> items(
                                    count = libraryHistory.itemCount,
                                    key = libraryHistory.itemKey { "LIBRARY_HISTORY:${it.history.id}" }
                                ) {
                                    val element = libraryHistory[it] ?: return@items

                                    PodcastEpisodeListItem(
                                        modifier = Modifier
                                            .animateItem()
                                            .padding(horizontal = 16.dp)
                                            .padding(bottom = ListItemDefaults.SegmentedGap),
                                        bundle = PodcastEpisodeBundle(
                                            episode = element.episode,
                                            playState = element.playState,
                                            download = element.download
                                        ),
                                        overlineText = formatPubDate(
                                            LocalContext.current,
                                            element.history.timestamp / 1000L
                                        ),
                                        descriptionText = element.episode.podcastTitle,
                                        index = it,
                                        count = libraryHistory.itemCount,
                                        colors = ListItemDefaults.segmentedColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                        ),
                                        onClick = { onClickEpisode(element.episode) }
                                    )
                                }

                                LibraryView.DOWNLOADS -> items(
                                    count = libraryDownloads.itemCount,
                                    key = libraryDownloads.itemKey { "LIBRARY_DOWNLOADS:${it.episode.id}" }
                                ) {
                                    val bundle = libraryDownloads[it] ?: return@items

                                    PodcastEpisodeListItem(
                                        modifier = Modifier
                                            .animateItem()
                                            .padding(horizontal = 16.dp)
                                            .padding(bottom = ListItemDefaults.SegmentedGap),
                                        bundle = PodcastEpisodeBundle(
                                            episode = bundle.episode,
                                            playState = bundle.playState,
                                            download = bundle.download
                                        ),
                                        descriptionText = bundle.episode.podcastTitle,
                                        trailingContent = {
                                            if(bundle.download.state != PodcastEpisodeDownloadState.NOT_DOWNLOADED.value) Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.secondary,
                                                contentColor = MaterialTheme.colorScheme.onSecondary
                                            ) {
                                                Text(
                                                    modifier = Modifier.padding(8.dp),
                                                    text = formatFileSize(
                                                        when(bundle.download.state) {
                                                            PodcastEpisodeDownloadState.DOWNLOADING.value -> bundle.download.progress
                                                            else -> bundle.download.size
                                                        }
                                                    ),
                                                    style = Typography.bodyMedium
                                                )
                                            }
                                        },
                                        index = it,
                                        count = libraryDownloads.itemCount,
                                        colors = ListItemDefaults.segmentedColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                        ),
                                        onClick = { onClickEpisode(bundle.episode) }
                                    )
                                }
                            }

                            item {
                                FloatingMediaPlayerSpacer()
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HeaderButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    FilledIconButton(
        shapes = IconButtonDefaults.shapes(),
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        onClick = onClick
    ) {
        Icon(icon, contentDescription = contentDescription)
    }
}

@Composable
private fun LibraryGrid(
    modifier: Modifier,
    count: Int,
    content: @Composable (index: Int) -> Unit
) {
    BoxWithConstraints(
        modifier.padding(start = 8.dp, end = 8.dp)
    ) {
        // card is 96dp + 2 * 8dp padding
        val columns = (maxWidth / 112.dp).toInt().coerceAtLeast(1)

        Column {
            (0 until count).chunked(columns).forEach { row ->
                Row {
                    row.forEach { index ->
                        Box(Modifier.weight(1f)) { content(index) }
                    }

                    repeat(columns - row.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun ListCarousel(
    modifier: Modifier,
    title: String,
    pager: LazyPagingItems<ListItemModelBundle>,
    onClickExpand: () -> Unit,
    onClickPodcast: (origin: String) -> Unit,
    onClickEpisode: (episode: PodcastEpisodeModel) -> Unit
) {
    SectionCarousel(
        modifier = modifier,
        title = title,
        onClickExpand = onClickExpand
    ) {
        items(pager.itemCount) {
            val item = pager[it] ?: return@items

            // lists can hold episodes and podcasts
            item.episode?.let { episode ->
                PodcastCard(
                    imageUrl = episode.imageUrl,
                    title = episode.title,
                    subtitle = episode.podcastTitle,
                    onClick = { onClickEpisode(episode) }
                )
            } ?: item.podcast?.let { podcast ->
                PodcastCard(
                    podcast = podcast,
                    onClick = { onClickPodcast(podcast.origin) }
                )
            }
        }
    }
}
