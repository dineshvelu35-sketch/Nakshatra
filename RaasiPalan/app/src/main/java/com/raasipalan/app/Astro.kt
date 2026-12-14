package com.raasipalan.app

import java.time.LocalDate
import kotlin.math.*

/**
 * Offline sidereal (Lahiri) engine.
 * Sun and planets: JPL Keplerian elements (Standish, 1800-2050 set, J2000 frame), about 0.01-0.3 deg.
 * Moon: Meeus ch. 47 main terms, about 0.02 deg. Rahu/Ketu: mean node.
 * Accurate enough for raasi, nakshatra, pada, lagnam and transit (gochara) dates over 1900-2074.
 */
object Astro {
    private const val AY0 = 23.85306 // Lahiri ayanamsa at J2000
    private class El(val a: Double, val da: Double, val e: Double, val de: Double, val i: Double, val di: Double,
                     val l: Double, val dl: Double, val p: Double, val dp: Double, val n: Double, val dn: Double)

    private val MERCURY = El(0.38709927, 0.00000037, 0.20563593, 0.00001906, 7.00497902, -0.00594749, 252.25032350, 149472.67411175, 77.45779628, 0.16047689, 48.33076593, -0.12534081)
    private val VENUS = El(0.72333566, 0.00000390, 0.00677672, -0.00004107, 3.39467605, -0.00078890, 181.97909950, 58517.81538729, 131.60246718, 0.00268329, 76.67984255, -0.27769418)
    private val EARTH = El(1.00000261, 0.00000562, 0.01671123, -0.00004392, -0.00001531, -0.01294668, 100.46457166, 35999.37244981, 102.93768193, 0.32327364, 0.0, 0.0)
    private val MARS = El(1.52371034, 0.00001847, 0.09339410, 0.00007882, 1.84969142, -0.00813131, -4.55343205, 19140.30268499, -23.94362959, 0.44441088, 49.55953891, -0.29257343)
    private val JUPITER = El(5.20288700, -0.00011607, 0.04838624, -0.00013253, 1.30439695, -0.00183714, 34.39644051, 3034.74612775, 14.72847983, 0.21252668, 100.47390909, 0.20469106)
    private val SATURN = El(9.53667594, -0.00125060, 0.05386179, -0.00050991, 2.48599187, 0.00193609, 49.95424423, 1222.49362201, 92.59887831, -0.41897216, 113.66242448, -0.28867794)

    // Planet index order used everywhere
    const val SUN = 0; const val MOON = 1; const val MARS_I = 2; const val MERC = 3; const val JUP = 4
    const val VEN = 5; const val SAT = 6; const val RAHU = 7; const val KETU = 8

    private fun norm(x: Double): Double { val r = x % 360.0; return if (r < 0) r + 360.0 else r }
    private fun rad(x: Double) = Math.toRadians(x)

    fun jd(y: Int, m: Int, d: Int, hUT: Double): Double {
        var yy = y; var mm = m
        if (mm <= 2) { yy -= 1; mm += 12 }
        val a = yy / 100; val b = 2 - a + a / 4
        return floor(365.25 * (yy + 4716)) + floor(30.6001 * (mm + 1)) + d + b - 1524.5 + hUT / 24.0
    }

    /** Julian day of a local clock time on a date, for a UTC offset in hours. */
    fun jdLocal(date: LocalDate, hourLocal: Double, tz: Double) = jd(date.year, date.monthValue, date.dayOfMonth, hourLocal - tz)

    fun ayanamsa(jd: Double) = AY0 + 1.39697 * (jd - 2451545.0) / 36525.0

    private fun helio(el: El, t: Double): DoubleArray {
        val a = el.a + el.da * t; val e = el.e + el.de * t; val inc = rad(el.i + el.di * t)
        val l = el.l + el.dl * t; val p = el.p + el.dp * t; val n = el.n + el.dn * t
        var m = norm(l - p); if (m > 180) m -= 360
        val mr = rad(m); var ea = mr + e * sin(mr)
        repeat(12) { ea -= (ea - e * sin(ea) - mr) / (1 - e * cos(ea)) }
        val xp = a * (cos(ea) - e); val yp = a * sqrt(1 - e * e) * sin(ea)
        val w = rad(p - n); val nn = rad(n)
        val x = (cos(w) * cos(nn) - sin(w) * sin(nn) * cos(inc)) * xp + (-sin(w) * cos(nn) - cos(w) * sin(nn) * cos(inc)) * yp
        val y = (cos(w) * sin(nn) + sin(w) * cos(nn) * cos(inc)) * xp + (-sin(w) * sin(nn) + cos(w) * cos(nn) * cos(inc)) * yp
        return doubleArrayOf(x, y)
    }

