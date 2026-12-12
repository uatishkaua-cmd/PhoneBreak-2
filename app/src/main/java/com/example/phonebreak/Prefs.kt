package com.example.phonebreak

import android.content.Context

object Prefs {
    private fun p(c: Context) = c.getSharedPreferences("prefs", Context.MODE_PRIVATE)

    fun interval(c: Context) = p(c).getInt("interval", 45)
    fun setInterval(c: Context, v: Int) = p(c).edit().putInt("interval", v).apply()

    fun breakLen(c: Context) = p(c).getInt("break", 15)
    fun setBreakLen(c: Context, v: Int) = p(c).edit().putInt("break", v).apply()

    fun allowSkip(c: Context) = p(c).getBoolean("skip", true)
    fun setAllowSkip(c: Context, v: Boolean) = p(c).edit().putBoolean("skip", v).apply()

    fun enabled(c: Context) = p(c).getBoolean("enabled", false)
    fun setEnabled(c: Context, v: Boolean) = p(c).edit().putBoolean("enabled", v).apply()

    // Режим сну
    fun sleepEnabled(c: Context) = p(c).getBoolean("sleep", false)
    fun setSleepEnabled(c: Context, v: Boolean) = p(c).edit().putBoolean("sleep", v).apply()

    fun bedMin(c: Context) = p(c).getInt("bed", 22 * 60)
    fun setBedMin(c: Context, v: Int) = p(c).edit().putInt("bed", v).apply()

    fun wakeMin(c: Context) = p(c).getInt("wake", 7 * 60)
    fun setWakeMin(c: Context, v: Int) = p(c).edit().putInt("wake", v).apply()

    fun snoozeMin(c: Context) = p(c).getInt("snooze_min", 5)          // 1..30 хв
    fun setSnoozeMin(c: Context, v: Int) = p(c).edit().putInt("snooze_min", v).apply()

    // Чистка зубів
    fun teethEnabled(c: Context) = p(c).getBoolean("teeth", false)
    fun setTeethEnabled(c: Context, v: Boolean) = p(c).edit().putBoolean("teeth", v).apply()

    fun teethMorning(c: Context) = p(c).getInt("teeth_m", 8 * 60)
    fun setTeethMorning(c: Context, v: Int) = p(c).edit().putInt("teeth_m", v).apply()

    fun teethEvening(c: Context) = p(c).getInt("teeth_e", 21 * 60 + 30)
    fun setTeethEvening(c: Context, v: Int) = p(c).edit().putInt("teeth_e", v).apply()

    fun teethDay(c: Context, slot: Int) = p(c).getInt("teeth_day_$slot", 0)
    fun setTeethDay(c: Context, slot: Int, v: Int) = p(c).edit().putInt("teeth_day_$slot", v).apply()

    fun teethEmergency(c: Context) = p(c).getBoolean("teeth_emg", false)
    fun setTeethEmergency(c: Context, v: Boolean) = p(c).edit().putBoolean("teeth_emg", v).apply()

    fun sleepSnooze(c: Context) = p(c).getBoolean("snooze", true)
    fun setSleepSnooze(c: Context, v: Boolean) = p(c).edit().putBoolean("snooze", v).apply()

    // Універсальне збереження тексту (для списків)
    fun getStr(c: Context, key: String, def: String) = p(c).getString(key, def) ?: def
    fun setStr(c: Context, key: String, v: String) = p(c).edit().putString(key, v).apply()

    fun fmtMin(m: Int): String = when {
        m < 60 -> "$m хв"
        m % 60 == 0 -> "${m / 60} год"
        else -> "${m / 60} год ${m % 60} хв"
    }

    fun fmtTime(m: Int): String = "%02d:%02d".format(m / 60, m % 60)
}
