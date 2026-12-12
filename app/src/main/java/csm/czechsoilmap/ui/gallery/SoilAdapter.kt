package csm.czechsoilmap.ui.gallery

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.recyclerview.widget.RecyclerView
import csm.czechsoilmap.R
import kotlin.math.min

class SoilAdapter(
    names: Array<String>?,
    texts: Array<String>?,
    private val listener: ((SoilItem, View) -> Unit)?
) : RecyclerView.Adapter<SoilAdapter.ViewHolder>() {

    data class SoilItem(
        val name: String,
        val text: String,
        val category: String,
        val wrb: String,
        val iconResId: Int
    )

    private val fullList: MutableList<SoilItem> = mutableListOf()
    private val filteredList: MutableList<SoilItem> = mutableListOf()
    private var currentQuery: String? = null
    private var currentCategory: String = "Vše"

    init {
        if (names != null && texts != null) {
            val len = min(names.size, texts.size)
            for (i in 0 until len) {
                val n = names[i]
                val t = texts[i]
                val (cat, wrb, iconRes) = classifySoil(n)
                fullList.add(SoilItem(n, t, cat, wrb, iconRes))
            }
        }
        filteredList.addAll(fullList)
    }

    private fun classifySoil(name: String): Triple<String, String, Int> {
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

    fun filter(query: String? = currentQuery, category: String = currentCategory) {
        currentQuery = query
        currentCategory = category
        filteredList.clear()

        val lowerQuery = query?.lowercase()?.trim().orEmpty()
        for (item in fullList) {
            val matchesQuery = lowerQuery.isEmpty() ||
                    item.name.lowercase().contains(lowerQuery) ||
                    item.text.lowercase().contains(lowerQuery) ||
                    item.wrb.lowercase().contains(lowerQuery)

            val matchesCategory = (category == "Vše") || (item.category == category)

            if (matchesQuery && matchesCategory) {
                filteredList.add(item)
            }
        }
        @Suppress("NotifyDataSetChanged")
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.listview_row, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = filteredList[position]
        holder.soilName.text = item.name
        holder.soilText.text = item.text
        holder.soilBadge.text = item.wrb
        holder.soilIcon.setImageResource(item.iconResId)

        ViewCompat.setTransitionName(holder.soilIcon, "soil_icon_transition")

        holder.itemView.setOnClickListener {
            listener?.invoke(item, holder.soilIcon)
        }
    }

    override fun getItemCount(): Int = filteredList.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val soilIcon: ImageView = itemView.findViewById(R.id.soil_icon)
        val soilName: TextView = itemView.findViewById(R.id.soil_name)
        val soilBadge: TextView = itemView.findViewById(R.id.soil_badge)
        val soilText: TextView = itemView.findViewById(R.id.soil_text)
    }
}
