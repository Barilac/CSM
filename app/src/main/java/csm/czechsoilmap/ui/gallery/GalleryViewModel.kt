package csm.czechsoilmap.ui.gallery

import android.content.Context
import androidx.lifecycle.ViewModel
import csm.czechsoilmap.R
import csm.czechsoilmap.ui.gallery.SoilAdapter.SoilItem
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import kotlin.math.min

@HiltViewModel
class GalleryViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _soilItems = MutableStateFlow<List<SoilItem>>(emptyList())
    val soilItems: StateFlow<List<SoilItem>> = _soilItems

    init {
        loadSoilItems()
    }

    private fun loadSoilItems() {
        val names = context.resources.getStringArray(R.array.soil_names)
        val texts = context.resources.getStringArray(R.array.soil_texts)
        val len = min(names.size, texts.size)
        val items = ArrayList<SoilItem>(len)
        for (i in 0 until len) {
            val n = names[i]
            val t = texts[i]
            val (cat, wrb, iconRes) = classifySoil(n)
            items.add(SoilItem(n, t, cat, wrb, iconRes))
        }
        _soilItems.value = items
    }

    companion object {
        fun classifySoil(name: String): Triple<String, String, Int> {
            val lower = name.lowercase()
            return when {
                lower.contains("terra") -> Triple("Vápnité & Jílovité", "Rhodic Luvisol / Cambisol", R.drawable.ic_soil_kambi)
                lower.contains("hamra") -> Triple("Půdní typ", "Chromic Arenosol / Luvisol", R.drawable.ic_soil_default)
                lower.contains("grumusol") -> Triple("Vápnité & Jílovité", "Vertisols", R.drawable.ic_soil_calc)
                lower.contains("calcisol") || lower.contains("reg") -> Triple("Vápnité & Jílovité", "Calcisols / Gypsisols", R.drawable.ic_soil_calc)
                lower.contains("kambi") -> Triple("Kambizemě", "Cambisols", R.drawable.ic_soil_kambi)
                lower.contains("černo") || lower.contains("černi") || lower.contains("šedo") || lower.contains("smonice") -> Triple("Černozemě", "Chernozems / Phaeozems", R.drawable.ic_soil_cerno)
                lower.contains("glej") || lower.contains("fluvi") || lower.contains("zasolen") -> Triple("Zamokřené & Nivní", "Gleysols / Fluvisols", R.drawable.ic_soil_wet)
                lower.contains("podzol") -> Triple("Podzoly & Hory", "Podzols", R.drawable.ic_soil_podzol)
                lower.contains("organo") || lower.contains("alpin") -> Triple("Podzoly & Hory", "Histosols / Cryosols", R.drawable.ic_soil_podzol)
                lower.contains("rendzin") || lower.contains("peloz") || lower.contains("regoz") || lower.contains("pararendzin") -> Triple("Vápnité & Jílovité", "Leptosols / Vertisols", R.drawable.ic_soil_calc)
                lower.contains("antropo") -> Triple("Antropogenní", "Anthrosols", R.drawable.ic_soil_antropo)
                else -> Triple("Půdní typ", "TKSP / WRB", R.drawable.ic_soil_default)
            }
        }
    }
}
