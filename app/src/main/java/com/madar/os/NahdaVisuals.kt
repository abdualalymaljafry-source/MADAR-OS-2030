package com.madar.os

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/** Original visual shell; no new SDK or continuous animation. */
internal val LocalReduceNahdaMotion = staticCompositionLocalOf { false }
internal val NahdaGold = Color(0xFFD5AD59)
internal val NahdaIvory = Color(0xFFF4EBDD)
internal val NahdaNight = Color(0xFF091B20)
internal val NahdaEmerald = Color(0xFF12483F)
internal val NahdaSapphire = Color(0xFF234267)

@Composable
internal fun NahdaEmblem(modifier: Modifier = Modifier, animate: Boolean = false) {
    val reduced = LocalReduceNahdaMotion.current
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val reveal by animateFloatAsState(
        if (entered || reduced || !animate) 1f else 0.86f,
        animationSpec = if (reduced) snap() else tween(260),
        label = "nahda-emblem"
    )
    Image(
        painterResource(R.drawable.ic_nahda_emblem),
        contentDescription = null,
        modifier = modifier.graphicsLayer { scaleX = reveal; scaleY = reveal }
    )
}

/** Accent stays on a dark gradient in both themes, guaranteeing a legible icon. */
@Composable
private fun SectionMedallion(
    @DrawableRes icon: Int,
    accent: Color,
    pressed: Boolean,
    motionIndex: Int
) {
    val reduced = LocalReduceNahdaMotion.current
    val scale by animateFloatAsState(
        if (pressed && !reduced) 0.88f else 1f,
        animationSpec = if (reduced) snap() else tween(100),
        label = "section-press"
    )
    val tilt by animateFloatAsState(
        if (pressed && !reduced) (if (motionIndex % 2 == 0) -7f else 7f) else 0f,
        animationSpec = if (reduced) snap() else tween(100),
        label = "section-tilt"
    )
    val shape = RoundedCornerShape(17.dp)
    Box(
        Modifier.size(56.dp).graphicsLayer { scaleX = scale; scaleY = scale; rotationZ = tilt }
            .clip(shape)
            .background(Brush.linearGradient(listOf(NahdaSapphire, NahdaNight)))
            .border(1.dp, Brush.linearGradient(listOf(accent.copy(alpha = 0.85f), accent.copy(alpha = 0.18f))), shape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawCircle(accent.copy(alpha = 0.12f), radius = size.width * 0.40f,
                center = Offset(size.width * 0.65f, size.height * 0.32f))
            drawCircle(accent.copy(alpha = 0.25f), radius = size.width * 0.38f,
                style = Stroke(0.75.dp.toPx()))
        }
        Icon(painterResource(icon), contentDescription = null, tint = accent, modifier = Modifier.size(29.dp))
    }
}

@Composable
internal fun NahdaSectionCard(
    title: String,
    description: String,
    @DrawableRes icon: Int,
    accent: Color,
    motionIndex: Int,
    arabic: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val shape = RoundedCornerShape(22.dp)
    val cs = MaterialTheme.colorScheme
    Card(
        onClick = onClick,
        modifier = modifier.heightIn(min = 155.dp),
        shape = shape,
        interactionSource = source,
        colors = CardDefaults.cardColors(containerColor = cs.surface, contentColor = cs.onSurface),
        border = BorderStroke(1.dp, cs.onSurface.copy(alpha = 0.12f))
    ) {
        Column(
            Modifier.fillMaxWidth()
                .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.09f), cs.surface.copy(alpha = 0f))))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                SectionMedallion(icon, accent, pressed, motionIndex)
                Spacer(Modifier.weight(1f))
                Icon(
                    painterResource(if (arabic) R.drawable.ic_chevron_left else R.drawable.ic_chevron_right),
                    contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(19.dp)
                )
            }
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(description, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
        }
    }
}

@Composable
internal fun NahdaHero(
    arabic: Boolean, records: Int, catalog: Int, personalReady: Boolean,
    catalogLoading: Boolean, catalogError: Boolean
) {
    val shape = RoundedCornerShape(28.dp)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = NahdaEmerald, contentColor = NahdaIvory),
        border = BorderStroke(1.dp, NahdaGold.copy(alpha = 0.5f))
    ) {
        Box(
            Modifier.fillMaxWidth().background(
                Brush.linearGradient(listOf(NahdaNight, NahdaEmerald, NahdaSapphire))
            )
        ) {
            Canvas(Modifier.matchParentSize()) {
                val center = Offset(size.width * 0.50f, size.height * 0.24f)
                val radius = size.minDimension * 0.45f
                // Original geometric ornament; static and behind content.
                for (ring in 0..2) {
                    val path = Path()
                    val r = radius * (1f + ring * 0.27f)
                    for (i in 0..15) {
                        val a = i * Math.PI / 8
                        val distance = if (i % 2 == 0) r else r * 0.80f
                        val x = center.x + (cos(a) * distance).toFloat()
                        val y = center.y + (sin(a) * distance).toFloat()
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    path.close()
                    drawPath(path, NahdaGold.copy(alpha = 0.11f), style = Stroke(0.75.dp.toPx()))
                }
            }
            Column(
                Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                NahdaEmblem(Modifier.size(86.dp), animate = true)
                Text(
                    if (arabic) "علمٌ يرتقي بك، وعملٌ يصنع مستقبلك" else "Knowledge lifts you. Action shapes your future.",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold, color = NahdaIvory,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Text(
                    if (arabic) "مساحتك الخاصة، تعمل دون اتصال" else "Your private offline workspace",
                    style = MaterialTheme.typography.bodyMedium, color = NahdaGold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                HorizontalDivider(color = NahdaGold.copy(alpha = 0.30f))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    HeroMetric(if (arabic) "بطاقات المكتبة" else "Library cards",
                        if (catalogLoading || catalogError) "—" else catalog.toString(), Modifier.weight(1f))
                    HeroMetric(if (arabic) "سجلاتك الخاصة" else "Private records",
                        if (personalReady) records.toString() else "—", Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun HeroMetric(label: String, value: String, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = NahdaGold, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(label, color = NahdaIvory, style = MaterialTheme.typography.bodySmall, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}
