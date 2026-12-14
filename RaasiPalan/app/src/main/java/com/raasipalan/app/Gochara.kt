package com.raasipalan.app

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneOffset

/**
 * Raasi palan worked out only from real planetary positions, using classical gochara (transit) rules
 * counted from the Moon sign (Janma raasi). There is no random element: the same sky gives the same reading.
 *
 * Daily: Moon's house at 06:00 local time (plus waxing/waning), Jupiter, Saturn, Rahu, Venus, Mars, vedha.
 * Monthly: Sun's house for most of the month, plus the slower planets. Covers 2025-2074.
 */
object Gochara {
    const val START_YEAR = 2025
    const val END_YEAR = 2074
    val START: LocalDate = LocalDate.of(START_YEAR, 1, 1)
    val END: LocalDate = LocalDate.of(END_YEAR, 12, 31)
    fun clamp(d: LocalDate): LocalDate = if (d.isBefore(START)) START else if (d.isAfter(END)) END else d
    fun clampYm(m: YearMonth): YearMonth = if (m.year < START_YEAR) YearMonth.of(START_YEAR, 1) else if (m.year > END_YEAR) YearMonth.of(END_YEAR, 12) else m

    const val GEN = 0; const val CAR = 1; const val FIN = 2; const val LOVE = 3; const val HEA = 4

    /** House (1-12) of a planet's sign counted from the raasi. */
    fun house(planetSign: Int, raasi: Int) = (planetSign - raasi + 12) % 12 + 1

    // Classical favourable houses from the Moon sign
    private val GOOD = arrayOf(
        setOf(3, 6, 10, 11),             // Sun
        setOf(1, 3, 6, 7, 10, 11),       // Moon
        setOf(3, 6, 11),                 // Mars
        setOf(2, 4, 6, 8, 10, 11),       // Mercury
        setOf(2, 5, 7, 9, 11),           // Jupiter
        setOf(1, 2, 3, 4, 5, 8, 9, 11, 12), // Venus
        setOf(3, 6, 11),                 // Saturn
        setOf(3, 6, 11), setOf(3, 6, 11) // Rahu, Ketu
    )
    // Vedha (obstruction): a good house -> the house that cancels it if another planet stands there
    private val VEDHA: Array<Map<Int, Int>> = arrayOf(
        mapOf(3 to 9, 6 to 12, 10 to 4, 11 to 5),
        mapOf(1 to 5, 3 to 9, 6 to 12, 7 to 2, 10 to 4, 11 to 8),
        mapOf(3 to 12, 6 to 9, 11 to 5),
        mapOf(2 to 5, 4 to 3, 6 to 9, 8 to 1, 10 to 8, 11 to 12),
        mapOf(2 to 12, 5 to 4, 7 to 3, 9 to 10, 11 to 8),
        emptyMap(),
        mapOf(3 to 12, 6 to 9, 11 to 5),
        emptyMap(), emptyMap()
    )

    fun isGood(planet: Int, h: Int) = h in GOOD[planet]

    /** True when the good transit of [planet] is obstructed. Sun-Saturn and Moon-Mercury do not obstruct each other. */
    fun vedha(planet: Int, raasi: Int, signs: IntArray): Boolean {
        val h = house(signs[planet], raasi)
        val vh = VEDHA[planet][h] ?: return false
        for (o in Astro.SUN..Astro.SAT) {
            if (o == planet) continue
            if (setOf(planet, o) == setOf(Astro.SUN, Astro.SAT) || setOf(planet, o) == setOf(Astro.MOON, Astro.MERC)) continue
            if (house(signs[o], raasi) == vh) return true
        }
        return false
    }

    /** +1 favourable, -1 unfavourable, 0 favourable-but-obstructed. */
    private fun g(planet: Int, raasi: Int, signs: IntArray): Int {
        val h = house(signs[planet], raasi)
        return if (!isGood(planet, h)) -1 else if (vedha(planet, raasi, signs)) 0 else 1
    }

    // Saturn status from the Moon sign
    const val SAT_GOOD = 0; const val SADE1 = 1; const val SADE2 = 2; const val SADE3 = 3
    const val ASHTAMA = 4; const val ARDHA = 5; const val KANDAKA = 6; const val SAT_NEUTRAL = 7
    fun saturnStatus(satHouse: Int) = when (satHouse) {
        3, 6, 11 -> SAT_GOOD; 12 -> SADE1; 1 -> SADE2; 2 -> SADE3; 8 -> ASHTAMA; 4 -> ARDHA; 7, 10 -> KANDAKA; else -> SAT_NEUTRAL
    }

