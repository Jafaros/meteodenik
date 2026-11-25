package cz.utb.meteodenik

import android.app.Application
import android.net.ConnectivityManager
import cz.utb.meteodenik.data.Repozitare

class MeteoDenikApplication : Application() {
    val repozitare by lazy {
        Repozitare(checkNotNull(getSystemService(ConnectivityManager::class.java)))
    }
}
