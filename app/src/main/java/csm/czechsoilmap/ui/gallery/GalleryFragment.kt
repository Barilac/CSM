package csm.czechsoilmap.ui.gallery

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import csm.czechsoilmap.ui.theme.CSMTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class GalleryFragment : Fragment() {

    private val viewModel: GalleryViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setContent {
                GalleryContent(viewModel)
            }
        }
    }
}

@Composable
private fun GalleryContent(viewModel: GalleryViewModel) {
    CSMTheme {
        val items by viewModel.soilItems.collectAsState()
        val context = LocalContext.current

        GalleryScreen(
            items = items,
            onItemClick = { item ->
                val intent = Intent(context, DetailActivity::class.java).apply {
                    putExtra("soil_name", item.name)
                    putExtra("soil_text", item.text)
                    putExtra("soil_wrb", item.wrb)
                    putExtra("soil_icon_res", item.iconResId)
                }
                context.startActivity(intent)
            }
        )
    }
}
