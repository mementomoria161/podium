package app.podiumpodcasts.podium.api.db.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import app.podiumpodcasts.podium.api.db.model.ListItemModel
import app.podiumpodcasts.podium.api.db.model.ListItemModelBundle
import kotlinx.coroutines.flow.Flow

@Dao
interface ListItemDao {

    @Query("SELECT * FROM listItem WHERE listId = :listId ORDER BY position ASC")
    fun all(listId: Int): PagingSource<Int, ListItemModelBundle>

    @Query("SELECT * FROM listItem WHERE listId = :listId AND contentId = :contentId")
    suspend fun get(listId: Int, contentId: String): ListItemModel


    @Query("SELECT EXISTS(SELECT 1 FROM listItem WHERE contentId = :contentId AND listId = -2)")
    fun isFavorite(contentId: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM listItem WHERE contentId = :contentId AND listId = -1)")
    fun isOnHearLaterFlow(contentId: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM listItem WHERE contentId = :contentId AND listId = -1)")
    suspend fun isOnHearLater(contentId: String): Boolean

    suspend fun addListItem(
        listId: Int,
        contentId: String,
        isPodcast: Boolean,
        position: Int
    ): Int = _addListItem(listId, contentId, isPodcast, position).toInt()

    @Transaction
    suspend fun deleteAndReindex(listId: Int, itemId: Int, deletedPosition: Int) {
        _deleteById(itemId)
        _shiftPositionsDown(listId, deletedPosition)
    }

    @Transaction
    suspend fun moveAndReindex(listId: Int, itemId: Int, fromPos: Int, toPos: Int) {
        when(fromPos < toPos) {
            true -> _shiftItemsUp(listId, fromPos, toPos)
            false -> _shiftItemsDown(listId, toPos, fromPos)
        }

        _updatePosition(itemId, toPos)
    }

    @Query("SELECT MAX(position) + 1 FROM listItem WHERE listId = :listId")
    suspend fun getNextPosition(listId: Int): Int?

    @Query("INSERT INTO listItem (listId, contentId, isPodcast, position) VALUES (:listId, :contentId, :isPodcast, :position)")
    suspend fun _addListItem(
        listId: Int,
        contentId: String,
        isPodcast: Boolean,
        position: Int
    ): Long

    @Query("DELETE FROM listItem WHERE id = :id")
    suspend fun _deleteById(id: Int)

    @Query(
        """
        UPDATE listItem 
        SET position = position - 1 
        WHERE listId = :listId AND position > :deletedPosition
    """
    )
    suspend fun _shiftPositionsDown(listId: Int, deletedPosition: Int)

    @Query("UPDATE listItem SET position = position - 1 WHERE listId = :listId AND position > :from AND position <= :to")
    suspend fun _shiftItemsUp(listId: Int, from: Int, to: Int)

    @Query("UPDATE listItem SET position = position + 1 WHERE listId = :listId AND position >= :to AND position < :from")
    suspend fun _shiftItemsDown(listId: Int, to: Int, from: Int)

    @Query("UPDATE listItem SET position = :newPos WHERE id = :itemId")
    suspend fun _updatePosition(itemId: Int, newPos: Int)

    @Query("SELECT id FROM listItem WHERE listId = :listId AND position = :position LIMIT 1")
    suspend fun _getItemIdAtPosition(listId: Int, position: Int): Int?


}