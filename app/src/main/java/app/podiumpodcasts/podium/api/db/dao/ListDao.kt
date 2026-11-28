package app.podiumpodcasts.podium.api.db.dao

import androidx.room.Dao
import androidx.room.Query
import app.podiumpodcasts.podium.api.db.model.ListModel
import kotlinx.coroutines.flow.Flow

@Dao
interface ListDao {

    @Query("SELECT * FROM list WHERE id = :id")
    fun get(id: Int): Flow<ListModel?>

    @Query("INSERT OR IGNORE INTO list (id, name, description, createdAt, isSystemList) VALUES (-1, 'HEAR_LATER', 'HEAR_LATER', 0, 1)")
    suspend fun createHearLater()

    @Query("INSERT OR IGNORE INTO list (id, name, description, createdAt, isSystemList) VALUES (-2, 'FAVORITES', 'FAVORITES', 0, 1)")
    suspend fun createFavorites()

}
