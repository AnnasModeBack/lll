package com.annas.grafikmc.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.annas.grafikmc.R
import com.annas.grafikmc.model.McGraphicsProfile
import com.annas.grafikmc.model.ShizukuStatus
import com.annas.grafikmc.ui.theme.*

@Composable
fun EffectBoxCard(
    activeCount: Int,
    totalCount: Int,
    presetLabel: String,
    fpsTarget: Int,
    shizukuStatus: ShizukuStatus,
    profile: McGraphicsProfile,
    onConnectShizuku: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "effect_box_anim")
    val pulse by transition.animateFloat(0.45f, 1.0f, infiniteRepeatable(tween(1300, easing = LinearEasing), RepeatMode.Reverse), label = "pulse")
    val borderColor by animateColorAsState(if (activeCount > 0 || shizukuStatus == ShizukuStatus.CONNECTED) AccentEmerald.copy(alpha = pulse) else AccentCyan.copy(alpha = 0.78f), label = "border_color")
    val progress by animateFloatAsState((activeCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f), tween(300), label = "progress_anim")

    Surface(shape = RoundedCornerShape(18.dp), color = CardDark, border = BorderStroke(1.5.dp, borderColor), modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.background(Brush.horizontalGradient(listOf(CardElevated, CardDark)))) {
            ElementBoxOverlay(accentColor = AccentEmerald, isActive = activeCount > 0)
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Image(painter = painterResource(id = R.drawable.ic_launcher_hd), contentDescription = "Icon HD Grafik MC", modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)))
                        Surface(shape = RoundedCornerShape(8.dp), color = AccentCyan.copy(alpha = 0.18f)) {
                            Text("EFFECT BOX v3.5 PRO", style = MaterialTheme.typography.labelMedium, color = AccentCyan, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                    }
                    Text("$activeCount / $totalCount AKTIF", style = MaterialTheme.typography.labelMedium, color = if (activeCount > 0) AccentEmerald else TextSecondary, fontWeight = FontWeight.Bold)
                }
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(99.dp)), color = AccentEmerald, trackColor = BgDark)
                Surface(shape = RoundedCornerShape(14.dp), color = BgDark.copy(alpha = 0.85f), border = BorderStroke(1.dp, if (shizukuStatus == ShizukuStatus.CONNECTED) AccentEmerald.copy(alpha = 0.7f) else AccentViolet.copy(alpha = 0.55f)), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ShizukuRadarCanvas(isConnected = shizukuStatus == ShizukuStatus.CONNECTED, isConnecting = shizukuStatus == ShizukuStatus.CONNECTING, modifier = Modifier.size(56.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(shizukuStatus.label, style = MaterialTheme.typography.titleMedium, color = if (shizukuStatus == ShizukuStatus.CONNECTED) AccentEmerald else TextPrimary)
                            Text(shizukuStatus.detail, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                        FilledTonalButton(onClick = onConnectShizuku, enabled = shizukuStatus != ShizukuStatus.CONNECTING) {
                            Text(if (shizukuStatus == ShizukuStatus.CONNECTED) "Allowed" else "Access")
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Level: $presetLabel | FPS: $fpsTarget", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                    Text("Scale: ${"%.2f".format(profile.renderScale)}x | Skor: ${profile.healthScore}%", style = MaterialTheme.typography.labelMedium, color = AccentViolet)
                }
                Text("Filter: ${profile.textureFilter} | LOD: ${profile.lodBias} | Partikel: ${profile.particleBudget}% | Engine: ${profile.angleMode}", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                if (profile.msaaEnabled || profile.hwAaEnabled) {
                    Text("Peringatan: Anti-aliasing aktif (MSAA=${profile.msaaEnabled}, HW_AA=${profile.hwAaEnabled}) - matikan untuk efek kotak MC maksimal.", style = MaterialTheme.typography.bodyMedium, color = WarnAmber)
                }
            }
        }
    }
}
