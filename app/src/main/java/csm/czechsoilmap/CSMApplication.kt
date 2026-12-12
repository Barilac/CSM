package csm.czechsoilmap

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class CSMApplication : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}
