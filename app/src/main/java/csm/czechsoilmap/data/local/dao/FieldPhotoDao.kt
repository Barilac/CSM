package csm.czechsoilmap.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import csm.czechsoilmap.data.local.entity.FieldPhotoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FieldPhotoDao {
    @Query("SELECT * FROM field_photos WHERE recordId = :recordId ORDER BY timestamp ASC")
    fun getPhotosForRecord(recordId: Long): Flow<List<FieldPhotoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhoto(photo: FieldPhotoEntity): Long

    @Delete
    suspend fun deletePhoto(photo: FieldPhotoEntity)
}
