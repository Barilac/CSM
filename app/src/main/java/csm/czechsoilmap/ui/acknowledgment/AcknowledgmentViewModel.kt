package csm.czechsoilmap.ui.acknowledgment

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import csm.czechsoilmap.R

class AcknowledgmentViewModel : ViewModel() {

    private val _text = MutableLiveData<Int>().apply {
        value = R.string.acknowledgment_text
    }
    val text: LiveData<Int> = _text
}
