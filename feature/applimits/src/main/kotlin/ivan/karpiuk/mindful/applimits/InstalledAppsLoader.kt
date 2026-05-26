package ivan.karpiuk.mindful.applimits

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

interface InstalledAppsLoader {
    suspend fun load(): List<InstalledApp>
}

class PackageManagerAppsLoader
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : InstalledAppsLoader {
        override suspend fun load(): List<InstalledApp> {
            val intent =
                Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                }
            return context.packageManager
                .queryIntentActivities(intent, PackageManager.GET_META_DATA)
                .map { resolveInfo ->
                    InstalledApp(
                        packageName = resolveInfo.activityInfo.packageName,
                        appName = resolveInfo.loadLabel(context.packageManager).toString(),
                    )
                }.filter { it.packageName != context.packageName }
                .distinctBy { it.packageName }
                .sortedBy { it.appName }
        }
    }