    // Elements are J2000-frame, so the J2000 ayanamsa gives the sidereal longitude.
    private fun geo(el: El, t: Double, earth: DoubleArray): Double {
        val p = helio(el, t)
        return norm(Math.toDegrees(atan2(p[1] - earth[1], p[0] - earth[0])) - AY0)
    }

    private val MT = listOf(
        intArrayOf(0, 0, 1, 0, 6288774), intArrayOf(2, 0, -1, 0, 1274027), intArrayOf(2, 0, 0, 0, 658314),
        intArrayOf(0, 0, 2, 0, 213618), intArrayOf(0, 1, 0, 0, -185116), intArrayOf(0, 0, 0, 2, -114332),
        intArrayOf(2, 0, -2, 0, 58793), intArrayOf(2, -1, -1, 0, 57066), intArrayOf(2, 0, 1, 0, 53322),
        intArrayOf(2, -1, 0, 0, 45758), intArrayOf(0, 1, -1, 0, -40923), intArrayOf(1, 0, 0, 0, -34720),
        intArrayOf(0, 1, 1, 0, -30383), intArrayOf(2, 0, 0, -2, 15327), intArrayOf(0, 0, 1, 2, -12528),
        intArrayOf(0, 0, 1, -2, 10980), intArrayOf(4, 0, -1, 0, 10675), intArrayOf(0, 0, 3, 0, 10034),
        intArrayOf(4, 0, -2, 0, 8548), intArrayOf(2, 1, -1, 0, -7888), intArrayOf(2, 1, 0, 0, -6766),
        intArrayOf(1, 0, -1, 0, -5163), intArrayOf(1, 1, 0, 0, 4987), intArrayOf(2, -1, 1, 0, 4036),
        intArrayOf(2, 0, 2, 0, 3994), intArrayOf(4, 0, 0, 0, 3861), intArrayOf(2, 0, -3, 0, 3665)
    )

    /** Tropical Moon longitude (mean equinox of date). */
    fun moonTropical(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        val lp = norm(218.3164477 + 481267.88123421 * t)
        val d = rad(norm(297.8501921 + 445267.1114034 * t))
        val m = rad(norm(357.5291092 + 35999.0502909 * t))
        val mp = rad(norm(134.9633964 + 477198.8675055 * t))
        val f = rad(norm(93.2720950 + 483202.0175233 * t))
        val e = 1 - 0.002516 * t
        var s = 0.0
        for (r in MT) {
            var c = r[4].toDouble(); val am = abs(r[1])
            if (am == 1) c *= e else if (am == 2) c *= e * e
            s += c * sin(r[0] * d + r[1] * m + r[2] * mp + r[3] * f)
        }
        s += 3958 * sin(rad(119.75 + 131.849 * t)) + 1962 * sin(rad(lp) - f) + 318 * sin(rad(53.09 + 479264.290 * t))
        return norm(lp + s / 1e6)
    }

    fun moon(jd: Double): Double = norm(moonTropical(jd) - ayanamsa(jd))

    fun sun(jd: Double): Double {
        val e = helio(EARTH, (jd - 2451545.0) / 36525.0)
        return norm(Math.toDegrees(atan2(e[1], e[0])) + 180 - AY0)
    }

    /** Sidereal longitudes (degrees) for Sun, Moon, Mars, Mercury, Jupiter, Venus, Saturn, Rahu, Ketu. */
    fun positions(jd: Double): DoubleArray {
        val t = (jd - 2451545.0) / 36525.0
        val ay = ayanamsa(jd)
        val e = helio(EARTH, t)
        val r = DoubleArray(9)
        r[SUN] = norm(Math.toDegrees(atan2(e[1], e[0])) + 180 - AY0)
        r[MOON] = norm(moonTropical(jd) - ay)
        r[MARS_I] = geo(MARS, t, e)
        r[MERC] = geo(MERCURY, t, e)
        r[JUP] = geo(JUPITER, t, e)
        r[VEN] = geo(VENUS, t, e)
        r[SAT] = geo(SATURN, t, e)
        r[RAHU] = norm(125.0445479 - 1934.1362891 * t - ay)
        r[KETU] = norm(r[RAHU] + 180)
        return r
    }

