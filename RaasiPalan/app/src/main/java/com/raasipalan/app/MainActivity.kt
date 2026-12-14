package com.raasipalan.app

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class Store(c: Context) {
    private val p = c.getSharedPreferences("raasi", Context.MODE_PRIVATE)
    var lang: Int get() = p.getInt("lang", 1); set(v) { p.edit().putInt("lang", v).apply() }
    var theme: Int get() = p.getInt("theme", 0); set(v) { p.edit().putInt("theme", v).apply() }
    /** The user's own raasi (from the birth chart), or -1. Highlighted on the home screen. */
    var myRaasi: Int get() = p.getInt("myRaasi", -1); set(v) { p.edit().putInt("myRaasi", v).apply() }

    class Birth(val dob: LocalDate, val hh: Int, val mm: Int, val city: String, val lat: String, val lon: String, val tz: String)
    var birth: Birth?
        get() = if (!p.contains("dob")) null else Birth(
            LocalDate.ofEpochDay(p.getLong("dob", 0)), p.getInt("hh", 6), p.getInt("mm", 0),
            p.getString("city", "") ?: "", p.getString("lat", "") ?: "", p.getString("lon", "") ?: "", p.getString("tzs", "") ?: ""
        )
        set(b) {
            if (b == null) return
            p.edit().putLong("dob", b.dob.toEpochDay()).putInt("hh", b.hh).putInt("mm", b.mm).putString("city", b.city)
                .putString("lat", b.lat).putString("lon", b.lon).putString("tzs", b.tz).apply()
        }
}

class City(val name: String, val lat: Double, val lon: Double, val tz: Double)
val CITIES = listOf(
    City("Chennai", 13.0827, 80.2707, 5.5), City("Madurai", 9.9252, 78.1198, 5.5), City("Coimbatore", 11.0168, 76.9558, 5.5),
    City("Tiruchirappalli", 10.7905, 78.7047, 5.5), City("Salem", 11.6643, 78.1460, 5.5), City("Tirunelveli", 8.7139, 77.7567, 5.5),
    City("Vellore", 12.9165, 79.1325, 5.5), City("Erode", 11.3410, 77.7172, 5.5), City("Thanjavur", 10.7870, 79.1378, 5.5),
    City("Tiruppur", 11.1085, 77.3411, 5.5), City("Kanyakumari", 8.0883, 77.5385, 5.5), City("Puducherry", 11.9416, 79.8083, 5.5),
    City("Bengaluru", 12.9716, 77.5946, 5.5), City("Hyderabad", 17.3850, 78.4867, 5.5), City("Visakhapatnam", 17.6868, 83.2185, 5.5),
    City("Vijayawada", 16.5062, 80.6480, 5.5), City("Tirupati", 13.6288, 79.4192, 5.5), City("Kochi", 9.9312, 76.2673, 5.5),
    City("Thiruvananthapuram", 8.5241, 76.9366, 5.5), City("Mumbai", 19.0760, 72.8777, 5.5), City("Delhi", 28.6139, 77.2090, 5.5),
    City("Kolkata", 22.5726, 88.3639, 5.5), City("Pune", 18.5204, 73.8567, 5.5), City("Ahmedabad", 23.0225, 72.5714, 5.5),
    City("Jaipur", 26.9124, 75.7873, 5.5), City("Lucknow", 26.8467, 80.9462, 5.5), City("Colombo", 6.9271, 79.8612, 5.5),
    City("Singapore", 1.3521, 103.8198, 8.0), City("Dubai", 25.2048, 55.2708, 4.0),
    City("London (winter)", 51.5072, -0.1276, 0.0), City("London (summer)", 51.5072, -0.1276, 1.0),
    City("New York (winter)", 40.7128, -74.0060, -5.0), City("New York (summer)", 40.7128, -74.0060, -4.0)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = Store(this)
        setContent { App(store) }
    }
}

@Composable
fun App(store: Store) {
    var lang by remember { mutableIntStateOf(store.lang) }
    var theme by remember { mutableIntStateOf(store.theme) }
    val dark = when (theme) { 1 -> false; 2 -> true; else -> isSystemInDarkTheme() }
    val scheme = if (dark) darkColorScheme(primary = Color(0xFFFFB74D), secondary = Color(0xFFCE93D8), background = Color(0xFF14101A), surface = Color(0xFF14101A), surfaceVariant = Color(0xFF2A2233))
    else lightColorScheme(primary = Color(0xFF6A1B9A), secondary = Color(0xFFEF6C00), background = Color(0xFFFFFBFF), surface = Color(0xFFFFFBFF), surfaceVariant = Color(0xFFF3E5F5))
    MaterialTheme(colorScheme = scheme) {
        Surface(Modifier.fillMaxSize()) {
            Root(store, lang, theme, { lang = it; store.lang = it }, { theme = it; store.theme = it })
        }
    }
}

