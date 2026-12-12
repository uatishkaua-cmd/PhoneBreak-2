package com.example.phonebreak

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

// days: біти 0..6 = Пн..Нд
data class Reminder(
    val id: Int,
    var text: String,
    var hour: Int,
    var minute: Int,
    var days: Int,
    var enabled: Boolean
)

object Reminders {
    fun load(c: Context): MutableList<Reminder> {
        val list = mutableListOf<Reminder>()
        try {
            val arr = JSONArray(Prefs.getStr(c, "reminders", "[]"))
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    Reminder(
                        o.getInt("id"), o.getString("text"), o.getInt("hour"),
                        o.getInt("minute"), o.getInt("days"), o.getBoolean("enabled")
                    )
                )
            }
        } catch (_: Exception) {
        }
        return list
    }

    fun save(c: Context, list: List<Reminder>) {
        val arr = JSONArray()
        for (r in list) {
            arr.put(
                JSONObject()
                    .put("id", r.id)
                    .put("text", r.text)
                    .put("hour", r.hour)
                    .put("minute", r.minute)
                    .put("days", r.days)
                    .put("enabled", r.enabled)
            )
        }
        Prefs.setStr(c, "reminders", arr.toString())
    }

    fun nextTrigger(r: Reminder): Long? {
        if (r.days == 0) return null
        val now = System.currentTimeMillis()
        for (d in 0..7) {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, d)
            cal.set(Calendar.HOUR_OF_DAY, r.hour)
            cal.set(Calendar.MINUTE, r.minute)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            val bit = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
            if (cal.timeInMillis > now && ((r.days shr bit) and 1) == 1) return cal.timeInMillis
        }
        return null
    }

    private fun pi(c: Context, id: Int): PendingIntent =
        PendingIntent.getBroadcast(
            c, id,
            Intent(c, ReminderReceiver::class.java).putExtra("id", id),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

    fun schedule(c: Context, r: Reminder) {
        val am = c.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pi(c, r.id))
        if (!r.enabled) return
        val t = nextTrigger(r) ?: return
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, pi(c, r.id))
    }

    fun cancel(c: Context, id: Int) {
        val am = c.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pi(c, id))
    }

    fun scheduleAll(c: Context) {
        for (r in load(c)) schedule(c, r)
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        val id = i.getIntExtra("id", -1)
        val r = Reminders.load(c).firstOrNull { it.id == id } ?: return
        if (!r.enabled) return

        val nm = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(
            NotificationChannel("reminders", "Нагадування", NotificationManager.IMPORTANCE_HIGH)
        )
        val open = PendingIntent.getActivity(
            c, 0, Intent(c, RemindersActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        val n = Notification.Builder(c, "reminders")
            .setContentTitle("Нагадування")
            .setContentText(r.text)
            .setStyle(Notification.BigTextStyle().bigText(r.text))
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        nm.notify(r.id, n)

        Reminders.schedule(c, r)
    }
}
