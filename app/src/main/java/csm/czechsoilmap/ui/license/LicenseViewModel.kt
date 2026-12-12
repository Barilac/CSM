package csm.czechsoilmap.ui.license

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import csm.czechsoilmap.R

class LicenseViewModel : ViewModel() {

    private val _text = MutableLiveData<Int>().apply {
        value = R.string.license_text
    }
    val text: LiveData<Int> = _text
}