@Composable
fun Root(store: Store, lang: Int, theme: Int, onLang: (Int) -> Unit, onTheme: (Int) -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var myRaasi by remember { mutableIntStateOf(store.myRaasi) }
    Scaffold(
        bottomBar = {
            NavigationBar {
                listOf("home" to "🏠", "jaathagam" to "🔯", "settings" to "⚙️").forEachIndexed { i, (k, ic) ->
                    NavigationBarItem(selected = tab == i, onClick = { tab = i }, icon = { Text(ic) }, label = { Text(L.t(k, lang), maxLines = 1, fontSize = 11.sp) })
                }
            }
        }
    ) { pad ->
        Box(Modifier.padding(pad).fillMaxSize()) {
            when (tab) {
                0 -> HomeScreen(lang, myRaasi)
                1 -> JaathagamScreen(lang, store) { myRaasi = it; store.myRaasi = it }
                else -> SettingsScreen(lang, theme, onLang, onTheme)
            }
        }
    }
}

fun pickDate(ctx: Context, init: LocalDate, min: LocalDate, max: LocalDate, onPick: (LocalDate) -> Unit) {
    val d = DatePickerDialog(ctx, { _, y, m, dd -> onPick(LocalDate.of(y, m + 1, dd)) }, init.year, init.monthValue - 1, init.dayOfMonth)
    d.datePicker.minDate = min.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    d.datePicker.maxDate = max.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    d.show()
}

@Composable
fun Stars(n: Int) = Text("★".repeat(n) + "☆".repeat(5 - n), color = MaterialTheme.colorScheme.secondary, fontSize = 14.sp)

/** Turns a reading's arguments into text for the chosen language. */
fun argText(a: Gochara.Arg, lang: Int): String = when (a) {
    is Gochara.Arg.P -> L.PLANET[lang][a.p]
    is Gochara.Arg.S -> L.RAASI[lang][a.s]
    is Gochara.Arg.D -> a.d.format(DateTimeFormatter.ofPattern("d MMM", L.LOCALES[lang]))
    is Gochara.Arg.T -> a.hhmm
    is Gochara.Arg.N -> a.n.toString()
    is Gochara.Arg.Txt -> a.t
}
fun alertText(a: Gochara.Alert, lang: Int) = Texts.fill(a.key, lang, a.args.map { argText(it, lang) })
fun lineText(l: Gochara.Line, lang: Int) = Texts.fill(l.key, lang, l.args.map { it.toString() })

