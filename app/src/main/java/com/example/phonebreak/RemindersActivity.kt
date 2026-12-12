package com.example.phonebreak

import android.app.Activity
import android.app.AlertDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.ToggleButton

class RemindersActivity : Activity() {

    private lateinit var container: LinearLayout
    private var list = mutableListOf<Reminder>()
    private val dayNames = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Нд")

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(24))
        }
        root.addView(TextView(this).apply {
            text = "Нагадування про роботу"
            textSize = 26f
        })
        root.addView(Button(this).apply {
            text = "+ Додати нагадування"
            setOnClickListener { editDialog(null) }
        })
        container = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(container)
        setContentView(ScrollView(this).apply { addView(root) })
        render()
    }

    private fun daysText(days: Int): String {
        if (days == 127) return "щодня"
        if (days == 0) return "без днів"
        return dayNames.filterIndexed { i, _ -> ((days shr i) and 1) == 1 }.joinToString(", ")
    }

    private fun render() {
        list = Reminders.load(this)
        container.removeAllViews()
        if (list.isEmpty()) {
            container.addView(TextView(this).apply {
                text = "Поки що нагадувань немає."
                textSize = 16f
                setPadding(0, dp(16), 0, 0)
            })
        }
        for (r in list) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(12), 0, dp(12))
            }
            val tv = TextView(this).apply {
                text = r.text + "\n" + Prefs.fmtTime(r.hour * 60 + r.minute) + " · " + daysText(r.days)
                textSize = 16f
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                setOnClickListener { editDialog(r) }
            }
            val sw = Switch(this).apply {
                isChecked = r.enabled
                setOnCheckedChangeListener { _, on ->
                    r.enabled = on
                    Reminders.save(this@RemindersActivity, list)
                    Reminders.schedule(this@RemindersActivity, r)
                }
            }
            row.addView(tv)
            row.addView(sw)
            container.addView(row)
        }
    }

    private fun editDialog(r: Reminder?) {
        var hour = r?.hour ?: 10
        var minute = r?.minute ?: 0
        var days = r?.days ?: 96   // Сб + Нд

        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
        }
        val text = EditText(this).apply {
            hint = "Текст нагадування"
            setText(r?.text ?: "Час зробити проєкт і заробити гроші!")
        }
        val timeBtn = Button(this)
        fun refreshTime() {
            timeBtn.text = "Час: " + Prefs.fmtTime(hour * 60 + minute)
        }
        refreshTime()
        timeBtn.setOnClickListener {
            TimePickerDialog(this, { _, h, m ->
                hour = h
                minute = m
                refreshTime()
            }, hour, minute, true).show()
        }

        val dayRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        for (i in 0..6) {
            dayRow.addView(ToggleButton(this).apply {
                textOn = dayNames[i]
                textOff = dayNames[i]
                textSize = 12f
                isChecked = ((days shr i) and 1) == 1
                setOnCheckedChangeListener { _, on ->
                    days = if (on) days or (1 shl i) else days and (1 shl i).inv()
                }
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
        }
        box.addView(text)
        box.addView(timeBtn)
        box.addView(dayRow)

        val b = AlertDialog.Builder(this)
            .setTitle(if (r == null) "Нове нагадування" else "Змінити нагадування")
            .setView(ScrollView(this).apply { addView(box) })
            .setPositiveButton("Зберегти") { _, _ ->
                val t = text.text.toString().trim()
                if (t.isNotEmpty()) {
                    val item = r ?: Reminder(
                        (System.currentTimeMillis() % 1_000_000_000L).toInt(),
                        t, hour, minute, days, true
                    ).also { list.add(it) }
                    item.text = t
                    item.hour = hour
                    item.minute = minute
                    item.days = days
                    Reminders.save(this, list)
                    Reminders.schedule(this, item)
                    render()
                }
            }
            .setNegativeButton("Скасувати", null)
        if (r != null) {
            b.setNeutralButton("Видалити") { _, _ ->
                Reminders.cancel(this, r.id)
                list.removeAll { it.id == r.id }
                Reminders.save(this, list)
                render()
            }
        }
        b.show()
    }
}
