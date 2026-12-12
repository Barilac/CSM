package csm.czechsoilmap.ui.gallery

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import csm.czechsoilmap.MainActivity
import csm.czechsoilmap.R
import csm.czechsoilmap.ui.theme.CSMTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val name = intent.getStringExtra("soil_name").orEmpty()
        val text = intent.getStringExtra("soil_text").orEmpty()
        val wrb = intent.getStringExtra("soil_wrb").orEmpty()
        val iconRes = intent.getIntExtra("soil_icon_res", R.drawable.ic_soil_default)

        setContent {
            CSMTheme {
                SoilDetailScreen(
                    name = name,
                    text = text,
                    wrb = wrb,
                    iconResId = iconRes,
                    onBackClick = { finish() },
                    onShowOnMapClick = {
                        val mapIntent = Intent(this, MainActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                            putExtra("SEARCH_SOIL_ON_MAP", name)
                        }
                        startActivity(mapIntent)
                        finish()
                    }
                )
            }
        }
    }
}
