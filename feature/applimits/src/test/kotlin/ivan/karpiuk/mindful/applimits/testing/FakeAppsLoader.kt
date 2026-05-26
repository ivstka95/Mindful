package ivan.karpiuk.mindful.applimits.testing

import ivan.karpiuk.mindful.applimits.InstalledApp
import ivan.karpiuk.mindful.applimits.InstalledAppsLoader

class FakeAppsLoader(
    private val apps: List<InstalledApp> = emptyList(),
) : InstalledAppsLoader {
    override suspend fun load(): List<InstalledApp> = apps
}
