package ivan.karpiuk.mindful.applimits

data class InstalledApp(
    val packageName: String,
    val appName: String,
    val hasLimit: Boolean = false,
)
