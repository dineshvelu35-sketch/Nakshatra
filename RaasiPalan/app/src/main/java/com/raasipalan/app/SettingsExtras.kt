package com.raasipalan.app

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---------------------------------------------------------------------------------------------
// Settings > More: Refer a friend, Explore more apps, Privacy policy
// ---------------------------------------------------------------------------------------------

/** The three "More" options as one grouped card, matching the app's surfaceVariant cards. */
@Composable
fun MoreSection(lang: Int, onPrivacy: () -> Unit) {
    val ctx = LocalContext.current
    Text(L.t("more", lang), fontWeight = FontWeight.Bold)
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        MoreRow(0, L.t("refer", lang), L.t("referSub", lang)) { AppLinks.referFriend(ctx, lang) }
        RowDivider()
        MoreRow(1, L.t("moreApps", lang), L.t("moreAppsSub", lang)) { AppLinks.openDeveloperPage(ctx, lang) }
        RowDivider()
        MoreRow(2, L.t("privacy", lang), L.t("privacySub", lang), onPrivacy)
    }
}

@Composable
private fun RowDivider() =
    HorizontalDivider(Modifier.padding(start = 68.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

@Composable
private fun MoreRow(kind: Int, title: String, sub: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) { MoreGlyph(kind, MaterialTheme.colorScheme.primary) }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Text(sub, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Chevron(MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Hand-drawn marks in the same line weight as the bottom-nav glyphs (no icon font, no emoji). */
@Composable
private fun MoreGlyph(kind: Int, tint: Color) {
    Canvas(Modifier.size(22.dp)) {
        val s = size.minDimension
        val sw = s * 0.09f
        when (kind) {
            0 -> { // Refer: three linked nodes (the familiar "pass it on" shape)
                val a = Offset(s * 0.76f, s * 0.2f); val b = Offset(s * 0.24f, s * 0.5f); val c = Offset(s * 0.76f, s * 0.8f)
                drawLine(tint, a, b, sw, StrokeCap.Round)
                drawLine(tint, b, c, sw, StrokeCap.Round)
                drawCircle(tint, s * 0.13f, a); drawCircle(tint, s * 0.13f, b); drawCircle(tint, s * 0.13f, c)
            }
            1 -> { // More apps: 2x2 tiles, one filled
                val t = s * 0.36f; val r = CornerRadius(s * 0.09f)
                val tl = listOf(Offset(s * 0.1f, s * 0.1f), Offset(s * 0.54f, s * 0.1f), Offset(s * 0.1f, s * 0.54f), Offset(s * 0.54f, s * 0.54f))
                tl.forEachIndexed { i, o ->
                    if (i == 3) drawRoundRect(tint, o, Size(t, t), r)
                    else drawRoundRect(tint, o, Size(t, t), r, style = Stroke(sw))
                }
            }
            else -> { // Privacy: shield with a tick
                val p = Path().apply {
                    moveTo(s * 0.5f, s * 0.07f)
                    lineTo(s * 0.86f, s * 0.21f)
                    lineTo(s * 0.86f, s * 0.48f)
                    cubicTo(s * 0.86f, s * 0.71f, s * 0.7f, s * 0.87f, s * 0.5f, s * 0.95f)
                    cubicTo(s * 0.3f, s * 0.87f, s * 0.14f, s * 0.71f, s * 0.14f, s * 0.48f)
                    lineTo(s * 0.14f, s * 0.21f)
                    close()
                }
                drawPath(p, tint, style = Stroke(sw, join = StrokeJoin.Round))
                drawLine(tint, Offset(s * 0.33f, s * 0.51f), Offset(s * 0.46f, s * 0.64f), sw, StrokeCap.Round)
                drawLine(tint, Offset(s * 0.46f, s * 0.64f), Offset(s * 0.68f, s * 0.39f), sw, StrokeCap.Round)
            }
        }
    }
}

@Composable
private fun Chevron(tint: Color) {
    Canvas(Modifier.size(14.dp)) {
        val s = size.minDimension; val sw = s * 0.13f
        drawLine(tint, Offset(s * 0.35f, s * 0.15f), Offset(s * 0.7f, s * 0.5f), sw, StrokeCap.Round)
        drawLine(tint, Offset(s * 0.7f, s * 0.5f), Offset(s * 0.35f, s * 0.85f), sw, StrokeCap.Round)
    }
}

// ---------------------------------------------------------------------------------------------
// Privacy policy, read offline from assets/privacy_policy.md (the same file as the repo's
// PRIVACY_POLICY.md, linked in so the hosted copy and the in-app copy can't drift apart).
// ---------------------------------------------------------------------------------------------

const val POLICY_ASSET = "privacy_policy.md"

fun loadPolicy(ctx: Context): String? = try {
    ctx.assets.open(POLICY_ASSET).bufferedReader(Charsets.UTF_8).use { it.readText() }.takeIf { it.isNotBlank() }
} catch (e: Exception) {
    null
}

@Composable
fun PrivacyScreen(lang: Int, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val blocks = remember { loadPolicy(ctx)?.let { parsePolicy(it) } }
    BackHandler(onBack = onBack)
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TextButton(onClick = onBack) { Text("← " + L.t("back", lang)) }
        if (blocks.isNullOrEmpty()) {
            Text(L.t("policyMissing", lang), color = MaterialTheme.colorScheme.error)
        } else {
            blocks.forEach { PolicyBlockView(it) }
        }
        Spacer(Modifier.height(24.dp))
    }
}

/** Just the Markdown the policy file actually uses: headings, paragraphs, bullets, one table, rules. */
sealed class PolicyBlock {
    class Title(val text: String) : PolicyBlock()
    class Heading(val text: String) : PolicyBlock()
    class Para(val text: String) : PolicyBlock()
    class Bullet(val text: String) : PolicyBlock()
    class Table(val rows: List<List<String>>) : PolicyBlock()
    object Rule : PolicyBlock()
}

fun parsePolicy(md: String): List<PolicyBlock> {
    val out = ArrayList<PolicyBlock>()
    val para = StringBuilder()
    var bullet: StringBuilder? = null
    val table = ArrayList<List<String>>()

    fun flush() {
        if (para.isNotBlank()) out.add(PolicyBlock.Para(para.toString().trim())); para.setLength(0)
        bullet?.let { out.add(PolicyBlock.Bullet(it.toString().trim())) }; bullet = null
        if (table.isNotEmpty()) out.add(PolicyBlock.Table(table.toList())); table.clear()
    }

    for (raw in md.lines()) {
        val line = raw.trimEnd()
        val t = line.trim()
        when {
            t.isEmpty() -> flush()
            t.startsWith("|") -> {
                if (table.isEmpty()) flush()
                if (!t.matches(Regex("^\\|[\\s|:-]+\\|$"))) table.add(t.trim('|').split('|').map { it.trim() })
            }
            t == "---" -> { flush(); out.add(PolicyBlock.Rule) }
            t.startsWith("## ") -> { flush(); out.add(PolicyBlock.Heading(t.removePrefix("## "))) }
            t.startsWith("# ") -> { flush(); out.add(PolicyBlock.Title(t.removePrefix("# "))) }
            t.startsWith("- ") -> { flush(); bullet = StringBuilder(t.removePrefix("- ")) }
            bullet != null && line.startsWith("  ") -> bullet!!.append(' ').append(t)
            else -> {
                bullet?.let { out.add(PolicyBlock.Bullet(it.toString().trim())) }; bullet = null
                // Keep "**Label:** value" lines (and Markdown hard breaks) on their own line;
                // otherwise wrapped source lines join into one flowing paragraph.
                if (para.isNotEmpty() && !para.endsWith("\n")) para.append(if (t.startsWith("**")) "\n" else " ")
                para.append(t)
                if (raw.endsWith("  ")) para.append('\n')
            }
        }
    }
    flush()
    return out
}

/** **bold**, *italic* and `code`, the only inline marks the policy uses. */
fun inlineMarkdown(s: String): AnnotatedString = buildAnnotatedString {
    var i = 0
    var bold = false; var italic = false; var code = false
    fun style() = SpanStyle(
        fontWeight = if (bold) FontWeight.Bold else null,
        fontStyle = if (italic) FontStyle.Italic else null,
        fontFamily = if (code) FontFamily.Monospace else null
    )
    val buf = StringBuilder()
    fun emit() { if (buf.isNotEmpty()) { pushStyle(style()); append(buf.toString()); pop(); buf.setLength(0) } }
    while (i < s.length) {
        when {
            !code && s.startsWith("**", i) -> { emit(); bold = !bold; i += 2 }
            s[i] == '`' -> { emit(); code = !code; i++ }
            !code && s[i] == '*' -> { emit(); italic = !italic; i++ }
            else -> { buf.append(s[i]); i++ }
        }
    }
    emit()
}

@Composable
private fun PolicyBlockView(b: PolicyBlock) {
    val onSurface = MaterialTheme.colorScheme.onSurface
    when (b) {
        is PolicyBlock.Title -> Text(inlineMarkdown(b.text), fontSize = 24.sp, fontWeight = FontWeight.Bold,
            fontFamily = DisplayFont, color = MaterialTheme.colorScheme.primary)
        is PolicyBlock.Heading -> Text(inlineMarkdown(b.text), fontSize = 18.sp, fontWeight = FontWeight.Bold,
            fontFamily = DisplayFont, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 10.dp))
        is PolicyBlock.Para -> Text(inlineMarkdown(b.text), fontSize = 15.sp, lineHeight = 22.sp, color = onSurface)
        is PolicyBlock.Bullet -> Row {
            Text("•", fontSize = 15.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.width(18.dp))
            Text(inlineMarkdown(b.text), fontSize = 15.sp, lineHeight = 22.sp, color = onSurface, modifier = Modifier.weight(1f))
        }
        is PolicyBlock.Table -> Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            b.rows.forEachIndexed { r, cells ->
                if (r > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp)) {
                    cells.forEachIndexed { c, cell ->
                        Text(
                            inlineMarkdown(cell), fontSize = 13.sp,
                            fontWeight = if (r == 0) FontWeight.Bold else null,
                            color = if (r == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(if (c == 0) 2.2f else 1f).padding(end = 4.dp)
                        )
                    }
                }
            }
        }
        PolicyBlock.Rule -> HorizontalDivider(Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    }
}
