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

class QuickCalcWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastExpr = prefs.getString(KEY_EXPR, context.getString(R.string.widget_default_expr))
            ?: context.getString(R.string.widget_default_expr)
        val lastRes = prefs.getString(KEY_RESULT, context.getString(R.string.widget_default_result))
            ?: context.getString(R.string.widget_default_result)

        for (widgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_quick_calc).apply {
                setTextViewText(R.id.widget_last_expr, lastExpr)
                setTextViewText(R.id.widget_last_result, lastRes)
                setOnClickPendingIntent(R.id.widget_root, launchIntent(context, "calculator", 0))
                setOnClickPendingIntent(R.id.widget_open_badge, launchIntent(context, "calculator", 1))
                setOnClickPendingIntent(R.id.widget_btn_sci, launchIntent(context, "scientific", 2))
                setOnClickPendingIntent(R.id.widget_btn_tools, launchIntent(context, "tools", 3))
                setOnClickPendingIntent(R.id.widget_btn_bd, launchIntent(context, "bd_hub", 4))
            }
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }

    private fun launchIntent(context: Context, target: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_WIDGET_TARGET, target)
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        const val EXTRA_WIDGET_TARGET = "extra_widget_target"
        private const val PREFS_NAME = "hriday_widget_prefs"
        private const val KEY_EXPR = "last_expr"
        private const val KEY_RESULT = "last_result"

        fun updateWidgetState(context: Context, expression: String, result: String) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_EXPR, expression.ifBlank { "Ready to calculate" })
                .putString(KEY_RESULT, result.ifBlank { "0" })
                .apply()

            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, QuickCalcWidgetProvider::class.java))
            if (ids.isNotEmpty()) {
                val intent = Intent(context, QuickCalcWidgetProvider::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                context.sendBroadcast(intent)
            }
        }
    }
}
