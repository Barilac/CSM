package csm.czechsoilmap.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import csm.czechsoilmap.data.local.entity.FieldRecordEntity
import csm.czechsoilmap.data.repository.SoilRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import org.json.JSONObject
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    val soilRepository: SoilRepository,
    val okHttpClient: OkHttpClient
) : ViewModel() {

    fun backupRecordsFromJson(jsonString: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val jsonObj = JSONObject(jsonString)
                if (jsonObj.has("records")) {
                    val recordsArray = jsonObj.getJSONArray("records")
                    for (i in 0 until recordsArray.length()) {
                        val item = recordsArray.getJSONObject(i)
                        val lat = item.optDouble("lat", item.optDouble("latitude", 0.0))
                        val lng = item.optDouble("lng", item.optDouble("longitude", 0.0))
                        val title = item.optString("title", item.optString("name", "Terénní bod"))
                        val notes = item.optString("notes", "")
                        val soilType = item.optString("soilType", "")

                        soilRepository.insertRecord(
                            FieldRecordEntity(
                                title = title,
                                latitude = lat,
                                longitude = lng,
                                soilType = soilType,
                                notes = notes
                            )
                        )
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
