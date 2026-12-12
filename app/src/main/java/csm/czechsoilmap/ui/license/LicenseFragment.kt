package csm.czechsoilmap.ui.license

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import csm.czechsoilmap.R

class LicenseFragment : Fragment() {

    private lateinit var licenseViewModel: LicenseViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        licenseViewModel = ViewModelProvider(this)[LicenseViewModel::class.java]
        val root = inflater.inflate(R.layout.fragment_license, container, false)

        val textView: TextView = root.findViewById(R.id.text_license)
        licenseViewModel.text.observe(viewLifecycleOwner) { resId ->
            if (resId != null) {
                textView.text = getString(resId)
            }
        }

        return root
    }
}
