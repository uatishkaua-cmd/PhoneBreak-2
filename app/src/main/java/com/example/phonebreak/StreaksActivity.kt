package com.example.phonebreak

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.json.JSONArray
import org.json.JSONObject

data class Streak(val id: Long, var name: String, var start: Long, var best: Int)

object Streaks {
    const val DAY = 24L * 60 * 60 * 1000
    const val HOUR = 60L * 60 * 1000

    fun load(c: android.content.Context): MutableList<Streak> {
        val list = mutableListOf<Streak>()
        try {
            val arr = JSONArray(Prefs.getStr(c, "streaks", "[]"))
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(Streak(o.getLong("id"), o.getString("name"), o.getLong("start"), o.getInt("best")))
            }
        } catch (_: Exception) {
        }
        return list
    }

    fun save(c: android.content.Context, list: List<Streak>) {
        val arr = JSONArray()
        for (s in list) {
            arr.put(
                JSONObject()
                    .put("id", s.id)
                    .put("name", s.name)
                    .put("start", s.start)
                    .put("best", s.best)
            )
        }
        Prefs.setStr(c, "streaks", arr.toString())
    }

    fun days(s: Streak): Int =
        ((System.currentTimeMillis() - s.start) / DAY).toInt().coerceAtLeast(0)

    fun hours(s: Streak): Int =
        (((System.currentTimeMillis() - s.start) / HOUR) % 24).toInt().coerceAtLeast(0)

    fun dayWord(n: Int): String = when {
        n % 10 == 1 && n % 100 != 11 -> "день"
        n % 10 in 2..4 && n % 100 !in 12..14 -> "дні"
        else -> "днів"
    }
}

class StreaksActivity : Activity() {

    private lateinit var container: LinearLayout
    private var list = mutableListOf<Streak>()

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(24))
        }
        root.addView(TextView(this).apply {
            text = "Днів без…"
            textSize = 26f
        })
        root.addView(TextView(this).apply {
            text = "Три речі, від яких ти робиш перерву"
            textSize = 14f
        })
        container = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(container)
        setContentView(ScrollView(this).apply { addView(root) })
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        list = Streaks.load(this)
        container.removeAllViews()
        for (s in list) {
            val d = Streaks.days(s)
            val record = maxOf(s.best, d)
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, dp(20), 0, dp(8))
            }
            card.addView(TextView(this).apply {
                text = "Без: ${s.name}"
                textSize = 18f
            })
            card.addView(TextView(this).apply {
                text = "$d ${Streaks.dayWord(d)} ${Streaks.hours(s)} год"
                textSize = 30f
            })
            card.addView(TextView(this).apply {
                text = "Рекорд: $record ${Streaks.dayWord(record)}"
                textSize = 14f
            })
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            row.addView(Button(this).apply {
                text = "Зірвався"
                setOnClickListener { resetDialog(s) }
            })
            row.addView(Button(this).apply {
                text = "Змінити"
                setOnClickListener { editDialog(s) }
            })
            card.addView(row)
            container.addView(card)
        }
        val examples = listOf("напр. солодке", "напр. відеоігри", "напр. телефон")
        for (i in list.size until 3) {
            val empty = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, dp(20), 0, dp(8))
            }
            empty.addView(TextView(this).apply {
                text = "Лічильник ${i + 1}: вільний (${examples[i]})"
                textSize = 18f
            })
            empty.addView(Button(this).apply {
                text = "Задати"
                setOnClickListener { editDialog(null) }
            })
            container.addView(empty)
        }
    }

    private fun resetDialog(s: Streak) {
        AlertDialog.Builder(this)
            .setTitle("Почати спочатку?")
            .setMessage("Лічильник почнеться з нуля, а рекорд збережеться. Зриви трапляються, головне не здаватися.")
            .setPositiveButton("Почати спочатку") { _, _ ->
                s.best = maxOf(s.best, Streaks.days(s))
                s.start = System.currentTimeMillis()
                Streaks.save(this, list)
                render()
            }
            .setNegativeButton("Скасувати", null)
            .show()
    }

    private fun editDialog(s: Streak?) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
        }
        val name = EditText(this).apply {
            hint = "Без чого? (напр. солодке)"
            setText(s?.name ?: "")
        }
        box.addView(name)
        var already: EditText? = null
        if (s == null) {
            already = EditText(this).apply {
                hint = "Скільки днів уже тримаюсь (необов'язково)"
                inputType = InputType.TYPE_CLASS_NUMBER
            }
            box.addView(already)
        }
        val b = AlertDialog.Builder(this)
            .setTitle(if (s == null) "Новий лічильник" else "Змінити")
            .setView(box)
            .setPositiveButton("Зберегти") { _, _ ->
                val n = name.text.toString().trim()
                if (n.isNotEmpty()) {
                    if (s == null) {
                        val d = already?.text.toString().toLongOrNull() ?: 0L
                        list.add(
                            Streak(
                                System.currentTimeMillis(), n,
                                System.currentTimeMillis() - d * Streaks.DAY, 0
                            )
                        )
                    } else {
                        s.name = n
                    }
                    Streaks.save(this, list)
                    render()
                }
            }
            .setNegativeButton("Скасувати", null)
        if (s != null) {
            b.setNeutralButton("Видалити") { _, _ ->
                list.removeAll { it.id == s.id }
                Streaks.save(this, list)
                render()
            }
        }
        b.show()
    }
}
