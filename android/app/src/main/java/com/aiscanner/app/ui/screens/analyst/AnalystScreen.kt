package com.aiscanner.app.ui.screens.analyst

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aiscanner.app.data.api.MarketAnalysis
import com.aiscanner.app.ui.components.LoadingIndicator
import com.aiscanner.app.ui.screens.UiState
import com.aiscanner.app.ui.theme.AmberWarn
import com.aiscanner.app.ui.theme.ElectricBlue
import com.aiscanner.app.ui.theme.GreenPrimary
import com.aiscanner.app.ui.theme.NavyCard
import com.aiscanner.app.ui.theme.NavyCardElevated
import com.aiscanner.app.ui.theme.NeonCyan
import com.aiscanner.app.ui.theme.PurplePrimary
import com.aiscanner.app.ui.theme.RedLoss
import com.aiscanner.app.ui.theme.TextPrimary
import com.aiscanner.app.ui.theme.TextSecondary
import com.aiscanner.app.ui.theme.TextTertiary

private fun Modifier.neonPanel(accent: Color, shape: Shape = RoundedCornerShape(16.dp)): Modifier =
    this
        .background(Brush.verticalGradient(listOf(NavyCardElevated, NavyCard)), shape)
        .border(1.dp, accent.copy(alpha = 0.55f), shape)

private fun regimeColor(r: String?): Color {
    val u = r?.uppercase() ?: return TextTertiary
    return when {
        u.contains("BULL") || u.contains("UP") -> GreenPrimary
        u.contains("BEAR") || u.contains("DOWN") -> RedLoss
        else -> ElectricBlue
    }
}

private fun fearLabel(v: Int): String = when {
    v <= 24 -> "Extreme Fear"
    v <= 44 -> "Fear"
    v <= 55 -> "Neutral"
    v <= 74 -> "Greed"
    else -> "Extreme Greed"
}

private fun fearColor(v: Int): Color = when {
    v <= 44 -> RedLoss
    v <= 55 -> AmberWarn
    else -> GreenPrimary
}

@Composable
fun AnalystScreen(viewModel: AnalystViewModel) {
    val state by viewModel.uiState.collectAsState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        AnalystHeader(onRefresh = { viewModel.load() })
        Spacer(Modifier.height(14.dp))
        when (val s = state) {
            is UiState.Loading -> LoadingIndicator()
            is UiState.Error -> ErrorContent(s.message, s.disconnected)
            is UiState.Success -> AnalysisContent(s.data)
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun AnalystHeader(onRefresh: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .neonPanel(ElectricBlue, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Insights, contentDescription = null, tint = NeonCyan)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("AI Market Analyst", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Analisis Kondisi Pasar Global", color = TextSecondary, fontSize = 13.sp)
        }
        IconButton(onClick = onRefresh) {
            Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = NeonCyan)
        }
    }
}

@Composable
private fun ConnectionPanel(connected: Boolean, title: String, desc: String) {
    val accent = if (connected) GreenPrimary else RedLoss
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .neonPanel(accent, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            if (connected) Icons.Filled.CheckCircle else Icons.Filled.CloudOff,
            contentDescription = null,
            tint = accent
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, color = accent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(desc, color = TextSecondary, fontSize = 12.sp)
        }
    }
}

@Composable
private fun RadarPulse(active: Boolean, accent: Color, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "radar")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(3500, easing = LinearEasing)),
        label = "sweep"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    val ringColor = if (active) accent else TextTertiary
    Canvas(modifier = modifier.size(120.dp)) {
        val c = center
        val r = size.minDimension / 2f
        for (i in 1..3) {
            drawCircle(ringColor.copy(alpha = 0.28f), radius = r * i / 3f, style = Stroke(1.dp.toPx()))
        }
        drawLine(ringColor.copy(alpha = 0.2f), Offset(c.x - r, c.y), Offset(c.x + r, c.y), 1.dp.toPx())
        drawLine(ringColor.copy(alpha = 0.2f), Offset(c.x, c.y - r), Offset(c.x, c.y + r), 1.dp.toPx())
        if (active) {
            rotate(angle, pivot = c) {
                drawArc(
                    color = accent.copy(alpha = 0.35f),
                    startAngle = -40f,
                    sweepAngle = 40f,
                    useCenter = true,
                    topLeft = Offset(c.x - r, c.y - r),
                    size = Size(r * 2f, r * 2f)
                )
            }
            drawCircle(accent.copy(alpha = pulse), radius = 3.dp.toPx() + 5.dp.toPx() * pulse)
        } else {
            drawCircle(ringColor.copy(alpha = 0.5f), radius = 3.dp.toPx())
        }
    }
}

