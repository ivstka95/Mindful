package ivan.karpiuk.mindful.accessibility

class PackageFilter(
    private val ownPackageName: String,
) {
    private val ignoredPackages =
        setOf(
            "com.android.systemui",
            "android",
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

    fun shouldIgnore(packageName: String): Boolean {
        if (packageName == ownPackageName) return true
        if (packageName in ignoredPackages) return true
        if (packageName.contains("launcher", ignoreCase = true)) return true
        return false
    }
}
