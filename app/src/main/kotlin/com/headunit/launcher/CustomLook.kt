package com.headunit.launcher

import org.json.JSONArray
import org.json.JSONObject

/**
 * The Custom map theme (Settings > Map style > Colours > Custom): a theme it starts from ([PreferenceKeys.CUSTOM_BASE]) with a few
 * of its colours changed, separately for day and night. An untouched part keeps the starting theme's colour, so a new Custom looks
 * exactly like the theme you had. Themes can be saved under a name and picked again later.
 */
object CustomLook {
    /** A part of the map that can have its own colour: key, name, what it covers, and Mapbox's settings for it. */
    class Part(val key: String, val name: String, val sub: String, val config: List<String>)

    val parts = listOf(
        Part("land", "Ground", "Land, between everything", listOf("colorLand")),
        Part("water", "Water", "Sea, rivers, lakes", listOf("colorWater")),
        Part("green", "Parks and grass", "Parks, woods, fields", listOf("colorGreenspace")),
        Part("roads", "Roads", "Ordinary roads", listOf("colorRoads")),
        Part("main", "Main roads and motorways", "A roads, dual carriageways, motorways", listOf("colorTrunks", "colorMotorways")),
        Part("buildings", "Buildings", "Mapbox's buildings, detailed fronts and all", listOf("colorBuildings")),
    )

    /** One of day or night: part key to "#RRGGBB" (a part not here keeps the theme's colour), and the route line's colour. */
    data class Spec(val colours: Map<String, String> = emptyMap(), val route: String? = null) {
        val isEmpty: Boolean get() = colours.isEmpty() && route == null
        fun toJson(): String = JSONObject().apply {
            put("colours", JSONObject(colours as Map<*, *>))
            route?.let { put("route", it) }
        }.toString()
    }

    fun parse(json: String?): Spec {
        if (json.isNullOrBlank()) return Spec()
        return try {
            val o = JSONObject(json)
            val cols = HashMap<String, String>()
            o.optJSONObject("colours")?.let { c -> for (k in c.keys()) { val v = c.optString(k); if (validHex(v)) cols[k] = v } }
            Spec(cols, o.optString("route").takeIf { validHex(it) })
        } catch (e: Exception) { Spec() }
    }

    fun validHex(s: String?): Boolean = s != null && Regex("^#[0-9A-Fa-f]{6}$").matches(s)
    fun hex(c: Int): String = String.format("#%06X", c and 0xFFFFFF)
    /** Converts "#RRGGBB" to the ARGB Long Compose's [androidx.compose.ui.graphics.Color] accepts. */
    fun colorLong(hex: String): Long = 0xFF000000L or hex.removePrefix("#").toLong(16)

    /** A saved theme. */
    class Saved(val name: String, val base: String, val day: String, val night: String, val width: Int)

    fun saved(prefs: Prefs): List<Saved> = try {
        val a = JSONArray(prefs.s(PreferenceKeys.CUSTOM_SAVED, "[]"))
        (0 until a.length()).mapNotNull { i ->
            val o = a.optJSONObject(i) ?: return@mapNotNull null
            Saved(o.optString("name").ifBlank { "My theme" }, o.optString("base", "mapbox"), o.optString("day"), o.optString("night"), o.optInt("width", 100))
        }
    } catch (e: Exception) { emptyList() }

    private fun store(prefs: Prefs, list: List<Saved>) {
        val a = JSONArray()
        for (s in list) a.put(JSONObject().put("name", s.name).put("base", s.base).put("day", s.day).put("night", s.night).put("width", s.width))
        prefs.put(PreferenceKeys.CUSTOM_SAVED, a.toString())
    }

    /** Saves the Custom theme as it is now under [name] (replacing one of the same name). Up to 12. */
    fun saveCurrent(prefs: Prefs, name: String) {
        val n = name.trim().take(30).ifBlank { "My theme" }
        val s = Saved(n, prefs.s(PreferenceKeys.CUSTOM_BASE, "mapbox"), prefs.s(PreferenceKeys.CUSTOM_DAY, ""), prefs.s(PreferenceKeys.CUSTOM_NIGHT, ""),
            prefs.i(PreferenceKeys.CUSTOM_ROUTE_W, 100))
        store(prefs, (saved(prefs).filter { !it.name.equals(n, true) } + s).takeLast(12))
    }

