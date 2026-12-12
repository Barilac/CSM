package csm.czechsoilmap.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "field_photos")
data class FieldPhotoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val recordId: Long,
    val filePath: String,
    val caption: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
