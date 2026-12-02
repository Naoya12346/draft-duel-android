package com.draftduel.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class Settings(
    val sound: Boolean = true,
    val haptics: Boolean = true,
    val timer: Boolean = true,
    val events: Boolean = true,
    val lite: Boolean = false,
    val skin: Int = 0
)

data class HistoryMatch(
    val date: Long,
    val n1: String,
    val n2: String,
    val s1: Int,
    val s2: Int,
    val mode: String,
    val mvp: String
)

object Store {
    private lateinit var sp: SharedPreferences

    fun init(c: Context) {
        sp = c.getSharedPreferences("draft_duel", Context.MODE_PRIVATE)
    }

    private fun put(key: String, value: String) = sp.edit().putString(key, value).apply()
    private fun get(key: String, def: String = ""): String = sp.getString(key, def) ?: def

    fun loadSettings(): Settings = runCatching {
        val o = JSONObject(get("settings", "{}"))
        Settings(
            sound = o.optBoolean("sound", true),
            haptics = o.optBoolean("haptics", true),
            timer = o.optBoolean("timer", true),
            events = o.optBoolean("events", true),
            lite = o.optBoolean("lite", false),
            skin = o.optInt("skin", 0)
        )
    }.getOrElse { Settings() }

    fun saveSettings(s: Settings) {
        put("settings", JSONObject().apply {
            put("sound", s.sound)
            put("haptics", s.haptics)
            put("timer", s.timer)
            put("events", s.events)
            put("lite", s.lite)
            put("skin", s.skin)
        }.toString())
    }

    fun matches(): Int = get("matches", "0").toIntOrNull() ?: 0
    fun coins(): Int = get("coins", "0").toIntOrNull() ?: 0

    fun saveProfile(matches: Int, coins: Int, h2h: List<Int>, achievements: Set<String>) {
        put("matches", matches.toString())
        put("coins", coins.toString())
        put("h2h", JSONArray(h2h).toString())
        put("ach", JSONArray(achievements.toList()).toString())
    }

    fun h2h(): List<Int> = runCatching {
        val a = JSONArray(get("h2h", "[0,0,0]"))
        listOf(a.optInt(0), a.optInt(1), a.optInt(2))
    }.getOrElse { listOf(0, 0, 0) }

    fun achievements(): Set<String> = runCatching {
        val a = JSONArray(get("ach", "[]"))
        (0 until a.length()).map { a.optString(it) }.toSet()
    }.getOrElse { emptySet() }

    fun history(): List<HistoryMatch> = runCatching {
        val a = JSONArray(get("history", "[]"))
        (0 until a.length()).mapNotNull { i ->
            val o = a.optJSONObject(i) ?: return@mapNotNull null
            HistoryMatch(
                o.optLong("date"),
                o.optString("n1"),
                o.optString("n2"),
                o.optInt("s1"),
                o.optInt("s2"),
                o.optString("mode"),
                o.optString("mvp")
            )
        }
    }.getOrElse { emptyList() }

    fun saveHistory(list: List<HistoryMatch>) {
        val arr = JSONArray()
        list.take(40).forEach { m ->
            arr.put(JSONObject().apply {
                put("date", m.date)
                put("n1", m.n1)
                put("n2", m.n2)
                put("s1", m.s1)
                put("s2", m.s2)
                put("mode", m.mode)
                put("mvp", m.mvp)
            })
        }
        put("history", arr.toString())
    }

    fun daily(): Pair<Long, Int> = runCatching {
        val day = get("dailyDay", "0").toLongOrNull() ?: 0L
        val streak = get("dailyStreak", "0").toIntOrNull() ?: 0
        day to streak
    }.getOrElse { 0L to 0 }

    fun saveDaily(day: Long, streak: Int) {
        put("dailyDay", day.toString())
        put("dailyStreak", streak.toString())
    }

    fun excluded(): Set<String> = runCatching {
        val a = JSONArray(get("excluded", "[]"))
        (0 until a.length()).map { a.optString(it) }.toSet()
    }.getOrElse { emptySet() }

    fun saveExcluded(set: Set<String>) {
        put("excluded", JSONArray(set.toList()).toString())
    }

    fun customPlayers(): List<Player> = runCatching {
        val a = JSONArray(get("custom", "[]"))
        (0 until a.length()).mapNotNull { i ->
            val o = a.optJSONObject(i) ?: return@mapNotNull null
            Player(
                o.optString("name"),
                o.optString("pos"),
                o.optInt("ovr"),
                "xx",
                "Custom XI",
                2025,
                false
            )
        }
    }.getOrElse { emptyList() }

    fun saveCustomPlayers(list: List<Player>) {
        val arr = JSONArray()
        list.forEach { p ->
            arr.put(JSONObject().apply {
                put("name", p.name)
                put("pos", p.pos)
                put("ovr", p.ovr)
            })
        }
        put("custom", arr.toString())
    }

    fun tutorialSeen(): Boolean = get("tutorial", "0") == "1"

    fun markTutorialSeen() {
        put("tutorial", "1")
    }

    fun resetAll() {
        sp.edit().clear().apply()
    }
}
