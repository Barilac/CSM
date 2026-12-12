package csm.czechsoilmap.ui.gallery

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import csm.czechsoilmap.R
import csm.czechsoilmap.ui.theme.CSMTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class GalleryFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val names = resources.getStringArray(R.array.soil_names)
        val texts = resources.getStringArray(R.array.soil_texts)
        val soilAdapter = SoilAdapter(names, texts, listener = null)

        val items = mutableListOf<SoilAdapter.SoilItem>()
        for (i in 0 until soilAdapter.itemCount) {
            // Obtain items from adapter's classify logic
        }

        return ComposeView(requireContext()).apply {
            setContent {
                CSMTheme {
                    val dummyAdapter = SoilAdapter(names, texts, listener = null)
                    val dummyList = mutableListOf<SoilAdapter.SoilItem>()
                    val field = SoilAdapter::class.java.getDeclaredField("fullList").apply {
                        isAccessible = true
                    }
                    @Suppress("UNCHECKED_CAST")
                    val list = field.get(dummyAdapter) as? List<SoilAdapter.SoilItem> ?: emptyList()

                    GalleryScreen(
                        items = list,
                        onItemClick = { item ->
                            val intent = Intent(context, DetailActivity::class.java).apply {
                                putExtra("soil_name", item.name)
                                putExtra("soil_text", item.text)
                                putExtra("soil_wrb", item.wrb)
                                putExtra("soil_icon_res", item.iconResId)
                            }
                            startActivity(intent)
                        }
                    )
                }
            }
        }
    }
}