    fun sign(lon: Double): Int = (lon / 30.0).toInt().coerceIn(0, 11)
    fun nakshatra(lon: Double): Int = (lon / (360.0 / 27)).toInt().coerceIn(0, 26)

    /** True for planets moving backwards (vakra). Rahu/Ketu are always retrograde; Sun/Moon never. */
    fun retrograde(jd: Double): BooleanArray {
        val a = positions(jd - 0.5); val b = positions(jd + 0.5)
        return BooleanArray(9) { i ->
            when (i) { SUN, MOON -> false; RAHU, KETU -> true; else -> ((b[i] - a[i] + 540) % 360 - 180) < 0 }
        }
    }

    /** Finds when the Moon's sign changes between jd0 and jd1 (less than 2.5 days apart). Null if it does not. */
    fun moonSignChange(jd0: Double, jd1: Double): Double? {
        val s0 = sign(moon(jd0))
        if (sign(moon(jd1)) == s0) return null
        var lo = jd0; var hi = jd1
        repeat(30) { val mid = (lo + hi) / 2; if (sign(moon(mid)) == s0) lo = mid else hi = mid }
        return hi
    }

    fun ascendant(jd: Double, lonEast: Double, lat: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        val gmst = norm(280.46061837 + 360.98564736629 * (jd - 2451545.0) + 0.000387933 * t * t)
        val th = rad(norm(gmst + lonEast))
        val eps = rad(23.4392911 - 0.0130042 * t)
        val phi = rad(lat)
        val asc = Math.toDegrees(atan2(cos(th), -(sin(th) * cos(eps) + tan(phi) * sin(eps))))
        return norm(asc - ayanamsa(jd))
    }

    // Vimshottari: nakshatra lords from Ashwini, and their years
    val DL = intArrayOf(KETU, VEN, SUN, MOON, MARS_I, RAHU, JUP, SAT, MERC)
    val DY = intArrayOf(7, 20, 6, 10, 7, 18, 16, 19, 17)

    class Period(val lord: Int, val start: LocalDate, val end: LocalDate)
    class Dasha(val lord: Int, val start: LocalDate, val end: LocalDate, val bhukti: List<Period>)
    class Jaatha(val asc: Double, val pl: DoubleArray, val retro: BooleanArray, val nak: Int, val pada: Int, val dasha: List<Dasha>)

    private fun addYears(d: LocalDate, yrs: Double): LocalDate = d.plusDays(round(yrs * 365.25).toLong())

    fun compute(date: LocalDate, hourLocal: Double, tz: Double, lat: Double, lon: Double): Jaatha {
        val jd = jdLocal(date, hourLocal, tz)
        val pl = positions(jd)
        val nl = 360.0 / 27
        val moon = pl[MOON]
        val nak = nakshatra(moon)
        val frac = (moon % nl) / nl // part of the birth nakshatra already passed
        val pada = ((moon % nl) / (nl / 4)).toInt().coerceIn(0, 3) + 1
        val first = nak % 9
        // The first dasha is treated as having started before birth, so bhukti dates line up.
        val virtualStart = addYears(date, -DY[first] * frac)
        val out = ArrayList<Dasha>()
        var start = virtualStart
        for (k in 0 until 9) {
            val i = (first + k) % 9
            val end = addYears(start, DY[i].toDouble())
            val bh = ArrayList<Period>()
            var bs = start
            for (q in 0 until 9) {
                val j = (i + q) % 9
                val be = if (q == 8) end else addYears(bs, DY[i] * DY[j] / 120.0)
                bh.add(Period(DL[j], bs, be)); bs = be
            }
            out.add(Dasha(DL[i], if (k == 0) date else start, end, bh))
            start = end
        }
        return Jaatha(ascendant(jd, lon, lat), pl, retrograde(jd), nak, pada, out)
    }
}