@Composable
fun HomeScreen(lang: Int, myRaasi: Int) {
    val ctx = LocalContext.current
    var mode by rememberSaveable { mutableIntStateOf(0) } // 0 today, 1 tomorrow, 2 next month, 3 picked date
    var custom by rememberSaveable { mutableStateOf(Gochara.clamp(LocalDate.now())) }
    var sel by rememberSaveable { mutableStateOf<Int?>(null) }
    // Keep "today" correct if the app stays open past midnight
    val now by produceState(LocalDate.now()) { while (true) { delay(60_000); value = LocalDate.now() } }
    val date: LocalDate? = when (mode) { 0 -> Gochara.clamp(now); 1 -> Gochara.clamp(now.plusDays(1)); 3 -> custom; else -> null }
    val ym: YearMonth? = if (mode == 2) Gochara.clampYm(YearMonth.from(now).plusMonths(1)) else null
    val key = date?.toString() ?: ym.toString()
    val rows by produceState(emptyList<Gochara.Reading>(), key) {
        value = emptyList()
        value = withContext(Dispatchers.Default) {
            if (ym != null) Gochara.monthly(ym, Gochara.tzHours(ym.atDay(15))) else Gochara.daily(date!!, Gochara.tzHours(date))
        }
    }
    val sky by produceState<Pair<Int, Int>?>(null, key) {
        value = if (date == null) null else withContext(Dispatchers.Default) {
            val m = Astro.moon(Astro.jdLocal(date, 6.0, Gochara.tzHours(date))); Pair(Astro.sign(m), Astro.nakshatra(m))
        }
    }
    val loc = L.LOCALES[lang]
    val title = if (ym != null) ym.atDay(1).format(DateTimeFormatter.ofPattern("MMMM yyyy", loc)) else date!!.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", loc))
    BackHandler(enabled = sel != null) { sel = null }

    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Text(L.t("app", lang), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            FilterChip(selected = mode == 0, onClick = { mode = 0; sel = null }, label = { Text(L.t("today", lang), maxLines = 1) }, modifier = Modifier.weight(1f))
            FilterChip(selected = mode == 1, onClick = { mode = 1; sel = null }, label = { Text(L.t("tomorrow", lang), maxLines = 1) }, modifier = Modifier.weight(1f))
            FilterChip(selected = mode == 2, onClick = { mode = 2; sel = null }, label = { Text(L.t("nextMonth", lang), maxLines = 1) }, modifier = Modifier.weight(1.3f))
            OutlinedButton(onClick = {
                pickDate(ctx, custom, Gochara.START, Gochara.END) { custom = it; mode = 3; sel = null }
            }, contentPadding = PaddingValues(horizontal = 10.dp)) { Text("📅") }
        }
        Spacer(Modifier.height(8.dp))
        Text(title, fontWeight = FontWeight.Medium)
        sky?.let { (s, n) -> Text(L.f("skyToday", lang, L.RAASI[lang][s], L.NAK[lang][n]), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        Spacer(Modifier.height(8.dp))
        val s = sel
        if (s != null && rows.size == 12) {
            Detail(lang, rows[s], title, ym != null) { sel = null }
        } else {
            LazyVerticalGrid(GridCells.Fixed(2), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(12) { r ->
                    val p = rows.getOrNull(r)
                    val mine = r == myRaasi
                    Card(
                        Modifier.fillMaxWidth().clickable { sel = r }
                            .then(if (mine) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp)) else Modifier),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(L.GLYPH[r], fontSize = 30.sp)
                                Spacer(Modifier.width(8.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(L.RAASI[lang][r], fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    if (p != null) Stars(p.stars)
                                }
                                if (p != null && p.alerts.any { it.key.startsWith("aChandra") && it.key != "aChandraDays" }) Text("⚠️", fontSize = 16.sp)
                            }
                            if (mine) Text(L.t("yourRaasi", lang), fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                            if (p != null) {
                                Spacer(Modifier.height(6.dp))
                                Text(lineText(p.lines[Gochara.GEN][0], lang), fontSize = 13.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Detail(lang: Int, p: Gochara.Reading, title: String, monthly: Boolean, onBack: () -> Unit) {
    val r = p.raasi
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = onBack) { Text("← " + L.t("back", lang)) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(L.GLYPH[r], fontSize = 48.sp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(L.RAASI[lang][r], fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(title, fontSize = 13.sp)
                Stars(p.stars)
                val signOfKey = (r + p.keyHouse - 1) % 12
                Text(L.f(if (monthly) "whyMonth" else "whyDay", lang, L.RAASI[lang][signOfKey], p.keyHouse), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (p.alerts.isNotEmpty()) {
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(L.t("alerts", lang), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    p.alerts.forEach { a ->
                        Text((if (a.warn) "⚠️ " else "• ") + alertText(a, lang), fontSize = 14.sp,
                            color = if (a.warn) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
        val cats = listOf("general", "career", "finance", "love", "health")
        cats.forEachIndexed { i, k ->
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(14.dp)) {
                    Text(L.t(k, lang), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(4.dp))
                    p.lines[i].forEachIndexed { j, l ->
                        Text(lineText(l, lang), fontSize = if (j == 0) 15.sp else 13.sp,
                            color = if (j == 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
                        if (j < p.lines[i].size - 1) Spacer(Modifier.height(4.dp))
                    }
                }
            }
        }
        val lp = p.luckyPlanet
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(Modifier.padding(14.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(L.t("luckyNum", lang), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text((Gochara.LUCKY_NUM[lp] ?: 1).toString(), fontSize = 22.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(L.t("luckyCol", lang), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        val col = Gochara.LUCKY_COL[lp] ?: 0
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(18.dp).clip(CircleShape).background(Color(L.SWATCH[col])).border(1.dp, Color.Gray, CircleShape))
                            Spacer(Modifier.width(6.dp))
                            Text(L.COLOUR[lang][col])
                        }
                    }
                }
                Text(L.f("luckyWhy", lang, L.PLANET[lang][lp]), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Text(L.t("note", lang), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
    }
}

fun deg(x: Double): String {
    val inSign = x % 30.0
    val d = inSign.toInt(); val m = ((inSign - d) * 60).toInt()
    return "$d°${m.toString().padStart(2, '0')}′"
}

@Composable
fun JaathagamScreen(lang: Int, store: Store, onMyRaasi: (Int) -> Unit) {
    val ctx = LocalContext.current
    val saved = remember { store.birth }
    var dobDay by rememberSaveable { mutableLongStateOf((saved?.dob ?: LocalDate.of(2000, 1, 1)).toEpochDay()) }
    val dob = LocalDate.ofEpochDay(dobDay)
    var hh by rememberSaveable { mutableIntStateOf(saved?.hh ?: 6) }
    var mm by rememberSaveable { mutableIntStateOf(saved?.mm ?: 0) }
    var menu by remember { mutableStateOf(false) }
    var cityName by rememberSaveable { mutableStateOf(saved?.city ?: CITIES[0].name) }
    var latS by rememberSaveable { mutableStateOf(saved?.lat ?: CITIES[0].lat.toString()) }
    var lonS by rememberSaveable { mutableStateOf(saved?.lon ?: CITIES[0].lon.toString()) }
    var tzS by rememberSaveable { mutableStateOf(saved?.tz ?: CITIES[0].tz.toString()) }
    var calcKey by rememberSaveable { mutableIntStateOf(if (saved != null) 1 else 0) }
    val res = remember(calcKey) {
        if (calcKey == 0) null else {
            val la = latS.toDoubleOrNull(); val lo = lonS.toDoubleOrNull(); val tz = tzS.toDoubleOrNull()
            if (la == null || lo == null || tz == null) null else Astro.compute(dob, hh + mm / 60.0, tz, la, lo)
        }
    }
    val fmt = DateTimeFormatter.ofPattern("d MMM yyyy", L.LOCALES[lang])

    Column(Modifier.fillMaxSize().padding(12.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(L.t("jaathagam", lang), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        OutlinedButton(onClick = { pickDate(ctx, dob, LocalDate.of(1900, 1, 1), LocalDate.now()) { dobDay = it.toEpochDay() } }, modifier = Modifier.fillMaxWidth()) {
            Text(L.t("dob", lang) + ":  " + dob.format(fmt))
        }
        OutlinedButton(onClick = { TimePickerDialog(ctx, { _, h, m -> hh = h; mm = m }, hh, mm, false).show() }, modifier = Modifier.fillMaxWidth()) {
            Text(L.t("tob", lang) + ":  %02d:%02d".format(hh, mm))
        }
        Box {
            OutlinedButton(onClick = { menu = true }, modifier = Modifier.fillMaxWidth()) { Text(L.t("city", lang) + ":  " + cityName) }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                CITIES.forEach { c ->
                    DropdownMenuItem(text = { Text(c.name) }, onClick = {
                        cityName = c.name; latS = c.lat.toString(); lonS = c.lon.toString(); tzS = c.tz.toString(); menu = false
                    })
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(latS, { latS = it; cityName = "—" }, label = { Text(L.t("lat", lang), maxLines = 1) }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(lonS, { lonS = it; cityName = "—" }, label = { Text(L.t("lon", lang), maxLines = 1) }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(tzS, { tzS = it }, label = { Text(L.t("tz", lang), maxLines = 1) }, singleLine = true, modifier = Modifier.weight(0.7f))
        }
        Button(onClick = {
            if (latS.toDoubleOrNull() != null && lonS.toDoubleOrNull() != null && tzS.toDoubleOrNull() != null) {
                store.birth = Store.Birth(dob, hh, mm, cityName, latS, lonS, tzS)
                calcKey++
            }
        }, modifier = Modifier.fillMaxWidth()) { Text(L.t("calc", lang)) }

        val j = res
        if (j != null) {
            val moonR = Astro.sign(j.pl[Astro.MOON]); val ascR = Astro.sign(j.asc)
            LaunchedEffect(moonR) { onMyRaasi(moonR) }
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(L.t("raasi", lang) + ": " + L.GLYPH[moonR] + " " + L.RAASI[lang][moonR], fontWeight = FontWeight.Bold)
                    Text(L.t("nak", lang) + ": " + L.NAK[lang][j.nak] + " (" + L.t("pada", lang) + " " + j.pada + ")", fontWeight = FontWeight.Bold)
                    Text(L.t("lagnam", lang) + ": " + L.GLYPH[ascR] + " " + L.RAASI[lang][ascR] + "  " + deg(j.asc), fontWeight = FontWeight.Bold)
                }
            }
            Text(L.t("chart", lang), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            SouthChart(j, lang)
            Text(L.f("retroNote", lang, L.RETRO[lang]), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(L.t("planets", lang), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            for (i in 0..8) {
                val r = Astro.sign(j.pl[i])
                val n = Astro.nakshatra(j.pl[i])
                val retro = if (j.retro[i] && i != Astro.RAHU && i != Astro.KETU) " " + L.RETRO[lang] else ""
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(L.PLANET[lang][i] + retro, Modifier.weight(1.3f))
                    Text(L.RAASI[lang][r] + " " + deg(j.pl[i]), Modifier.weight(1.6f), fontSize = 13.sp)
                    Text(L.NAK[lang][n], Modifier.weight(1.4f), fontSize = 13.sp, textAlign = TextAlign.End)
                }
            }
            Text(L.t("dasha", lang), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            val df = DateTimeFormatter.ofPattern("MMM yyyy", L.LOCALES[lang])
            val today = LocalDate.now()
            j.dasha.forEach { d ->
                val cur = !today.isBefore(d.start) && today.isBefore(d.end)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text((if (cur) "▶ " else "") + L.PLANET[lang][d.lord], fontWeight = if (cur) FontWeight.Bold else FontWeight.Normal)
                    Text(d.start.format(df) + " – " + d.end.format(df), fontSize = 13.sp, fontWeight = if (cur) FontWeight.Bold else FontWeight.Normal)
                }
            }
            j.dasha.firstOrNull { !today.isBefore(it.start) && today.isBefore(it.end) }?.let { d ->
                Text(L.t("bhukti", lang) + " (" + L.PLANET[lang][d.lord] + ")", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                d.bhukti.filter { it.end.isAfter(d.start) }.forEach { b ->
                    val cur = !today.isBefore(b.start) && today.isBefore(b.end)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text((if (cur) "▶ " else "   ") + L.PLANET[lang][d.lord] + " – " + L.PLANET[lang][b.lord], fontSize = 13.sp, fontWeight = if (cur) FontWeight.Bold else FontWeight.Normal)
                        Text(maxOf(b.start, d.start).format(df) + " – " + b.end.format(df), fontSize = 13.sp, fontWeight = if (cur) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
            Text(L.t("note", lang), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun SouthChart(j: Astro.Jaatha, lang: Int) {
    val grid = arrayOf(intArrayOf(11, 0, 1, 2), intArrayOf(10, -1, -1, 3), intArrayOf(9, -1, -1, 4), intArrayOf(8, 7, 6, 5))
    val line = MaterialTheme.colorScheme.outline
    BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(1f)) {
        val s = maxWidth / 4
        for (row in 0..3) for (col in 0..3) {
            val rs = grid[row][col]
            if (rs >= 0) {
                val items = (0..8).filter { Astro.sign(j.pl[it]) == rs }
                    .map { L.ABBR[lang][it] + if (j.retro[it] && it != Astro.RAHU && it != Astro.KETU) "ᴿ" else "" }.toMutableList()
                if (Astro.sign(j.asc) == rs) items.add(0, L.LAGNA_ABBR[lang])
                Box(Modifier.offset(s * col, s * row).size(s).border(1.dp, line).padding(3.dp)) {
                    Text(L.GLYPH[rs], fontSize = 10.sp, color = line)
                    Text(items.joinToString(" "), fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center), textAlign = TextAlign.Center)
                }
            }
        }
        Box(Modifier.offset(s, s).size(s * 2).border(1.dp, line), contentAlignment = Alignment.Center) {
            Text(L.t("chart", lang), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun SettingsScreen(lang: Int, theme: Int, onLang: (Int) -> Unit, onTheme: (Int) -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(L.t("settings", lang), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(8.dp))
        Text(L.t("lang", lang), fontWeight = FontWeight.Bold)
        L.ORDER.forEach { i ->
            Row(Modifier.fillMaxWidth().clickable { onLang(i) }, verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = lang == i, onClick = { onLang(i) })
                Text(L.NAMES[i], fontSize = 17.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(L.t("theme", lang), fontWeight = FontWeight.Bold)
        listOf(0 to "system", 1 to "light", 2 to "dark").forEach { (v, k) ->
            Row(Modifier.fillMaxWidth().clickable { onTheme(v) }, verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = theme == v, onClick = { onTheme(v) })
                Text(L.t(k, lang), fontSize = 17.sp)
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(L.f("range", lang, Gochara.START_YEAR, Gochara.END_YEAR), fontWeight = FontWeight.Medium)
        Text(L.t("note", lang), fontSize = 12.sp)
    }
}
