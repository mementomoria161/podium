package app.podiumpodcasts.podium.ui.dialog.bottomsheet.podcast

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Podcasts
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.podiumpodcasts.podium.R
import app.podiumpodcasts.podium.ui.vm.home.LibraryView
import kotlinx.coroutines.launch

private fun LibraryView.icon() = when(this) {
    LibraryView.ALL -> Icons.Rounded.Podcasts
    LibraryView.FAVORITES -> Icons.Rounded.Star
    LibraryView.HISTORY -> Icons.Rounded.History
    LibraryView.DOWNLOADS -> Icons.Rounded.Download
}

fun LibraryView.label() = when(this) {
    LibraryView.ALL -> R.string.route_all_podcasts
    LibraryView.FAVORITES -> R.string.system_lists_favorites_label
    LibraryView.HISTORY -> R.string.route_history
    LibraryView.DOWNLOADS -> R.string.route_downloads
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LibraryViewBottomSheet(
    view: MutableState<LibraryView>,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState()

    fun dismiss() = scope.launch {
        sheetState.hide()
        onDismiss()
    }

    ModalBottomSheet(
        sheetState = sheetState,
        onDismissRequest = { dismiss() }
    ) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
        ) {
            items(LibraryView.entries.size) {
                val item = LibraryView.entries[it]

                SegmentedListItem(
                    checked = view.value == item,
                    onCheckedChange = {
                        view.value = item
                        dismiss()
                    },
                    shapes = ListItemDefaults.segmentedShapes(
                        index = it,
                        count = LibraryView.entries.size
                    ),
                    leadingContent = {
                        Icon(item.icon(), contentDescription = null)
                    }
                ) {
                    Text(stringResource(item.label()))
                }
            }
        }
    }
}
