package ivan.karpiuk.mindful.applimits.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ivan.karpiuk.mindful.applimits.InstalledAppsLoader
import ivan.karpiuk.mindful.applimits.PackageManagerAppsLoader

@Module
@InstallIn(SingletonComponent::class)
abstract class AppsLoaderModule {
    @Binds
    abstract fun bindAppsLoader(impl: PackageManagerAppsLoader): InstalledAppsLoader
}