    /** Makes saved theme [s] the Custom theme, and switches to it. */
    fun use(prefs: Prefs, s: Saved) {
        prefs.put(PreferenceKeys.CUSTOM_BASE, s.base)
        prefs.put(PreferenceKeys.CUSTOM_DAY, s.day)
        prefs.put(PreferenceKeys.CUSTOM_NIGHT, s.night)
        prefs.put(PreferenceKeys.CUSTOM_ROUTE_W, s.width)
        prefs.put(PreferenceKeys.MAP_COLOURS, "custom")
    }

    fun delete(prefs: Prefs, name: String) = store(prefs, saved(prefs).filter { it.name != name })

    /** A built-in theme, ready to use: what it starts from and its own colours, day and night. */
    class Preset(val id: String, val name: String, val base: String, val day: Spec, val night: Spec, val width: Int = 100)

    val presets = listOf(
        Preset("vicecity", "Vice City", "mapbox",
            day = Spec(mapOf(
                "land" to "#F2D9C4",
                "water" to "#2FB9CF",
                "green" to "#5FC98E",
                "roads" to "#FFFFFF",
                "main" to "#E8447F",
                "buildings" to "#E9C8DC"
            ), route = "#00B8A9"),
            night = Spec(mapOf(
                "land" to "#221A3E",
                "water" to "#0D1F4E",
                "green" to "#1E3A4C",
                "roads" to "#2E2547",
                "main" to "#FF3E8F",
                "buildings" to "#4A3273"
            ), route = "#22D3EE")
        ),
        Preset("nightcity", "Night City", "mapbox",
            day = Spec(mapOf(
                "land" to "#C2D8D2",
                "water" to "#1B7F93",
                "green" to "#2E9470",
                "roads" to "#F0F4F2",
                "main" to "#F5C518",
                "buildings" to "#9FB8BC"
            ), route = "#19C6D8"),
            night = Spec(mapOf(
                "land" to "#0A1A20",
                "water" to "#05272E",
                "green" to "#0C3328",
                "roads" to "#14262C",
                "main" to "#F5E050",
                "buildings" to "#17323C"
            ), route = "#FCEE0A")
        ),
        Preset("blueprint", "Blueprint", "mapbox",
            day = Spec(mapOf(
                "land" to "#123B66",
                "water" to "#2A6FA8",
                "green" to "#1B5E8C",
                "roads" to "#EAF2F8",
                "main" to "#FFFFFF",
                "buildings" to "#17466F"
            ), route = "#7FD8FF"),
            night = Spec(mapOf(
                "land" to "#0A1F3D",
                "water" to "#123A63",
                "green" to "#0E2C4E",
                "roads" to "#D8E6F4",
                "main" to "#FFFFFF",
                "buildings" to "#0D2A4C"
            ), route = "#7FD8FF")
        ),
        Preset("noir", "Noir", "mapbox",
            day = Spec(mapOf(
                "land" to "#EDEDED",
                "water" to "#B8B8B8",
                "green" to "#C8C8C8",
                "roads" to "#2A2A2A",
                "main" to "#111111",
                "buildings" to "#D0D0D0"
            ), route = "#C8102E"),
            night = Spec(mapOf(
                "land" to "#141414",
                "water" to "#2E2E2E",
                "green" to "#262626",
                "roads" to "#5A5A5A",
                "main" to "#9A9A9A",
                "buildings" to "#1E1E1E"
            ), route = "#E8323C")
        ),
    )

    val presetIds: Set<String> get() = presets.map { it.id }.toSet()

    fun preset(id: String): Preset? = presets.firstOrNull { it.id == id }

    /** Makes [p] the active theme: the Custom theme with its own colours, switched to. */
    fun applyPreset(prefs: Prefs, p: Preset) {
        prefs.put(PreferenceKeys.CUSTOM_BASE, p.base)
        prefs.put(PreferenceKeys.CUSTOM_DAY, if (p.day.isEmpty) "" else p.day.toJson())
        prefs.put(PreferenceKeys.CUSTOM_NIGHT, if (p.night.isEmpty) "" else p.night.toJson())
        prefs.put(PreferenceKeys.CUSTOM_ROUTE_W, p.width)
        prefs.put(PreferenceKeys.MAP_COLOURS, "custom")
    }

    /** True when the active Custom theme is exactly [p] (for highlighting the preset's card). */
    fun matchesPreset(prefs: Prefs, p: Preset): Boolean =
        prefs.s(PreferenceKeys.CUSTOM_BASE, "mapbox") == p.base &&
            parse(prefs.s(PreferenceKeys.CUSTOM_DAY, "")) == p.day &&
            parse(prefs.s(PreferenceKeys.CUSTOM_NIGHT, "")) == p.night &&
            prefs.i(PreferenceKeys.CUSTOM_ROUTE_W, 100) == p.width
}
