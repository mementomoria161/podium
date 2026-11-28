package app.podiumpodcasts.podium.ui.component.model

import androidx.compose.animation.AnimatedContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.TonalToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import app.podiumpodcasts.podium.R
import app.podiumpodcasts.podium.api.db.model.SystemLists
import app.podiumpodcasts.podium.ui.component.common.ButtonLabelWithIconInset
import app.podiumpodcasts.podium.ui.helper.LocalDatabase
import kotlinx.coroutines.launch

// Toggles the episode on the Hear Later list
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ContentSaveToListButton(
    contentId: String
) {
    val scope = rememberCoroutineScope()
    val db = LocalDatabase.current

    val isSaved = db.listItems().isOnHearLaterFlow(contentId).collectAsState(false)

    TonalToggleButton(
        checked = isSaved.value,
        onCheckedChange = {
            scope.launch {
                if(isSaved.value) {
                    val item = db.listItems().get(
                        listId = SystemLists.HEAR_LATER.id,
                        contentId = contentId
                    )

                    db.listItems().deleteAndReindex(
                        listId = item.listId,
                        itemId = item.id,
                        deletedPosition = item.position
                    )
                } else {
                    db.listItems().addListItem(
                        listId = SystemLists.HEAR_LATER.id,
                        contentId = contentId,
                        isPodcast = false,
                        position = db.listItems().getNextPosition(SystemLists.HEAR_LATER.id) ?: 0
                    )
                }
            }
        }
    ) {
        AnimatedContent(
            targetState = isSaved.value
        ) { isSaved ->
            ButtonLabelWithIconInset(
                icon = when(isSaved) {
                    true -> Icons.Rounded.Bookmarks
                    false -> Icons.Rounded.BookmarkBorder
                },
                label = when(isSaved) {
                    true -> stringResource(R.string.common_saved)
                    false -> stringResource(R.string.common_action_save)
                }
            )
        }
    }
}
