package com.example.phonebreak

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView

class GoalsActivity : Activity() {

    private lateinit var container: LinearLayout
    private var goals = mutableListOf<Goal>()

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(24))
        }
        root.addView(TextView(this).apply {
            text = "Мої цілі"
            textSize = 26f
        })
        root.addView(Button(this).apply {
            text = "+ Додати ціль"
            setOnClickListener { editDialog(null) }
        })
        container = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(container)
        setContentView(ScrollView(this).apply { addView(root) })
        render()
    }

    private fun render() {
        goals = Goals.load(this)
        container.removeAllViews()
        if (goals.isEmpty()) {
            container.addView(TextView(this).apply {
                text = "Поки що цілей немає. Додай першу!"
                textSize = 16f
                setPadding(0, dp(16), 0, 0)
            })
        }
        for (g in goals) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, dp(16), 0, dp(8))
            }
            val pct = if (g.price > 0) minOf(100L, g.saved * 100 / g.price).toInt() else 0
            val left = maxOf(0L, g.price - g.saved)
            card.addView(TextView(this).apply {
                text = g.name
                textSize = 18f
            })
            card.addView(TextView(this).apply {
                text = if (g.price > 0 && g.saved >= g.price) {
                    "${g.saved} / ${g.price} грн — ціль досягнуто!"
                } else {
                    "${g.saved} / ${g.price} грн ($pct%), лишилось $left грн"
                }
                textSize = 14f
            })
            card.addView(
                ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
                    max = 100
                    progress = pct
                }
            )
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            row.addView(Button(this).apply {
                text = "+ Додати гроші"
                setOnClickListener { addMoneyDialog(g) }
            })
            row.addView(Button(this).apply {
                text = "Змінити"
                setOnClickListener { editDialog(g) }
            })
            card.addView(row)
            container.addView(card)
        }
    }

    private fun numField(hint: String, v: Long?): EditText = EditText(this).apply {
        this.hint = hint
        inputType = InputType.TYPE_CLASS_NUMBER
        if (v != null) setText(v.toString())
    }

    private fun addMoneyDialog(g: Goal) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
        }
        val amount = numField("Скільки додати, грн", null)
        box.addView(amount)
        AlertDialog.Builder(this)
            .setTitle(g.name)
            .setView(box)
            .setPositiveButton("Додати") { _, _ ->
                val x = amount.text.toString().toLongOrNull() ?: 0L
                g.saved += x
                Goals.save(this, goals)
                render()
            }
            .setNegativeButton("Скасувати", null)
            .show()
    }

    private fun editDialog(g: Goal?) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
        }
        val name = EditText(this).apply {
            hint = "Що хочу (напр. геймерське крісло)"
            setText(g?.name ?: "")
        }
        val price = numField("Скільки коштує, грн", g?.price)
        val saved = numField("Скільки вже є, грн", g?.saved ?: 0L)
        box.addView(name)
        box.addView(price)
        box.addView(saved)

        val b = AlertDialog.Builder(this)
            .setTitle(if (g == null) "Нова ціль" else "Змінити ціль")
            .setView(box)
            .setPositiveButton("Зберегти") { _, _ ->
                val n = name.text.toString().trim()
                val p = price.text.toString().toLongOrNull() ?: 0L
                val s = saved.text.toString().toLongOrNull() ?: 0L
                if (n.isNotEmpty()) {
                    if (g == null) {
                        goals.add(Goal(System.currentTimeMillis(), n, p, s))
                    } else {
                        g.name = n
                        g.price = p
                        g.saved = s
                    }
                    Goals.save(this, goals)
                    render()
                }
            }
            .setNegativeButton("Скасувати", null)
        if (g != null) {
            b.setNeutralButton("Видалити") { _, _ ->
                goals.removeAll { it.id == g.id }
                Goals.save(this, goals)
                render()
            }
        }
        b.show()
    }
}
