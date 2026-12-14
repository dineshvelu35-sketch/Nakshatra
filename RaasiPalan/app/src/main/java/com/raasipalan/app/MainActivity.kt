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
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class Store(c: Context) {
    private val p = c.getSharedPreferences("raasi", Context.MODE_PRIVATE)
    var lang: Int get() = p.getInt("lang", 1); set(v) { p.edit().putInt("lang", v).apply() }
    var theme: Int get() = p.getInt("theme", 0); set(v) { p.edit().putInt("theme", v).apply() }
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
    City("Singapore", 1.3521, 103.8198, 8.0), City("Dubai", 25.2048, 55.2708, 4.0), City("London", 51.5072, -0.1276, 0.0),
    City("New York", 40.7128, -74.0060, -5.0)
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
            Root(lang, theme, { lang = it; store.lang = it }, { theme = it; store.theme = it })
        }
    }
}

@Composable
fun Root(lang: Int, theme: Int, onLang: (Int) -> Unit, onTheme: (Int) -> Unit) {
    val ctx = LocalContext.current
    val dao = remember { AppDb.get(ctx).dao() }
    var ready by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var tab by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) { Predictor.ensure(dao) { progress = it } }
        ready = true
    }
    if (!ready) {
        Column(Modifier.fillMaxSize().padding(32.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Text("✦", fontSize = 56.sp, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(12.dp))
            Text(L.t("building", lang), textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
        }
        return
    }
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
                0 -> HomeScreen(lang, dao)
                1 -> JaathagamScreen(lang)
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

@Composable
fun HomeScreen(lang: Int, dao: PredDao) {
    val ctx = LocalContext.current
    var mode by remember { mutableIntStateOf(0) } // 0 today, 1 tomorrow, 2 next month, 3 picked date
    var custom by remember { mutableStateOf(Predictor.clamp(LocalDate.now())) }
    var sel by remember { mutableStateOf<Int?>(null) }
    val now = LocalDate.now()
    val date: LocalDate? = when (mode) { 0 -> Predictor.clamp(now); 1 -> Predictor.clamp(now.plusDays(1)); 3 -> custom; else -> null }
    val ym: YearMonth? = if (mode == 2) Predictor.clampYm(YearMonth.now().plusMonths(1)) else null
    val base = if (ym != null) Predictor.monthId(ym) else Predictor.dayId(date!!)
    val rows by produceState(emptyList<Pred>(), base) { value = withContext(Dispatchers.IO) { dao.range(base, base + 11) } }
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
                pickDate(ctx, custom, Predictor.START, Predictor.END) { custom = it; mode = 3; sel = null }
            }, contentPadding = PaddingValues(horizontal = 10.dp)) { Text("📅") }
        }
        Spacer(Modifier.height(8.dp))
        Text(title, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(8.dp))
        val s = sel
        if (s != null && rows.size == 12) {
            Detail(lang, s, rows[s], title) { sel = null }
        } else {
            LazyVerticalGrid(GridCells.Fixed(2), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(12) { r ->
                    val p = rows.getOrNull(r)
                    Card(Modifier.fillMaxWidth().clickable { sel = r }, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(L.GLYPH[r], fontSize = 30.sp)
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(L.RAASI[lang][r], fontWeight = FontWeight.Bold)
                                    if (p != null) Stars(p.s)
                                }
                            }
                            if (p != null) {
                                Spacer(Modifier.height(6.dp))
                                Text(Phrases.text(lang, 0, p.g), fontSize = 13.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Detail(lang: Int, r: Int, p: Pred, title: String, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = onBack) { Text("← " + L.t("back", lang)) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(L.GLYPH[r], fontSize = 48.sp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(L.RAASI[lang][r], fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(title, fontSize = 13.sp)
                Stars(p.s)
            }
        }
        val cats = listOf("general" to p.g, "career" to p.c, "finance" to p.f, "love" to p.l, "health" to p.h)
        cats.forEachIndexed { i, (k, v) ->
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(14.dp)) {
                    Text(L.t(k, lang), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(4.dp))
                    Text(Phrases.text(lang, i, v))
                }
            }
        }
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Row(Modifier.padding(14.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(L.t("luckyNum", lang), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(p.n.toString(), fontSize = 22.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(L.t("luckyCol", lang), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(18.dp).clip(CircleShape).background(L.SWATCH[p.col]).border(1.dp, Color.Gray, CircleShape))
                        Spacer(Modifier.width(6.dp))
                        Text(L.COLOUR[lang][p.col])
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

fun deg(x: Double): String {
    val inSign = x % 30.0
    val d = inSign.toInt(); val m = ((inSign - d) * 60).toInt()
    return "$d°${m.toString().padStart(2, '0')}′"
}

@Composable
fun JaathagamScreen(lang: Int) {
    val ctx = LocalContext.current
    var dob by remember { mutableStateOf(LocalDate.of(2000, 1, 1)) }
    var hh by remember { mutableIntStateOf(6) }
    var mm by remember { mutableIntStateOf(0) }
    var menu by remember { mutableStateOf(false) }
    var cityName by remember { mutableStateOf(CITIES[0].name) }
    var latS by remember { mutableStateOf(CITIES[0].lat.toString()) }
    var lonS by remember { mutableStateOf(CITIES[0].lon.toString()) }
    var tzS by remember { mutableStateOf(CITIES[0].tz.toString()) }
    var res by remember { mutableStateOf<Astro.Jaatha?>(null) }
    val fmt = DateTimeFormatter.ofPattern("d MMM yyyy", L.LOCALES[lang])

    Column(Modifier.fillMaxSize().padding(12.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(L.t("jaathagam", lang), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        OutlinedButton(onClick = { pickDate(ctx, dob, LocalDate.of(1900, 1, 1), LocalDate.now()) { dob = it } }, modifier = Modifier.fillMaxWidth()) {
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
            OutlinedTextField(latS, { latS = it }, label = { Text(L.t("lat", lang), maxLines = 1) }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(lonS, { lonS = it }, label = { Text(L.t("lon", lang), maxLines = 1) }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(tzS, { tzS = it }, label = { Text("UTC+", maxLines = 1) }, singleLine = true, modifier = Modifier.weight(0.7f))
        }
        Button(onClick = {
            val la = latS.toDoubleOrNull(); val lo = lonS.toDoubleOrNull(); val tz = tzS.toDoubleOrNull()
            if (la != null && lo != null && tz != null) res = Astro.compute(dob, hh + mm / 60.0, tz, la, lo)
        }, modifier = Modifier.fillMaxWidth()) { Text(L.t("calc", lang)) }

        val j = res
        if (j != null) {
            val moonR = (j.pl[Astro.MOON] / 30).toInt(); val ascR = (j.asc / 30).toInt()
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(L.t("raasi", lang) + ": " + L.GLYPH[moonR] + " " + L.RAASI[lang][moonR], fontWeight = FontWeight.Bold)
                    Text(L.t("nak", lang) + ": " + L.NAK[lang][j.nak] + " (" + L.t("pada", lang) + " " + j.pada + ")", fontWeight = FontWeight.Bold)
                    Text(L.t("lagnam", lang) + ": " + L.GLYPH[ascR] + " " + L.RAASI[lang][ascR] + "  " + deg(j.asc), fontWeight = FontWeight.Bold)
                }
            }
            Text(L.t("chart", lang), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            SouthChart(j, lang)
            Text(L.t("planets", lang), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            for (i in 0..8) {
                val r = (j.pl[i] / 30).toInt()
                val n = (j.pl[i] / (360.0 / 27)).toInt().coerceIn(0, 26)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(L.PLANET[lang][i], Modifier.weight(1.2f))
                    Text(L.RAASI[lang][r] + " " + deg(j.pl[i]), Modifier.weight(1.6f), fontSize = 13.sp)
                    Text(L.NAK[lang][n], Modifier.weight(1.4f), fontSize = 13.sp, textAlign = TextAlign.End)
                }
            }
            Text(L.t("dasha", lang), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            val df = DateTimeFormatter.ofPattern("MMM yyyy", L.LOCALES[lang])
            j.dasha.forEach { d ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(L.PLANET[lang][d.lord])
                    Text(d.start.format(df) + " – " + d.end.format(df), fontSize = 13.sp)
                }
            }
            Text(L.t("note", lang), fontSize = 12.sp)
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun SouthChart(j: Astro.Jaatha, lang: Int) {
    val grid = arrayOf(intArrayOf(11, 0, 1, 2), intArrayOf(10, -1, -1, 3), intArrayOf(9, -1, -1, 4), intArrayOf(8, 7, 6, 5))
    val codes = arrayOf("Su", "Mo", "Ma", "Me", "Ju", "Ve", "Sa", "Ra", "Ke")
    val line = MaterialTheme.colorScheme.outline
    BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(1f)) {
        val s = maxWidth / 4
        for (row in 0..3) for (col in 0..3) {
            val rs = grid[row][col]
            if (rs >= 0) {
                val items = (0..8).filter { (j.pl[it] / 30).toInt() == rs }.map { codes[it] }.toMutableList()
                if ((j.asc / 30).toInt() == rs) items.add(0, "Lg")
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
        Text(L.t("note", lang), fontSize = 12.sp)
    }
}
