package csm.czechsoilmap.ui.acknowledgment

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import csm.czechsoilmap.R

class AcknowledgmentFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        val acknowledgmentViewModel = ViewModelProvider(this)[AcknowledgmentViewModel::class.java]
        val root = inflater.inflate(R.layout.fragment_acknowledgment, container, false)

        val textView: TextView? = root.findViewById(R.id.text_acknowledgment)
        acknowledgmentViewModel.text.observe(viewLifecycleOwner) { resId ->
            if ((resId != null) && (textView != null)) {
                textView.text = getString(resId)
            }
        }

        root.findViewById<Button>(R.id.btn_contact_authors)?.setOnClickListener {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:janovskym@email.cz")
                putExtra(Intent.EXTRA_SUBJECT, "Czech Soil Map")
            }
            try {
                startActivity(Intent.createChooser(intent, getString(R.string.btn_contact_authors)))
            } catch (_: Exception) {
                // Ignore if no email app handles intent
            }
        }

        root.findViewById<Button>(R.id.btn_hel)?.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://humanearthlab.eu/"))
            try {
                startActivity(intent)
            } catch (_: Exception) {
                // Ignore if no browser
            }
        }

        root.findViewById<Button>(R.id.btn_github)?.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Barilac/CSM"))
            try {
                startActivity(intent)
            } catch (_: Exception) {
                // Ignore if no browser
            }
        }

        return root
    }
}
