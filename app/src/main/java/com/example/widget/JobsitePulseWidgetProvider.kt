package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.model.Localization

class JobsitePulseWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (widgetId in appWidgetIds) {
            updateWidgetView(context, appWidgetManager, widgetId)
        }
    }

    companion object {
        private const val PREFS_NAME = "mastermind_jobsite_widget_prefs"
        private const val KEY_JOB_NAME = "job_name"
        private const val KEY_ADDRESS = "address"
        private const val KEY_STATS = "stats"

        fun updateSnapshot(
            context: Context,
            jobName: String,
            address: String,
            deliveredCount: Int,
            totalItems: Int,
            cutsDone: Int,
            cutsTotal: Int,
            langCode: String = "en"
        ) {
            runCatching {
                val matLbl = Localization.ui("WIDGET_MATERIALS", langCode)
                val cutsLbl = Localization.ui("WIDGET_CUTS", langCode)
                val readyLbl = Localization.ui("WIDGET_READY", langCode)
                val openHint = Localization.ui("WIDGET_OPEN_HINT", langCode)
                val statsLine = if (cutsTotal > 0) {
                    "$matLbl: $deliveredCount/$totalItems · $cutsLbl: $cutsDone/$cutsTotal"
                } else {
                    "$matLbl: $deliveredCount/$totalItems · $readyLbl"
                }
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_JOB_NAME, jobName.ifBlank { "My project" })
                    .putString(KEY_ADDRESS, address.ifBlank { openHint })
                    .putString(KEY_STATS, statsLine)
                    .apply()

                val mgr = AppWidgetManager.getInstance(context)
                val ids = mgr.getAppWidgetIds(ComponentName(context, JobsitePulseWidgetProvider::class.java))
                ids.forEach { id ->
                    updateWidgetView(context, mgr, id)
                }
            }
        }

        private fun updateWidgetView(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val jobName = prefs.getString(KEY_JOB_NAME, "My project") ?: "My project"
            val address = prefs.getString(KEY_ADDRESS, "Tap to open My Mastermind") ?: "Tap to open My Mastermind"
            val stats = prefs.getString(KEY_STATS, "Materials: 0/0 on site") ?: "Materials: 0/0 on site"

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val views = RemoteViews(context.packageName, R.layout.widget_jobsite_pulse).apply {
                setTextViewText(R.id.widget_job_name, jobName)
                setTextViewText(R.id.widget_address, address)
                setTextViewText(R.id.widget_stats, stats)
                setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            }
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