@Composable
private fun IntelCard(label: String, value: String?, accent: Color, sub: String?, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .neonPanel(if (value == null) TextTertiary else accent, RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Text(label, color = TextSecondary, fontSize = 12.sp)
        Spacer(Modifier.height(6.dp))
        Text(
            value ?: "—",
            color = if (value == null) TextTertiary else accent,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(2.dp))
        Text(
            if (value == null) "Belum tersedia dari backend" else (sub ?: ""),
            color = TextTertiary,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        color = TextPrimary,
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 18.dp, bottom = 8.dp)
    )
}

@Composable
private fun AnalysisContent(d: MarketAnalysis) {
    ConnectionPanel(true, "CONNECTED", "Terhubung ke server bot. Data analisis dari backend.")

    SectionTitle("Market Intelligence")
    val fg = d.fearGreedValue
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        IntelCard(
            "Market Trend", d.regime, regimeColor(d.regime), "Regime pasar saat ini",
            Modifier.weight(1f)
        )
        IntelCard(
            "Market Sentiment",
            fg?.let { (d.fearGreedLabel ?: fearLabel(it)) },
            fg?.let { fearColor(it) } ?: TextTertiary,
            fg?.let { "Fear & Greed: $it" },
            Modifier.weight(1f)
        )
    }
    Spacer(Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        IntelCard(
            "BTC Direction", d.btcTrend, regimeColor(d.btcTrend), d.btcStrength,
            Modifier.weight(1f)
        )
        IntelCard("Volatility", null, PurplePrimary, null, Modifier.weight(1f))
    }

    SectionTitle("Market Analysis")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .neonPanel(ElectricBlue)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadarPulse(active = true, accent = NeonCyan)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Regime", color = TextSecondary, fontSize = 12.sp)
            Text(
                d.regime ?: "Belum tersedia",
                color = regimeColor(d.regime),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            d.btcPrice?.let { Text("BTC: ${"%.2f".format(it)}", color = TextPrimary, fontSize = 13.sp) }
            d.btcAdx?.let { Text("ADX BTC: ${"%.1f".format(it)}", color = TextPrimary, fontSize = 13.sp) }
            d.allowBuy?.let {
                Text(
                    if (it) "BUY diizinkan" else "BUY dibatasi",
                    color = if (it) GreenPrimary else AmberWarn, fontSize = 13.sp
                )
            }
            d.allowSell?.let {
                Text(
                    if (it) "SELL diizinkan" else "SELL dibatasi",
                    color = if (it) GreenPrimary else AmberWarn, fontSize = 13.sp
                )
            }
        }
    }

    SectionTitle("Market Insight")
    val insight = listOfNotNull(
        d.summary?.takeIf { it.isNotBlank() },
        d.aiExplanation?.takeIf { it.isNotBlank() }
    )
    if (insight.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .neonPanel(TextTertiary)
                .padding(16.dp)
        ) {
            Text("Insight belum tersedia", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                "Backend belum mengirim ringkasan analisis. Tidak ada kesimpulan yang ditampilkan.",
                color = TextSecondary, fontSize = 12.sp
            )
        }
    } else {
        insight.forEach { text ->
            Text(
                text,
                color = TextPrimary,
                fontSize = 13.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .neonPanel(ElectricBlue)
                    .padding(14.dp)
            )
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun ErrorContent(message: String, disconnected: Boolean) {
    if (disconnected) {
        ConnectionPanel(false, "DISCONNECTED", "Tidak terhubung ke server bot. Data tidak tersedia.")
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .neonPanel(AmberWarn, RoundedCornerShape(14.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Warning, contentDescription = null, tint = AmberWarn)
            Spacer(Modifier.width(12.dp))
            Text(message, color = TextPrimary, fontSize = 13.sp)
        }
    }
    Spacer(Modifier.height(24.dp))
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        RadarPulse(active = false, accent = ElectricBlue, modifier = Modifier.size(140.dp))
        Spacer(Modifier.height(16.dp))
        Text("Analisis belum tersedia", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(
            "Pastikan bot berjalan di Termux, lalu tekan refresh.",
            color = TextSecondary, fontSize = 13.sp
        )
    }
}