    // Weekday lords (Mon..Sun) and natural friendships, for lucky number/colour
    private val RAASI_LORD = intArrayOf(Astro.MARS_I, Astro.VEN, Astro.MERC, Astro.MOON, Astro.SUN, Astro.MERC, Astro.VEN, Astro.MARS_I, Astro.JUP, Astro.SAT, Astro.SAT, Astro.JUP)
    private val FRIENDS = mapOf(
        Astro.SUN to setOf(Astro.MOON, Astro.MARS_I, Astro.JUP), Astro.MOON to setOf(Astro.SUN, Astro.MERC),
        Astro.MARS_I to setOf(Astro.SUN, Astro.MOON, Astro.JUP), Astro.MERC to setOf(Astro.SUN, Astro.VEN),
        Astro.JUP to setOf(Astro.SUN, Astro.MOON, Astro.MARS_I), Astro.VEN to setOf(Astro.MERC, Astro.SAT),
        Astro.SAT to setOf(Astro.MERC, Astro.VEN)
    )
    fun dayLord(d: LocalDate) = when (d.dayOfWeek!!) {
        DayOfWeek.SUNDAY -> Astro.SUN; DayOfWeek.MONDAY -> Astro.MOON; DayOfWeek.TUESDAY -> Astro.MARS_I
        DayOfWeek.WEDNESDAY -> Astro.MERC; DayOfWeek.THURSDAY -> Astro.JUP; DayOfWeek.FRIDAY -> Astro.VEN; DayOfWeek.SATURDAY -> Astro.SAT
    }
    val LUCKY_NUM = mapOf(Astro.SUN to 1, Astro.MOON to 2, Astro.JUP to 3, Astro.MERC to 5, Astro.VEN to 6, Astro.SAT to 8, Astro.MARS_I to 9)
    /** Index into L.COLOUR: Red, Green, Blue, Yellow, White, Orange, Pink, Purple, Black */
    val LUCKY_COL = mapOf(Astro.SUN to 5, Astro.MOON to 4, Astro.MARS_I to 0, Astro.MERC to 1, Astro.JUP to 3, Astro.VEN to 6, Astro.SAT to 2)
    fun raasiLord(r: Int) = RAASI_LORD[r]

    /** A text line: key into Texts plus arguments for {0}, {1}... */
    class Line(val key: String, val args: List<Any> = emptyList())

    /** An alert chip: [kind] is a Texts key; args may hold planet ids (P), signs (S), dates, times or numbers. */
    class Alert(val key: String, val args: List<Arg> = emptyList(), val warn: Boolean = false)
    sealed class Arg { class P(val p: Int) : Arg(); class S(val s: Int) : Arg(); class D(val d: LocalDate) : Arg(); class T(val hhmm: String) : Arg(); class N(val n: Int) : Arg(); class Txt(val t: String) : Arg() }

    class Reading(
        val raasi: Int, val stars: Int, val lines: List<List<Line>>, val alerts: List<Alert>,
        val keyPlanet: Int, val keyHouse: Int, val luckyPlanet: Int, val score: Double = 0.0
    )

    class Sky(val pos: DoubleArray, val signs: IntArray, val moonNak: Int, val waxing: Boolean)

    private fun sky(jd: Double): Sky {
        val p = Astro.positions(jd)
        val s = IntArray(9) { Astro.sign(p[it]) }
        return Sky(p, s, Astro.nakshatra(p[Astro.MOON]), (p[Astro.MOON] - p[Astro.SUN] + 360) % 360 < 180)
    }

    private fun hhmm(jd: Double, tz: Double): String {
        val ms = ((jd - 2440587.5) * 86400000.0).toLong()
        val t = LocalDateTime.ofInstant(Instant.ofEpochMilli(ms + (tz * 3600000).toLong()), ZoneOffset.UTC)
        return "%02d:%02d".format(t.hour, t.minute)
    }

    private val MOON_VAL = intArrayOf(0, 1, -1, 2, -1, -1, 2, 1, -3, -1, 2, 3, -2) // index = house
    private val SUN_VAL = intArrayOf(0, -1, -1, 2, -1, -1, 2, -1, -2, -1, 2, 3, -2)

    private fun stars(score: Double) = when {
        score <= -2.75 -> 1; score <= -1.25 -> 2; score <= 0.25 -> 3; score <= 1.75 -> 4; else -> 5
    }

    private fun saturnLines(st: Int): Pair<Line?, Line> {
        val gen = when (st) {
            SAT_GOOD -> "gSatGood"; SADE1 -> "gSade1"; SADE2 -> "gSade2"; SADE3 -> "gSade3"
            ASHTAMA -> "gAshtama"; ARDHA -> "gArdha"; KANDAKA -> "gKandaka"; else -> null
        }
        val car = when (st) {
            SAT_GOOD -> "cSatGood"; SADE1, SADE2, SADE3 -> "cSade"; ASHTAMA, ARDHA -> "cHard"; KANDAKA -> "cKandaka"; else -> "cNeutral"
        }
        return Pair(gen?.let { Line(it) }, Line(car))
    }

