package app.podiumpodcasts.podium.api.db.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Query
import app.podiumpodcasts.podium.api.db.model.PodcastSubscriptionBundle
import app.podiumpodcasts.podium.api.db.model.PodcastSubscriptionModel
import kotlinx.coroutines.flow.Flow

@Dao
interface PodcastSubscriptionDao {
    // date = most recent episode; last played = newest history entry (never played sorts as oldest)
    @Query(
        """
        SELECT s.* FROM podcastSubscription AS s
        JOIN podcast AS p ON p.origin = s.origin
        WHERE p.title LIKE '%' || :query || '%' OR p.overrideTitle LIKE '%' || :query || '%' OR p.author LIKE '%' || :query || '%'
        ORDER BY
            CASE WHEN :byTitle AND :ascending THEN COALESCE(NULLIF(p.overrideTitle, ''), p.title) END COLLATE NOCASE ASC,
            CASE WHEN :byTitle AND NOT :ascending THEN COALESCE(NULLIF(p.overrideTitle, ''), p.title) END COLLATE NOCASE DESC,
            CASE WHEN :byLastPlayed AND :ascending THEN (SELECT COALESCE(MAX(h.timestamp), 0) FROM podcastHistory AS h WHERE h.origin = s.origin) END ASC,
            CASE WHEN :byLastPlayed AND NOT :ascending THEN (SELECT COALESCE(MAX(h.timestamp), 0) FROM podcastHistory AS h WHERE h.origin = s.origin) END DESC,
            CASE WHEN NOT :byTitle AND NOT :byLastPlayed AND :ascending THEN (SELECT MAX(e.pubDate) FROM podcastEpisode AS e WHERE e.origin = s.origin) END ASC,
            CASE WHEN NOT :byTitle AND NOT :byLastPlayed AND NOT :ascending THEN (SELECT MAX(e.pubDate) FROM podcastEpisode AS e WHERE e.origin = s.origin) END DESC
    """
    )
    fun search(
        query: String,
        byTitle: Boolean,
        byLastPlayed: Boolean,
        ascending: Boolean
    ): PagingSource<Int, PodcastSubscriptionBundle>

    @Query("SELECT * FROM podcastSubscription ORDER BY newEpisodes DESC")
    fun allByNewEpisodes(): PagingSource<Int, PodcastSubscriptionBundle>

    @Query("SELECT * FROM podcastSubscription ORDER BY newEpisodes DESC LIMIT :limit OFFSET :offset")
    suspend fun getByNewEpisodes(limit: Int, offset: Int): List<PodcastSubscriptionBundle>

    @Query("SELECT * FROM podcastSubscription WHERE origin=:origin")
    fun get(origin: String): Flow<PodcastSubscriptionModel?>

    @Query("SELECT * FROM podcastSubscription WHERE origin=:origin")
    suspend fun getSync(origin: String): PodcastSubscriptionModel?

    @Query("SELECT * FROM podcastSubscription ORDER BY lastUpdate ASC")
    suspend fun allSortedByLastUpdate(): List<PodcastSubscriptionBundle>

    @Query("SELECT origin FROM podcastSubscription")
    suspend fun allOrigins(): List<String>

    @Query("SELECT SUM(p.fileSize) FROM podcastSubscription s, podcast p WHERE p.origin = s.origin")
    suspend fun getEstimatedUpdateDataUsage(): Long?

    @Query("SELECT AVG(p.fileSize) FROM podcastSubscription s, podcast p WHERE p.origin = s.origin")
    suspend fun getAverageDataUsage(): Long?

    @Query("UPDATE podcastSubscription SET cacheLastModified=:lastModified, cacheETag=:eTag, cacheContentLength=:contentLength WHERE origin=:origin")
    suspend fun storeCacheValues(
        origin: String,
        lastModified: String,
        eTag: String,
        contentLength: String
    )

    @Query("UPDATE podcastSubscription SET lastUpdate=:timestamp WHERE origin=:origin")
    suspend fun logUpdate(origin: String, timestamp: Long = System.currentTimeMillis())

    @Query("INSERT INTO podcastSubscription (origin, enableNotifications, enableAutoDownload, lastUpdate, newEpisodes, cacheETag, cacheLastModified, cacheContentLength) VALUES (:origin, 0, 0, 0, 0, '', '', '')")
    suspend fun subscribe(origin: String)

    @Query("DELETE FROM podcastSubscription WHERE origin=:origin")
    suspend fun unsubscribe(origin: String)

    @Query("UPDATE podcastSubscription SET enableNotifications = 1 WHERE origin=:origin")
    suspend fun enableNotifications(origin: String)

    @Query("UPDATE podcastSubscription SET enableNotifications = 0 WHERE origin=:origin")
    suspend fun disableNotifications(origin: String)

    @Query("UPDATE podcastSubscription SET enableAutoDownload = 1 WHERE origin=:origin")
    suspend fun enableAutoDownload(origin: String)

    @Query("UPDATE podcastSubscription SET enableAutoDownload = 0 WHERE origin=:origin")
    suspend fun disableAutoDownload(origin: String)
}