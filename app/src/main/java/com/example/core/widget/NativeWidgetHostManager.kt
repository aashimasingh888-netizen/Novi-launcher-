package com.example.core.widget

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.SizeF

data class NativeWidgetProviderItem(
    val providerInfo: AppWidgetProviderInfo,
    val label: String,
    val packageName: String,
    val minWidthDp: Int,
    val minHeightDp: Int
)

class NativeWidgetHostManager(private val context: Context) {

    companion object {
        const val APPWIDGET_HOST_ID = 2048
    }

    val appWidgetManager: AppWidgetManager = AppWidgetManager.getInstance(context)
    val appWidgetHost: AppWidgetHost = AppWidgetHost(context, APPWIDGET_HOST_ID)

    private var listening = false

    fun startListening() {
        if (!listening) {
            runCatching {
                appWidgetHost.startListening()
                listening = true
            }
        }
    }

    fun stopListening() {
        if (listening) {
            runCatching {
                appWidgetHost.stopListening()
                listening = false
            }
        }
    }

    fun getInstalledWidgetProviders(): List<NativeWidgetProviderItem> {
        val pm = context.packageManager
        return runCatching {
            appWidgetManager.installedProviders.map { info ->
                NativeWidgetProviderItem(
                    providerInfo = info,
                    label = info.loadLabel(pm).ifBlank { info.provider.shortClassName },
                    packageName = info.provider.packageName,
                    minWidthDp = info.minWidth,
                    minHeightDp = info.minHeight
                )
            }.sortedBy { it.label.lowercase() }
        }.getOrDefault(emptyList())
    }

    fun allocateWidgetId(): Int = appWidgetHost.allocateAppWidgetId()

    fun deleteWidgetId(appWidgetId: Int) {
        if (appWidgetId >= 0) {
            runCatching { appWidgetHost.deleteAppWidgetId(appWidgetId) }
        }
    }

    fun tryBindWidget(appWidgetId: Int, provider: ComponentName): Boolean {
        return runCatching {
            appWidgetManager.bindAppWidgetIdIfAllowed(appWidgetId, provider)
        }.getOrDefault(false)
    }

    fun buildBindPermissionIntent(appWidgetId: Int, provider: ComponentName): Intent {
        return Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, provider)
        }
    }

    fun getProviderInfo(appWidgetId: Int): AppWidgetProviderInfo? {
        if (appWidgetId < 0) return null
        return runCatching { appWidgetManager.getAppWidgetInfo(appWidgetId) }.getOrNull()
    }

    fun createHostView(activityContext: Context, appWidgetId: Int, widthDp: Int, heightDp: Int): AppWidgetHostView? {
        val info = getProviderInfo(appWidgetId) ?: return null
        return runCatching {
            val view = appWidgetHost.createView(activityContext, appWidgetId, info)
            view.setAppWidget(appWidgetId, info)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                view.updateAppWidgetSize(
                    Bundle(),
                    listOf(SizeF(widthDp.toFloat(), heightDp.toFloat()))
                )
            } else {
                @Suppress("DEPRECATION")
                view.updateAppWidgetSize(Bundle(), widthDp, heightDp, widthDp, heightDp)
            }
            view
        }.getOrNull()
    }
}