    private fun statusAlert(st: Int): Alert? = when (st) {
        SADE1 -> Alert("sSade1", warn = true); SADE2 -> Alert("sSade2", warn = true); SADE3 -> Alert("sSade3", warn = true)
        ASHTAMA -> Alert("sAshtama", warn = true); ARDHA -> Alert("sArdha", warn = true); KANDAKA -> Alert("sKandaka", warn = true)
        SAT_GOOD -> Alert("sSatGood"); else -> null
    }

    /** Second lines that come from the slow planets; shared by daily and monthly readings. */
    private fun slowLines(r: Int, s: IntArray): Array<MutableList<Line>> {
        val out = Array(5) { mutableListOf<Line>() }
        val st = saturnStatus(house(s[Astro.SAT], r))
        val (sg, sc) = saturnLines(st)
        sg?.let { out[GEN].add(it) }
        out[GEN].add(Line(if (g(Astro.JUP, r, s) > 0) "gJupGood" else "gJupBad"))
        out[CAR].add(sc)
        out[FIN].add(Line(when {
            g(Astro.RAHU, r, s) > 0 -> "fRahu"; g(Astro.JUP, r, s) > 0 -> "fJupGood"; else -> "fJupBad"
        }))
        out[LOVE].add(Line(if (isGood(Astro.VEN, house(s[Astro.VEN], r))) "lVenGood" else "lVenBad"))
        val mh = house(s[Astro.MARS_I], r)
        out[HEA].add(Line(when { isGood(Astro.MARS_I, mh) -> "hMarsGood"; mh == 1 || mh == 8 -> "hMarsHard"; else -> "hMarsMild" }))
        return out
    }

    private fun slowScore(r: Int, s: IntArray): Double {
        val st = saturnStatus(house(s[Astro.SAT], r))
        val sat = when (st) { SAT_GOOD -> 1.0; ASHTAMA, SADE2 -> -1.0; SADE1, SADE3, ARDHA -> -0.5; else -> 0.0 }
        return 0.75 * g(Astro.JUP, r, s) + sat + 0.5 * maxOf(0, g(Astro.RAHU, r, s))
    }

    /** Daily reading for all 12 raasis. [tz] is the device UTC offset in hours; the day is judged at 06:00 local. */
    fun daily(date: LocalDate, tz: Double): List<Reading> {
        val jd0 = Astro.jdLocal(date, 6.0, tz)
        val a = sky(jd0); val b = sky(jd0 + 1)
        val change = Astro.moonSignChange(jd0, jd0 + 1)
        val changeTime = change?.let { hhmm(it, tz) }
        val lord = dayLord(date)
        return (0..11).map { r ->
            val s = a.signs
            val mh = house(s[Astro.MOON], r)
            val moonG = isGood(Astro.MOON, mh); val moonV = moonG && vedha(Astro.MOON, r, s)
            val lines = slowLines(r, s)
            val main = listOf(
                Line("dg$mh" + if (a.waxing) "s" else "k"), Line("dc$mh"), Line("df$mh"), Line("dl$mh"), Line("dh$mh")
            )
            val all = List(5) { c -> mutableListOf(main[c]).apply { if (c == GEN && moonV) add(Line("vedha")); addAll(lines[c]) } }

            val alerts = ArrayList<Alert>()
            val nextMh = house(b.signs[Astro.MOON], r)
            if (mh == 8 && change == null) alerts.add(Alert("aChandra", warn = true))
            if (change != null) {
                if (mh == 8) alerts.add(Alert("aChandraUntil", listOf(Arg.T(changeTime!!)), warn = true))
                else if (nextMh == 8) alerts.add(Alert("aChandraFrom", listOf(Arg.T(changeTime!!)), warn = true))
                alerts.add(Alert("aMoonEnters", listOf(Arg.S(b.signs[Astro.MOON]), Arg.T(changeTime!!), Arg.N(nextMh))))
            }
            for (p in intArrayOf(Astro.JUP, Astro.SAT, Astro.RAHU)) if (a.signs[p] != b.signs[p])
                alerts.add(Alert("aPeyarchiToday", listOf(Arg.P(p), Arg.S(b.signs[p]), Arg.N(house(b.signs[p], r)))))
            statusAlert(saturnStatus(house(s[Astro.SAT], r)))?.let { alerts.add(it) }

            var mv = MOON_VAL[mh].toDouble(); if (moonV) mv = 0.0
            if (!a.waxing && mv > 0) mv -= 0.5
            val score = mv + slowScore(r, s)
            val rl = RAASI_LORD[r]
            val lucky = if (lord == rl || lord in (FRIENDS[rl] ?: emptySet())) lord else rl
            Reading(r, stars(score), all, alerts, Astro.MOON, mh, lucky, score)
        }
    }

