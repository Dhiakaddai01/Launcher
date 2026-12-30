package com.vela.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import android.provider.Settings
import android.util.LruCache
import com.vela.launcher.domain.model.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class InstalledAppsRepository(
    private val context: Context,
    private val iconPackRepository: IconPackRepository
) {
    private val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
    private val userManager = context.getSystemService(Context.USER_SERVICE) as UserManager
    private val packageManager = context.packageManager

    // Bounded cache prevents memory pressure on devices with hundreds of apps
    private val iconCache = LruCache<String, Drawable>(180)
    private val profileMap = mutableMapOf<Int, UserHandle>()

    suspend fun loadInstalledApps(): List<InstalledApp> = withContext(Dispatchers.IO) {
        val myHandle = Process.myUserHandle()
        val profiles = runCatching { launcherApps.profiles }.getOrDefault(listOf(myHandle))
        profileMap.clear()

        val result = mutableListOf<InstalledApp>()
        val seenKeys = HashSet<String>()

        for (profile in profiles) {
            val serial = userManager.getSerialNumberForUser(profile).toInt()
            profileMap[serial] = profile
            val isWork = profile != myHandle

            val activities = runCatching {
                launcherApps.getActivityList(null, profile)
            }.getOrDefault(emptyList())

            for (info in activities) {
                val pkg = info.applicationInfo.packageName
                if (pkg == context.packageName) continue
                val cls = info.componentName.className
                val appId = "$pkg/$cls#$serial"
                if (!seenKeys.add(appId)) continue

                val appInfo = info.applicationInfo
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val installedTime = runCatching {
                    packageManager.getPackageInfo(pkg, 0).firstInstallTime
                }.getOrDefault(0L)

                result += InstalledApp(
                    id = appId,
                    packageName = pkg,
                    activityName = cls,
                    label = info.label?.toString()?.takeIf { it.isNotBlank() } ?: pkg,
                    systemCategory = appInfo.category,
                    isWorkProfile = isWork,
                    profileId = serial,
                    isSystemApp = isSystem,
                    installedTimeMs = installedTime
                )
            }
        }

        result.sortBy { it.label.lowercase() }
        result
    }

    suspend fun loadAppIcon(app: InstalledApp, iconPackPackage: String?): Drawable? =
        withContext(Dispatchers.IO) {
            val cacheKey = "${app.id}|${iconPackPackage.orEmpty()}"
            iconCache.get(cacheKey)?.let { return@withContext it }

            val customIcon = if (!iconPackPackage.isNullOrBlank()) {
                iconPackRepository.loadIconForComponent(
                    iconPackPackage = iconPackPackage,
                    packageName = app.packageName,
                    activityName = app.activityName
                )
            } else {
                null
            }

            val resolved = customIcon ?: runCatching {
                val profile = profileMap[app.profileId] ?: Process.myUserHandle()
                val activityList = launcherApps.getActivityList(app.packageName, profile)
                val match = activityList.firstOrNull { it.componentName.className == app.activityName }
                    ?: activityList.firstOrNull()
                match?.getBadgedIcon(0) ?: packageManager.getApplicationIcon(app.packageName)
            }.getOrNull()

            if (resolved != null) {
                iconCache.put(cacheKey, resolved)
            }
            resolved
        }

    fun clearIconCache() {
        iconCache.evictAll()
    }

    fun launchApp(app: InstalledApp): Boolean {
        return runCatching {
            val profile = profileMap[app.profileId] ?: Process.myUserHandle()
            val component = ComponentName(app.packageName, app.activityName)
            launcherApps.startMainActivity(component, profile, null, null)
            true
        }.getOrElse {
            val fallback = packageManager.getLaunchIntentForPackage(app.packageName)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (fallback != null) {
                context.startActivity(fallback)
                true
            } else {
                false
            }
        }
    }

    fun openAppInfo(app: InstalledApp) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", app.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun requestUninstall(app: InstalledApp) {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.fromParts("package", app.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
