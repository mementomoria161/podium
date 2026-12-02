package app.podiumpodcasts.podium.ui.dialog.bottomsheet.podcast

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.podiumpodcasts.podium.R
import app.podiumpodcasts.podium.api.db.dao.PodcastEpisodesOrder
import app.podiumpodcasts.podium.api.db.dao.PodcastEpisodesOrderBy
import app.podiumpodcasts.podium.ui.component.model.podcast.PodcastSearchFilterOrderBarState
import kotlinx.coroutines.launch

private enum class OrderByItems(
    val icon: ImageVector,
    val label: Int,
    val orderBy: PodcastEpisodesOrderBy
) {
    DATE(
        icon = Icons.Rounded.AccessTime,
        label = R.string.orderby_date,
        orderBy = PodcastEpisodesOrderBy.DATE
    ),
    TITLE(
        icon = Icons.Rounded.SortByAlpha,
        label = R.string.orderby_title,
        orderBy = PodcastEpisodesOrderBy.TITLE
    ),
    DURATION(
        icon = Icons.Rounded.HourglassBottom,
        label = R.string.orderby_duration,
        orderBy = PodcastEpisodesOrderBy.DURATION
    ),
    LAST_PLAYED(
        icon = Icons.Rounded.History,
        label = R.string.orderby_last_played,
        orderBy = PodcastEpisodesOrderBy.LAST_PLAYED
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PodcastOrderBottomSheet(
    state: PodcastSearchFilterOrderBarState,
    orderByOptions: List<PodcastEpisodesOrderBy> = PodcastEpisodesOrderBy.entries - PodcastEpisodesOrderBy.LAST_PLAYED,
    onDismiss: () -> Unit
) {
    val items = OrderByItems.entries.filter { it.orderBy in orderByOptions }

    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState()

    ModalBottomSheet(
        sheetState = sheetState,
        onDismissRequest = {
            scope.launch {
                sheetState.hide()
                onDismiss()
            }
        }
    ) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
        ) {
            items(items.size) {
                val item = items[it]

                val isChecked = state.orderBy.value == item.orderBy

                SegmentedListItem(
                    checked = isChecked,
                    onCheckedChange = {
                        if(isChecked) {
                            state.order.value = when(state.order.value) {
                                PodcastEpisodesOrder.ASCENDING -> PodcastEpisodesOrder.DESCENDING
                                else -> PodcastEpisodesOrder.ASCENDING
                            }
                        } else {
                            state.orderBy.value = item.orderBy
                        }
                    },

                    shapes = ListItemDefaults.segmentedShapes(
                        index = it,
                        count = items.size
                    ),

                    leadingContent = {
                        Icon(item.icon, stringResource(item.label))
                    },
                    trailingContent = {
                        Box(
                            Modifier.height(40.dp)
                        )

                        AnimatedVisibility(
                            visible = isChecked,
                            enter = fadeIn() + scaleIn(),
                            exit = fadeOut() + scaleOut()
                        ) {
                            Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                                AnimatedContent(
                                    targetState = state.order.value
                                ) { order ->
                                    when(order) {
                                        PodcastEpisodesOrder.ASCENDING -> {
                                            Icon(
                                                Icons.Rounded.ArrowUpward,
                                                stringResource(R.string.common_ascending)
                                            )
                                        }

                                        PodcastEpisodesOrder.DESCENDING -> {
                                            Icon(
                                                Icons.Rounded.ArrowDownward,
                                                stringResource(R.string.common_descending)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                ) {
                    Text(stringResource(item.label))
                }
            }
        }
    }
}