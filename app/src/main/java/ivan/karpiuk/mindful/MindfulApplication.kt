package ivan.karpiuk.mindful

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltAndroidApp
class MindfulApplication : Application() {
    @Inject lateinit var debugDataSeeder: DebugDataSeeder

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) Timber.plant(Timber.DebugTree())
        if (BuildConfig.DEBUG) {
            applicationScope.launch {
                try {
                    debugDataSeeder.seed()
                } catch (
                    @Suppress("TooGenericExceptionCaught") e: Exception,
                ) {
                    Timber.e(e, "DebugDataSeeder failed")
                }
            }
        }
    }
}
