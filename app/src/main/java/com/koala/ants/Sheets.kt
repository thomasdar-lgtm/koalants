package com.koala.ants

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FichesTab(app: AppState) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Species.all.forEach { s ->
            BigLink(G.Ant, s.name, s.common, italic = true, badge = s.level) { app.screen = Screen.Sheet(s.key) }
        }
        BigLink(G.Calendar, "Les étapes de la fondation", "De la reine seule à la colonie") { app.screen = Screen.Stages }
    }
}

@Composable
private fun BigLink(g: G, title: String, sub: String, italic: Boolean = false, badge: String? = null, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Card).border(1.dp, Line, RoundedCornerShape(20.dp))
            .pressable(onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(48.dp).clip(CircleShape).background(CardHi), contentAlignment = Alignment.Center) { Glyph(g, Yellow, 26.dp) }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Black, fontSize = 18.sp, fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal)
            Text(sub, color = Muted, fontSize = 14.sp)
        }
        if (badge != null) { LevelBadge(badge); Spacer(Modifier.width(8.dp)) }
        Glyph(G.Right, Muted, 20.dp)
    }
}

@Composable
fun TopBar(title: String, sub: String? = null, italic: Boolean = false, onBack: () -> Unit, actions: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        IconBtn(G.Back, Color.White, onClick = onBack)
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Black, fontSize = 20.sp, maxLines = 1, fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal)
            if (sub != null) Text(sub, color = Muted, fontSize = 13.sp, maxLines = 1)
        }
        actions()
    }
}

@Composable
fun SheetScreen(app: AppState, key: String) {
    val s = Species.of(key) ?: return
    Column(Modifier.fillMaxSize()) {
        TopBar(s.name, s.common, italic = true, onBack = { app.back() })
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) { LevelBadge(s.level) }
            Spacer(Modifier.height(10.dp))
            Text(s.summary, color = Soft, fontSize = 15.sp, lineHeight = 22.sp)
            Spacer(Modifier.height(14.dp))
            s.facts.chunked(2).forEach { row ->
                Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { (k, v) ->
                        Column(Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(Card).padding(12.dp)) {
                            Text(k, color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(2.dp))
                            Text(v, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            s.sections.forEach { sec ->
                Spacer(Modifier.height(12.dp))
                Text(sec.title, color = Yellow, fontWeight = FontWeight.Black, fontSize = 17.sp)
                Spacer(Modifier.height(6.dp))
                sec.lines.forEach { l ->
                    Row(Modifier.padding(vertical = 4.dp)) {
                        Box(Modifier.padding(top = 8.dp).size(6.dp).clip(CircleShape).background(Yellow.copy(alpha = 0.7f)))
                        Spacer(Modifier.width(10.dp))
                        Text(l, color = Soft, fontSize = 15.sp, lineHeight = 22.sp)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("Les durées sont indicatives : elles varient beaucoup avec la température.", color = Muted, fontSize = 13.sp, fontStyle = FontStyle.Italic)
        }
    }
}

@Composable
fun StagesScreen(app: AppState) {
    Column(Modifier.fillMaxSize()) {
        TopBar("Étapes de la fondation", onBack = { app.back() })
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            Species.stages.forEachIndexed { i, (t, d) ->
                Row(Modifier.height(IntrinsicSize.Min)) {
                    Column(Modifier.fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(34.dp).clip(CircleShape).background(Yellow), contentAlignment = Alignment.Center) {
                            Text("${i + 1}", color = Navy, fontWeight = FontWeight.Black, fontSize = 16.sp)
                        }
                        if (i < Species.stages.lastIndex) Box(Modifier.width(2.dp).weight(1f).background(Line))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.padding(top = 4.dp, bottom = 18.dp)) {
                        Text(t, fontWeight = FontWeight.Black, fontSize = 17.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(d, color = Soft, fontSize = 15.sp, lineHeight = 21.sp)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "Pendant toute la fondation, garde le tube dans le noir, au calme, et évite de l'ouvrir : une reine stressée peut manger ses œufs.",
                color = Muted, fontSize = 14.sp, fontStyle = FontStyle.Italic, lineHeight = 20.sp,
            )
        }
    }
}
