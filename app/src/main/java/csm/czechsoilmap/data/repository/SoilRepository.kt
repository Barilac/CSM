package csm.czechsoilmap.data.repository

import csm.czechsoilmap.data.local.dao.FieldPhotoDao
import csm.czechsoilmap.data.local.dao.FieldRecordDao
import csm.czechsoilmap.data.local.dao.TransectTrackDao
import csm.czechsoilmap.data.local.entity.FieldPhotoEntity
import csm.czechsoilmap.data.local.entity.FieldRecordEntity
import csm.czechsoilmap.data.local.entity.TransectTrackEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SoilRepository @Inject constructor(
    private val fieldRecordDao: FieldRecordDao,
    private val transectTrackDao: TransectTrackDao,
    private val fieldPhotoDao: FieldPhotoDao
) {

    fun getAllRecords(): Flow<List<FieldRecordEntity>> = fieldRecordDao.getAllRecords()

    suspend fun getAllRecordsDirect(): List<FieldRecordEntity> = fieldRecordDao.getAllRecordsDirect()

    suspend fun insertRecord(record: FieldRecordEntity): Long = fieldRecordDao.insertRecord(record)

    suspend fun deleteRecordById(id: Long) = fieldRecordDao.deleteRecordById(id)

    fun getAllTracks(): Flow<List<TransectTrackEntity>> = transectTrackDao.getAllTracks()

    suspend fun getAllTracksDirect(): List<TransectTrackEntity> = transectTrackDao.getAllTracksDirect()

    suspend fun insertTrack(track: TransectTrackEntity): Long = transectTrackDao.insertTrack(track)

    fun getPhotosForRecord(recordId: Long): Flow<List<FieldPhotoEntity>> = fieldPhotoDao.getPhotosForRecord(recordId)

    suspend fun insertPhoto(photo: FieldPhotoEntity): Long = fieldPhotoDao.insertPhoto(photo)
}
