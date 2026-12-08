package dev.arnoldsemase.calculator.ui.ember

import android.content.Context
import dev.arnoldsemase.calculator.engine.StudioEngine
import dev.arnoldsemase.calculator.engine.StudioTemplate
import org.json.JSONArray
import org.json.JSONObject

internal object TemplateStore {
    fun encode(t: StudioTemplate): String = JSONObject().put("format", "ember-template-v1")
        .put("title", t.title).put("fields", JSONArray(t.fields)).put("formula", t.formula).toString(2)
    fun decode(raw: String): StudioTemplate {
        require(raw.length <= 16384) { "Template is too large." }
        val obj = JSONObject(raw)
        require(obj.getString("format") == "ember-template-v1") { "Unsupported template format." }
        val fields = obj.getJSONArray("fields")
        require(fields.length() in 1..8) { "Use 1–8 fields." }
        val t = StudioTemplate(obj.getString("title"), List(fields.length()) { fields.getString(it) }, obj.getString("formula"))
        require(StudioEngine.validate(t) == null) { StudioEngine.validate(t) ?: "Invalid template" }
        return t
    }
    fun load(context: Context): List<StudioTemplate> = runCatching {
        val a = JSONArray(context.getSharedPreferences("ember_studio", Context.MODE_PRIVATE).getString("templates", "[]") ?: "[]")
        List(a.length().coerceAtMost(100)) { decode(a.getString(it)) }
    }.getOrDefault(emptyList())
    fun save(context: Context, templates: List<StudioTemplate>) {
        val a = JSONArray(); templates.take(100).forEach { a.put(encode(it)) }
        context.getSharedPreferences("ember_studio", Context.MODE_PRIVATE).edit().putString("templates", a.toString()).apply()
    }
}
