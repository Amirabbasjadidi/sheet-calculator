package com.daryapolymer.sc

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** density is in g/cm³ */
data class Material(val id: Long, val name: String, val density: Double)

val DEFAULT_MATERIALS = listOf(
    Material(1, "نایلکس (HDPE)", 0.95),
    Material(2, "نایلون (PA)", 1.15),
    Material(3, "پلی‌اتیلن سبک (LDPE)", 0.92),
    Material(4, "پلی‌پروپیلن (PP)", 0.90),
    Material(5, "پت (PET)", 1.38),
    Material(6, "پی‌وی‌سی (PVC)", 1.40),
)

class MaterialStore(context: Context) {
    private val prefs = context.getSharedPreferences("sc", Context.MODE_PRIVATE)

    fun load(): List<Material> {
        val json = prefs.getString("materials", null) ?: return DEFAULT_MATERIALS
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { i ->
                arr.getJSONObject(i).run { Material(getLong("id"), getString("name"), getDouble("density")) }
            }
        }.getOrDefault(DEFAULT_MATERIALS).ifEmpty { DEFAULT_MATERIALS }
    }

    fun save(list: List<Material>) {
        val arr = JSONArray()
        list.forEach { arr.put(JSONObject().put("id", it.id).put("name", it.name).put("density", it.density)) }
        prefs.edit().putString("materials", arr.toString()).apply()
    }

    var selectedId: Long
        get() = prefs.getLong("selected", DEFAULT_MATERIALS.first().id)
        set(v) = prefs.edit().putLong("selected", v).apply()
}
