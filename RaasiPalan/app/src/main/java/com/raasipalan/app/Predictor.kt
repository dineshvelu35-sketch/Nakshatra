package com.raasipalan.app

import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/** Builds the offline database once (first launch). Change START_YEAR/END_YEAR to move the 25-year window. */
object Predictor {
    const val START_YEAR = 2025
    const val END_YEAR = 2049
    val START: LocalDate = LocalDate.of(START_YEAR, 1, 1)
    val END: LocalDate = LocalDate.of(END_YEAR, 12, 31)

    fun clamp(d: LocalDate): LocalDate = if (d.isBefore(START)) START else if (d.isAfter(END)) END else d
    fun clampYm(m: YearMonth): YearMonth = if (m.year < START_YEAR) YearMonth.of(START_YEAR, 1) else if (m.year > END_YEAR) YearMonth.of(END_YEAR, 12) else m
    fun dayId(d: LocalDate): Int = ChronoUnit.DAYS.between(START, d).toInt() * 12
    fun monthId(m: YearMonth): Int = 1_000_000 + ((m.year - START_YEAR) * 12 + m.monthValue - 1) * 12

    private fun mix(a: Int, b: Int, c: Int): Int {
        var x = (a * 73856093) xor (b * 19349663) xor (c * 83492791)
        x = x xor (x ushr 13); x *= 0x5bd1e995; x = x xor (x ushr 15)
        return x and 0x7fffffff
    }

    private val dayGood = setOf(1, 3, 6, 7, 10, 11)
    private val monthGood = setOf(3, 6, 10, 11)
    private val mid = setOf(2, 5, 9)
    private val jupGood = setOf(2, 5, 7, 9, 11)
    private val satGood = setOf(3, 6, 11)

    private fun build(id: Int, key: Int, r: Int, fast: Int, jup: Int, sat: Int, monthly: Boolean): Pred {
        val hf = (fast - r + 12) % 12 + 1
        var p = if (hf in (if (monthly) monthGood else dayGood)) 2 else if (hf in mid) 1 else 0
        if ((jup - r + 12) % 12 + 1 in jupGood) p++
        if ((sat - r + 12) % 12 + 1 in satGood) p++
        fun ph(c: Int): Int {
            val s = p + (mix(key, r, c) % 3) - 1
            val tone = if (s <= 1) 0 else if (s <= 3) 1 else 2
            return tone * 2 + (mix(key, r, c + 9) and 1)
        }
        return Pred(id, ph(0), ph(1), ph(2), ph(3), ph(4), mix(key, r, 20) % 9 + 1, mix(key, r, 21) % 9, (p + 1).coerceIn(1, 5))
    }

    suspend fun ensure(dao: PredDao, onProgress: (Float) -> Unit) {
        val days = (ChronoUnit.DAYS.between(START, END) + 1).toInt()
        val months = (END_YEAR - START_YEAR + 1) * 12
        if (dao.count() == (days + months) * 12) return
        dao.clear()
        val total = (days + months).toFloat()
        var done = 0
        val buf = ArrayList<Pred>(1300)
        var d = START; var idx = 0
        while (!d.isAfter(END)) {
            val pos = Astro.positions(Astro.jd(d.year, d.monthValue, d.dayOfMonth, 0.5)) // 06:00 IST
            val moon = (pos[Astro.MOON] / 30).toInt(); val jup = (pos[Astro.JUP] / 30).toInt(); val sat = (pos[Astro.SAT] / 30).toInt()
            for (r in 0..11) buf.add(build(idx * 12 + r, idx, r, moon, jup, sat, false))
            idx++; d = d.plusDays(1); done++
            if (buf.size >= 1200) { dao.insertAll(buf.toList()); buf.clear(); onProgress(done / total) }
        }
        var mi = 0
        for (y in START_YEAR..END_YEAR) for (m in 1..12) {
            val pos = Astro.positions(Astro.jd(y, m, 15, 0.5))
            val sun = (pos[Astro.SUN] / 30).toInt(); val jup = (pos[Astro.JUP] / 30).toInt(); val sat = (pos[Astro.SAT] / 30).toInt()
            for (r in 0..11) buf.add(build(1_000_000 + mi * 12 + r, 100000 + mi, r, sun, jup, sat, true))
            mi++; done++
        }
        if (buf.isNotEmpty()) dao.insertAll(buf.toList())
        onProgress(1f)
    }
}
