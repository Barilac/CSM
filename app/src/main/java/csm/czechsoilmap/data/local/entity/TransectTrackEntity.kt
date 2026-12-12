package csm.czechsoilmap.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transect_tracks")
data class TransectTrackEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val geoJsonData: String,
    val lengthMeters: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis()
)
