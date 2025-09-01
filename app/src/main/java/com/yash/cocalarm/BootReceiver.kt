package com.yash.cocalarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import org.json.JSONArray

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action?.contains("BOOT_COMPLETED") == true) {
            val prefs = context.getSharedPreferences("accounts", Context.MODE_PRIVATE)
            val arr = JSONArray(prefs.getString("list", "[]"))
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val timers = o.getJSONArray("timers")
                for (j in 0 until timers.length()) {
                    val to = timers.getJSONObject(j)
                    val alarm = CoCAlarm(to.getString("id"), to.getString("label"), to.getLong("triggerAt"))
                    AlarmScheduler.schedule(context, alarm)
                }
            }
        }
    }
}
