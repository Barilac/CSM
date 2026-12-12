package csm.czechsoilmap.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import csm.czechsoilmap.data.local.entity.TransectTrackEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransectTrackDao {
    @Query("SELECT * FROM transect_tracks ORDER BY timestamp DESC")
    fun getAllTracks(): Flow<List<TransectTrackEntity>>

    @Query("SELECT * FROM transect_tracks ORDER BY timestamp DESC")
    suspend fun getAllTracksDirect(): List<TransectTrackEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrack(track: TransectTrackEntity): Long

    @Delete
    suspend fun deleteTrack(track: TransectTrackEntity)
}
