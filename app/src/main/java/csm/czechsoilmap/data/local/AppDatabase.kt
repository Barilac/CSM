package csm.czechsoilmap.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import csm.czechsoilmap.data.local.dao.FieldPhotoDao
import csm.czechsoilmap.data.local.dao.FieldRecordDao
import csm.czechsoilmap.data.local.dao.TransectTrackDao
import csm.czechsoilmap.data.local.entity.FieldPhotoEntity
import csm.czechsoilmap.data.local.entity.FieldRecordEntity
import csm.czechsoilmap.data.local.entity.TransectTrackEntity

@Database(
    entities = [
        FieldRecordEntity::class,
        TransectTrackEntity::class,
        FieldPhotoEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun fieldRecordDao(): FieldRecordDao
    abstract fun transectTrackDao(): TransectTrackDao
    abstract fun fieldPhotoDao(): FieldPhotoDao
}
