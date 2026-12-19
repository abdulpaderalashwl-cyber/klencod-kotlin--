package com.wealthacademy.app.data
import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.*

object Store {
    private lateinit var sp: SharedPreferences
    var name by mutableStateOf("")
    var points by mutableStateOf(0)
    var done by mutableStateOf(setOf<String>())
    var cash by mutableStateOf(10000.0)
    var holdings by mutableStateOf(mapOf<String, Int>())
    var step by mutableStateOf(0)
    var scenario by mutableStateOf(0)
    var log by mutableStateOf(listOf<String>())
    var hist by mutableStateOf(listOf(10000.0))

    fun init(c: Context) {
        sp = c.getSharedPreferences("wa", Context.MODE_PRIVATE)
        name = sp.getString("name", "") ?: ""
        points = sp.getInt("points", 0)
        done = (sp.getString("done", "") ?: "").split(",").filter { it.isNotBlank() }.toSet()
        cash = sp.getString("cash", "10000")?.toDoubleOrNull() ?: 10000.0
        holdings = (sp.getString("hold", "") ?: "").split(";").filter { it.contains(":") }
            .associate { val p = it.split(":"); p[0] to (p[1].toIntOrNull() ?: 0) }
        step = sp.getInt("step", 0)
        scenario = sp.getInt("scenario", 0)
        log = (sp.getString("log", "") ?: "").split("|").filter { it.isNotBlank() }
        hist = (sp.getString("hist", "") ?: "").split(",").mapNotNull { it.toDoubleOrNull() }.ifEmpty { listOf(10000.0) }
    }

    fun save() {
        sp.edit().putString("name", name).putInt("points", points).putString("done", done.joinToString(","))
            .putString("cash", cash.toString()).putString("hold", holdings.entries.joinToString(";") { "${it.key}:${it.value}" })
            .putInt("step", step).putInt("scenario", scenario).putString("log", log.take(50).joinToString("|"))
            .putString("hist", hist.joinToString(",")).apply()
    }

    fun fmt(d: Double) = "%,.2f".format(d)
    fun price(a: Asset) = Content.price(a, scenario, step)
    fun total() = cash + Content.assets.sumOf { (holdings[it.symbol] ?: 0) * price(it) }

    fun complete(id: String) { if (id !in done) { done = done + id; points += 10; save() } }

    fun buy(a: Asset): String? {
        val p = price(a)
        if (p > cash) return "الرصيد الافتراضي غير كافٍ"
        cash -= p; holdings = holdings + (a.symbol to ((holdings[a.symbol] ?: 0) + 1))
        log = listOf("شراء 1 ${a.name} بسعر ${fmt(p)}") + log; save(); return null
    }

    fun sell(a: Asset): String? {
        val q = holdings[a.symbol] ?: 0
        if (q <= 0) return "لا تملك هذا الأصل"
        val p = price(a)
        cash += p; holdings = holdings + (a.symbol to (q - 1))
        log = listOf("بيع 1 ${a.name} بسعر ${fmt(p)}") + log; save(); return null
    }

    fun next() { if (step < Content.MAX_STEP) { step++; hist = hist + total(); save() } }

    fun resetSim(sc: Int) {
        cash = 10000.0; holdings = emptyMap(); step = 0; scenario = sc; log = emptyList(); hist = listOf(10000.0); save()
    }
}
