package com.example.phonebreak

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Goal(val id: Long, var name: String, var price: Long, var saved: Long)

object Goals {
    fun load(c: Context): MutableList<Goal> {
        val list = mutableListOf<Goal>()
        try {
            val arr = JSONArray(Prefs.getStr(c, "goals", "[]"))
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(Goal(o.getLong("id"), o.getString("name"), o.getLong("price"), o.getLong("saved")))
            }
        } catch (_: Exception) {
        }
        return list
    }

    fun save(c: Context, list: List<Goal>) {
        val arr = JSONArray()
        for (g in list) {
            arr.put(
                JSONObject()
                    .put("id", g.id)
                    .put("name", g.name)
                    .put("price", g.price)
                    .put("saved", g.saved)
            )
        }
        Prefs.setStr(c, "goals", arr.toString())
    }
}
