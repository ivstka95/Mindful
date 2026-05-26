package ivan.karpiuk.mindful.accessibility

class PackageFilter(
    private val ownPackageName: String,
) {
    private val launcherPackages =
        setOf(
            "com.android.launcher",
            "com.android.launcher2",
            "com.android.launcher3",
            "com.google.android.apps.nexuslauncher",
            "com.sec.android.app.launcher",
            "com.miui.home",
            "com.huawei.android.launcher",
            "com.oneplus.launcher",
            "com.oppo.launcher",
            "com.vivo.launcher",
        )

    private val ignoredPackages =
        launcherPackages +
            setOf(
                "com.android.systemui",
                "android",
            )

    fun shouldIgnore(packageName: String): Boolean {
        if (packageName == ownPackageName) return true
        if (packageName in ignoredPackages) return true
        return false
    }

    // True only for known home-screen launchers (not SystemUI or android framework).
    // Used to decide whether to clear foreground-tracking state on home transitions.
    fun isLauncher(packageName: String): Boolean = packageName in launcherPackages
}
