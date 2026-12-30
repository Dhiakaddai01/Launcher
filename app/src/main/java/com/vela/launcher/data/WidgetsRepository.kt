package com.vela.launcher.data

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.Intent

data class SystemWidgetProviderItem(
    val info: AppWidgetProviderInfo,
    val label: String,
    val packageName: String,
    val minWidthDp: Int,
    val minHeightDp: Int
)

class WidgetsRepository(private val context: Context) {

    private val appWidgetManager: AppWidgetManager = AppWidgetManager.getInstance(context)
    val appWidgetHost: AppWidgetHost = AppWidgetHost(context, HOST_ID)

    fun startListening() {
        runCatching { appWidgetHost.startListening() }
    }

    fun stopListening() {
        runCatching { appWidgetHost.stopListening() }
    }

    fun listInstalledProviders(): List<SystemWidgetProviderItem> {
        val pm = context.packageManager
        return runCatching {
            appWidgetManager.installedProviders.map { info ->
                SystemWidgetProviderItem(
                    info = info,
                    label = info.loadLabel(pm) ?: info.provider.packageName,
                    packageName = info.provider.packageName,
                    minWidthDp = info.minWidth,
                    minHeightDp = info.minHeight
                )
            }.sortedBy { it.label.lowercase() }
        }.getOrDefault(emptyList())
    }

    fun allocateWidgetId(): Int = appWidgetHost.allocateAppWidgetId()

    fun deleteWidgetId(appWidgetId: Int) {
        runCatching { appWidgetHost.deleteAppWidgetId(appWidgetId) }
    }

    fun bindIfAllowed(appWidgetId: Int, info: AppWidgetProviderInfo): Boolean {
        return runCatching {
            appWidgetManager.bindAppWidgetIdIfAllowed(appWidgetId, info.profile, info.provider, null)
        }.getOrDefault(false)
    }

    fun createBindConsentIntent(appWidgetId: Int, info: AppWidgetProviderInfo): Intent {
        return Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, info.provider)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER_PROFILE, info.profile)
        }
    }

    fun getAppWidgetInfo(appWidgetId: Int): AppWidgetProviderInfo? {
        return runCatching { appWidgetManager.getAppWidgetInfo(appWidgetId) }.getOrNull()
    }

    companion object {
        private const val HOST_ID = 0x56454C41 // "VELA"
    }
}