    /** Monthly reading for all 12 raasis. */
    fun monthly(ym: YearMonth, tz: Double): List<Reading> {
        val days = ym.lengthOfMonth()
        val skies = (1..days + 1).map { sky(Astro.jdLocal(ym.atDay(1).plusDays((it - 1).toLong()), 6.0, tz)) }
        // Sun sign for most of the month
        val sunSign = skies.take(days).groupingBy { it.signs[Astro.SUN] }.eachCount().maxByOrNull { it.value }!!.key
        val mid = skies[14]
        // Sign changes during the month (Sun = solar month start; Jupiter, Saturn, Rahu = peyarchi)
        data class Ch(val p: Int, val day: LocalDate, val sign: Int)
        val changes = ArrayList<Ch>()
        for (i in 1..days) for (p in intArrayOf(Astro.SUN, Astro.JUP, Astro.SAT, Astro.RAHU))
            if (skies[i].signs[p] != skies[i - 1].signs[p]) changes.add(Ch(p, ym.atDay(1).plusDays(i.toLong()), skies[i].signs[p]))

        return (0..11).map { r ->
            val s = mid.signs
            val sh = house(sunSign, r)
            val lines = slowLines(r, s)
            val gv = g(Astro.SUN, r, s.copyOf().also { it[Astro.SUN] = sunSign })
            val fin = 1.0 * g(Astro.JUP, r, s) + 0.5 * g(Astro.MERC, r, s) + (if (sh == 2 || sh == 12) -1 else if (sh == 11 || sh == 3) 1 else 0)
            val love = 1.0 * g(Astro.VEN, r, s) + 0.5 * g(Astro.JUP, r, s) + (if (sh == 7) -0.5 else 0.0)
            val hea = 1.0 * g(Astro.MARS_I, r, s) + (if (sh == 1 || sh == 8) -1 else if (sh == 6 || sh == 11) 1 else 0) +
                (if (house(s[Astro.SAT], r) in setOf(1, 8)) -1 else 0)
            fun tone(x: Double) = if (x <= -1) 0 else if (x < 1) 1 else 2
            val main = listOf(Line("mg$sh"), Line("mc$sh"), Line("mf${tone(fin)}"), Line("ml${tone(love)}"), Line("mh${tone(hea)}"))
            val all = List(5) { c -> mutableListOf(main[c]).apply { if (c == GEN && gv == 0) add(Line("vedha")); addAll(lines[c]) } }

            val alerts = ArrayList<Alert>()
            // Chandrashtamam days this month
            val cd = (1..days).filter { house(skies[it - 1].signs[Astro.MOON], r) == 8 }
            if (cd.isNotEmpty()) alerts.add(Alert("aChandraDays", listOf(Arg.Txt(ranges(cd))), warn = true))
            for (c in changes) {
                if (c.p == Astro.SUN) alerts.add(Alert("aSunEnters", listOf(Arg.S(c.sign), Arg.D(c.day))))
                else alerts.add(Alert("aPeyarchiOn", listOf(Arg.P(c.p), Arg.S(c.sign), Arg.D(c.day), Arg.N(house(c.sign, r)))))
            }
            statusAlert(saturnStatus(house(s[Astro.SAT], r)))?.let { alerts.add(it) }

            var sv = SUN_VAL[sh].toDouble(); if (gv == 0) sv = 0.0
            val score = sv + slowScore(r, s) + 0.5 * g(Astro.VEN, r, s) + 0.5 * g(Astro.MARS_I, r, s)
            Reading(r, stars(score), all, alerts, Astro.SUN, sh, RAASI_LORD[r])
        }
    }

    /** 3,4,5,30,31 -> "3–5, 30–31" */
    fun ranges(d: List<Int>): String {
        val out = ArrayList<String>(); var i = 0
        while (i < d.size) {
            var j = i; while (j + 1 < d.size && d[j + 1] == d[j] + 1) j++
            out.add(if (j == i) "${d[i]}" else "${d[i]}–${d[j]}"); i = j + 1
        }
        return out.joinToString(", ")
    }

    /** Device UTC offset in hours for a date. */
    fun tzHours(date: LocalDate, zone: java.time.ZoneId = java.time.ZoneId.systemDefault()): Double =
        zone.rules.getOffset(date.atTime(6, 0)).totalSeconds / 3600.0

}
