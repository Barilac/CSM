package csm.czechsoilmap.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "field_records")
data class FieldRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val latitude: Double,
    val longitude: Double,
    val elevation: Double = 0.0,
    val soilType: String = "",
    val munsellColor: String = "",
    val horizonDataJson: String = "",
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
