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
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Podcasts
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumExtendedFloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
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
import app.podiumpodcasts.podium.api.db.model.PodcastEpisodeModel
import app.podiumpodcasts.podium.api.db.model.ListItemModelBundle
import app.podiumpodcasts.podium.api.db.model.SystemLists
import app.podiumpodcasts.podium.ui.theme.Typography
import app.podiumpodcasts.podium.ui.vm.list.ListViewModel
import app.podiumpodcasts.podium.ui.component.layout.InfoLayout
import app.podiumpodcasts.podium.ui.component.layout.Section
import app.podiumpodcasts.podium.ui.component.layout.SectionCarousel
import app.podiumpodcasts.podium.ui.component.media.FloatingMediaPlayerBreakpoint
import app.podiumpodcasts.podium.ui.component.media.FloatingMediaPlayerSpacer
import app.podiumpodcasts.podium.ui.component.media.LocalFloatingMediaPlayerHeight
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
    onClickDownloads: () -> Unit,
    onClickHistory: () -> Unit,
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

    val disableApplePodcastsApi = settingsRepository.privacy.disableApplePodcastsApi
        .collectAsState(false)

    val subscriptionsPager = subscriptionsVm.subscriptions.collectAsLazyPagingItems()
    val continuePlayingPager = continuePlayingVm.continuePlaying.collectAsLazyPagingItems()
    val newEpisodesPager = newEpisodesVm.newEpisodes.collectAsLazyPagingItems()
    val favoritesPager = favoritesVm.items.collectAsLazyPagingItems()
    val hearLaterPager = hearLaterVm.items.collectAsLazyPagingItems()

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

    val expandedFab by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 } }

    BoxWithConstraints {
        Scaffold(
            floatingActionButton = {
                MediumExtendedFloatingActionButton(
                    modifier = Modifier.padding(
                        bottom = if(maxWidth <= FloatingMediaPlayerBreakpoint)
                            LocalFloatingMediaPlayerHeight.current
                        else
                            0.dp
                    ),
                    expanded = expandedFab,
                    // Discover is unavailable without the Apple Podcasts API, so fall back to adding by URL
                    text = {
                        Text(
                            stringResource(
                                if(disableApplePodcastsApi.value) R.string.common_action_add
                                else R.string.route_discover
                            )
                        )
                    },
                    icon = {
                        Icon(
                            if(disableApplePodcastsApi.value) Icons.Rounded.Add else Icons.Rounded.Explore,
                            contentDescription = null,
                            modifier = Modifier.size(FloatingActionButtonDefaults.MediumIconSize),
                        )
                    },
                    onClick = {
                        if(disableApplePodcastsApi.value) onClickAddPodcast() else onClickDiscover()
                    }
                )
            }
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

                                    HeaderButton(Icons.Rounded.History, stringResource(R.string.route_history), onClickHistory)
                                    HeaderButton(Icons.Rounded.Download, stringResource(R.string.route_downloads), onClickDownloads)
                                    HeaderButton(Icons.Rounded.Settings, stringResource(R.string.route_settings), onSettings)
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
                                    val backgroundColor = MaterialTheme.colorScheme.background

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
                                    val backgroundColor = MaterialTheme.colorScheme.background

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

                            if(favoritesPager.itemCount > 0) item(
                                key = "FAVORITES"
                            ) {
                                ListCarousel(
                                    modifier = Modifier.animateItem(),
                                    title = stringResource(R.string.system_lists_favorites_label),
                                    pager = favoritesPager,
                                    onClickExpand = { onClickList(SystemLists.FAVORITES.id) },
                                    onClickPodcast = onClickPodcast,
                                    onClickEpisode = onClickEpisode
                                )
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

                            if(subscriptionsPager.itemCount > 0) item(
                                key = "ALL_PODCASTS"
                            ) {
                                Section(
                                    modifier = Modifier.animateItem(),
                                    title = stringResource(R.string.route_all_podcasts),
                                    onClickExpand = null
                                ) {
                                    BoxWithConstraints(
                                        Modifier.padding(start = 8.dp, end = 8.dp)
                                    ) {
                                        // card is 96dp + 2 * 8dp padding
                                        val columns = (maxWidth / 112.dp).toInt().coerceAtLeast(1)

                                        Column {
                                            (0 until subscriptionsPager.itemCount).chunked(columns).forEach { row ->
                                                Row {
                                                    row.forEach { index ->
                                                        Box(Modifier.weight(1f)) {
                                                            subscriptionsPager[index]?.let { bundle ->
                                                                SubscriptionCard(
                                                                    bundle = bundle,
                                                                    onClick = {
                                                                        onClickPodcast(bundle.podcast.origin)
                                                                    }
                                                                )
                                                            }
                                                        }
                                                    }

                                                    repeat(columns - row.size) {
                                                        Spacer(Modifier.weight(1f))
                                                    }
                                                }
                                            }
                                        }
                                    }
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
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        onClick = onClick
    ) {
        Icon(icon, contentDescription = contentDescription)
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
