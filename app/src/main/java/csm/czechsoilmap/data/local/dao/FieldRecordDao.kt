package csm.czechsoilmap.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import csm.czechsoilmap.data.local.entity.FieldRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FieldRecordDao {
    @Query("SELECT * FROM field_records ORDER BY timestamp DESC")
    fun getAllRecords(): Flow<List<FieldRecordEntity>>

    @Query("SELECT * FROM field_records ORDER BY timestamp DESC")
    suspend fun getAllRecordsDirect(): List<FieldRecordEntity>

    @Query("SELECT * FROM field_records WHERE id = :id")
    suspend fun getRecordById(id: Long): FieldRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: FieldRecordEntity): Long

    @Update
    suspend fun updateRecord(record: FieldRecordEntity)

    @Delete
    suspend fun deleteRecord(record: FieldRecordEntity)

    @Query("DELETE FROM field_records WHERE id = :id")
    suspend fun deleteRecordById(id: Long)
}
