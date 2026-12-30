package com.vela.launcher.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.drawable.Drawable
import androidx.core.content.res.ResourcesCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.InputStreamReader

data class IconPackInfo(
    val packageName: String,
    val label: String
)

/**
 * Discovers installed ADW / Nova / Apex-compatible Icon Packs and resolves
 * component icons from their appfilter.xml mapping when available.
 */
class IconPackRepository(private val context: Context) {

    private val packageManager = context.packageManager
    private val filterCache = mutableMapOf<String, Map<String, String>>()

    suspend fun discoverIconPacks(): List<IconPackInfo> = withContext(Dispatchers.IO) {
        val actions = listOf(
            "org.adw.launcher.THEMES",
            "com.novalauncher.THEME",
            "com.anddoes.launcher.THEME"
        )
        val packs = linkedMapOf<String, IconPackInfo>()
        for (action in actions) {
            val intent = Intent(action)
            val resolved = runCatching {
                packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
            }.getOrDefault(emptyList())
            for (info in resolved) {
                val pkg = info.activityInfo.packageName
                if (!packs.containsKey(pkg)) {
                    val label = info.loadLabel(packageManager).toString()
                    packs[pkg] = IconPackInfo(pkg, label)
                }
            }
        }
        packs.values.sortedBy { it.label.lowercase() }
    }

    fun loadIconForComponent(
        iconPackPackage: String,
        packageName: String,
        activityName: String
    ): Drawable? {
        return runCatching {
            val packResources = packageManager.getResourcesForApplication(iconPackPackage)
            val mapping = filterCache.getOrPut(iconPackPackage) {
                parseAppFilter(packResources, iconPackPackage)
            }
            val key = "ComponentInfo{$packageName/$activityName}"
            val drawableName = mapping[key] ?: return null
            val resId = packResources.getIdentifier(drawableName, "drawable", iconPackPackage)
            if (resId != 0) ResourcesCompat.getDrawable(packResources, resId, null) else null
        }.getOrNull()
    }

    private fun parseAppFilter(resources: Resources, packPackage: String): Map<String, String> {
        val map = mutableMapOf<String, String>()
        val xmlResId = resources.getIdentifier("appfilter", "xml", packPackage)
        val parser: XmlPullParser = if (xmlResId != 0) {
            resources.getXml(xmlResId)
        } else {
            val stream = runCatching { resources.assets.open("appfilter.xml") }.getOrNull()
                ?: return map
            XmlPullParserFactory.newInstance().newPullParser().apply {
                setInput(InputStreamReader(stream))
            }
        }

        runCatching {
            var event = parser.eventType
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG && parser.name == "item") {
                    val component = parser.getAttributeValue(null, "component")
                    val drawable = parser.getAttributeValue(null, "drawable")
                    if (!component.isNullOrBlank() && !drawable.isNullOrBlank()) {
                        map[component] = drawable
                    }
                }
                event = parser.next()
            }
        }
        return map
    }
}
