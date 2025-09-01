package com.yash.cocalarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import androidx.core.app.NotificationCompat
import org.json.JSONArray

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra("id") ?: return
        val label = intent.getStringExtra("label") ?: "CoC Alarm"

        // Remove alarm from storage (one-shot)
        val prefs = context.getSharedPreferences("accounts", Context.MODE_PRIVATE)
        val arr = JSONArray(prefs.getString("list", "[]"))
        val newArr = JSONArray()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val t = JSONArray()
            val timers = o.getJSONArray("timers")
            for (j in 0 until timers.length()) {
                val to = timers.getJSONObject(j)
                if (to.getString("id") != id) t.put(to)
            }
            o.put("timers", t)
            newArr.put(o)
        }
        prefs.edit().putString("list", newArr.toString()).apply()

        notify(context, id, label)
    }

    private fun notify(context: Context, id: String, label: String) {
        val channelId = "coc_alarm_channel"
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(channelId, "CoC Alarms", NotificationManager.IMPORTANCE_HIGH).apply {
                enableLights(true)
                lightColor = Color.YELLOW
                enableVibration(true)
                description = "Notifications for Clash of Clans build/upgrade timers"
            }
            nm.createNotificationChannel(ch)
        }

        val tapIntent = Intent(context, MainActivity::class.java)
        val pi = PendingIntent.getActivity(context, id.hashCode(), tapIntent, PendingIntent.FLAG_IMMUTABLE)

        val notif = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("CoC Timer Done")
            .setContentText(label)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()

        nm.notify(id.hashCode(), notif)
    }
}
