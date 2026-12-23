package com.annas.grafikmc.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.annas.grafikmc.R
import com.annas.grafikmc.engine.GrafikEngine
import com.annas.grafikmc.model.*
import com.annas.grafikmc.ui.components.EffectBoxCard
import com.annas.grafikmc.ui.components.ElementBoxOverlay
import com.annas.grafikmc.ui.theme.*

@Composable
fun GrafikMCScreen(
    state: GrafikState,
    onSelectTab: (AppTab) -> Unit,
    onTogglePermission: (String, Boolean) -> Unit,
    onGrantAllPermissions: () -> Unit,
    onRequestShizukuAccess: () -> Unit,
    onAllowShizuku: () -> Unit,
    onDismissShizukuDialog: () -> Unit,
    showShizukuDialog: Boolean,
    onAddGame: (String, String) -> Unit,
    onSelectGame: (String) -> Unit,
    onPlayGame: (String) -> Unit,
    onSelectPreset: (PresetLevel) -> Unit,
    onSelectFps: (Int) -> Unit,
    onToggleOption: (String, Boolean) -> Unit,
    onShaderSplitChange: (Float) -> Unit,
    onSave: () -> Unit,
    onReset: () -> Unit,
    onDismissBanner: () -> Unit
) {
    val activeCount = state.toggles.count { it.value }
    val profile = remember(state) { GrafikEngine.compileProfile(state) }
    val grantedCount = state.permissions.count { it.value }
    val selectedGame = state.games.firstOrNull { it.packageName == state.selectedGamePackage } ?: state.games.first()

    if (showShizukuDialog) {
        AlertDialog(
            onDismissRequest = onDismissShizukuDialog,
            containerColor = CardElevated,
            title = { Text("Access Shizuku", color = AccentCyan, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Izinkan Grafik MC v3.5 mengakses layanan Shizuku untuk sinkronisasi profil FF & ANGLE?", color = TextPrimary)
                    Text(
                        if (state.shizukuAppInstalled) "Aplikasi Shizuku terdeteksi di perangkat." else "Aplikasi Shizuku belum terpasang; mode simulasi binder lokal siap dipakai.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            },
            confirmButton = {
                Button(onClick = onAllowShizuku, colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald)) {
                    Text("Allow", color = Color(0xFF042F2E), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = onDismissShizukuDialog) {
                    Text("Deny", color = TextPrimary)
                }
            }
        )
    }

    Scaffold(
        containerColor = BgDark,
        bottomBar = {
            NavigationBar(containerColor = CardDark) {
                AppTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = state.activeTab == tab,
                        onClick = { onSelectTab(tab) },
                        label = { Text(tab.title) },
                        icon = {}
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(BgDark)
                .padding(innerPadding)
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(top = 14.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Grafik MC v3.5", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text(state.lastStatus, style = MaterialTheme.typography.labelMedium, color = AccentEmerald)
                    AnimatedVisibility(visible = state.saveBannerMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = AccentEmerald.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, AccentEmerald),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    state.saveBannerMessage ?: "",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AccentEmerald,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = onDismissBanner) {
                                    Text("OK", color = TextPrimary)
                                }
                            }
                        }
                    }
                }
            }

            when (state.activeTab) {
                AppTab.PROFILE -> {
                    item {
                        ProfileHeroCard(
                            grantedCount = grantedCount,
                            shizukuStatus = state.shizukuStatus,
                            onGoPermissions = { onSelectTab(AppTab.PERMISSIONS) }
                        )
                    }
                    item {
                        PermissionsGateCard(
                            permissions = state.permissions,
                            shizukuStatus = state.shizukuStatus,
                            allGranted = state.allThreePermissionsGranted,
                            onTogglePermission = onTogglePermission,
                            onGrantAll = onGrantAllPermissions,
                            onAccessShizuku = onRequestShizukuAccess
                        )
                    }
                }

                AppTab.PERMISSIONS -> {
                    item {
                        PermissionsGateCard(
                            permissions = state.permissions,
                            shizukuStatus = state.shizukuStatus,
                            allGranted = state.allThreePermissionsGranted,
                            onTogglePermission = onTogglePermission,
                            onGrantAll = onGrantAllPermissions,
                            onAccessShizuku = onRequestShizukuAccess
                        )
                    }
                }

                AppTab.HOME -> {
                    item {
                        EffectBoxCard(
                            activeCount = activeCount,
                            totalCount = GrafikState.allOptions.size,
                            presetLabel = state.activePreset?.label ?: "OFF",
                            fpsTarget = state.fpsTarget,
                            shizukuStatus = state.shizukuStatus,
                            profile = profile,
                            onConnectShizuku = onRequestShizukuAccess
                        )
                    }
                    item {
                        GameLauncherCard(
                            games = state.games,
                            selectedGame = selectedGame,
                            onSelectGame = onSelectGame,
                            onAddGame = onAddGame,
                            onPlayGame = { onPlayGame(selectedGame.packageName) }
                        )
                    }
                    item { LiveTelemetryCard(profile = profile, activeCount = activeCount) }
                    item { LiveShaderBoxCard(state.shaderSplit, onShaderSplitChange) }
                    item { PresetLevelBoxCard(state.activePreset, state.fpsTarget, onSelectPreset, onSelectFps) }

                    GrafikSection.entries.forEach { section ->
                        val sectionOptions = GrafikState.allOptions.filter { it.section == section }
                        item {
                            Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(section.title, style = MaterialTheme.typography.titleMedium, color = AccentCyan, modifier = Modifier.weight(1f))
                                Surface(shape = RoundedCornerShape(6.dp), color = CardElevated, border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.25f))) {
                                    Text(section.badge, style = MaterialTheme.typography.labelMedium, color = TextSecondary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                }
                            }
                        }
                        items(sectionOptions, key = { it.id }) { option ->
                            OptionSwitchCard(option = option, checked = state.toggles[option.id] ?: false, onCheckedChange = { enabled -> onToggleOption(option.id, enabled) })
                        }
                    }

                    item {
                        Surface(shape = RoundedCornerShape(16.dp), color = CardDark, border = BorderStroke(1.dp, CardBorder), modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
                            Box {
                                ElementBoxOverlay(accentColor = AccentCyan, isActive = activeCount > 0)
                                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(onClick = onSave, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald)) {
                                        Text("Save", color = Color(0xFF042F2E), fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(onClick = onReset, modifier = Modifier.weight(1f), border = BorderStroke(1.dp, CardBorder)) {
                                        Text("Reset (OFF)", color = TextPrimary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileHeroCard(grantedCount: Int, shizukuStatus: ShizukuStatus, onGoPermissions: () -> Unit) {
    Surface(shape = RoundedCornerShape(18.dp), color = CardDark, border = BorderStroke(1.5.dp, AccentViolet.copy(alpha = 0.7f)), modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.background(Brush.horizontalGradient(listOf(CardElevated, CardDark)))) {
            ElementBoxOverlay(accentColor = AccentViolet, isActive = true)
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Image(painter = painterResource(id = R.drawable.ic_launcher_hd), contentDescription = "Profil Grafik MC", modifier = Modifier.size(54.dp).clip(RoundedCornerShape(14.dp)))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Annas • Grafik MC v3.5", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Text("Izin: $grantedCount/3 • ${shizukuStatus.label}", style = MaterialTheme.typography.labelMedium, color = AccentEmerald)
                    }
                }
                Button(onClick = onGoPermissions, colors = ButtonDefaults.buttonColors(containerColor = AccentCyan)) {
                    Text("Buka Kotak 3 Izin & Access Shizuku", color = Color(0xFF050A12), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun PermissionsGateCard(
    permissions: Map<String, Boolean>,
    shizukuStatus: ShizukuStatus,
    allGranted: Boolean,
    onTogglePermission: (String, Boolean) -> Unit,
    onGrantAll: () -> Unit,
    onAccessShizuku: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "perm_anim")
    val pulse by transition.animateFloat(0.35f, 1.0f, infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "perm_pulse")
    val borderColor by animateColorAsState(if (allGranted) AccentEmerald.copy(alpha = pulse) else WarnAmber.copy(alpha = pulse), label = "perm_border")

    Surface(shape = RoundedCornerShape(18.dp), color = CardDark, border = BorderStroke(1.5.dp, borderColor), modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.background(Brush.verticalGradient(listOf(CardElevated, CardDark)))) {
            ElementBoxOverlay(accentColor = if (allGranted) AccentEmerald else WarnAmber, isActive = true)
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("KOTAK 3 IZIN WAJIB (ANIMASI AKTIF)", style = MaterialTheme.typography.labelMedium, color = AccentCyan, fontWeight = FontWeight.Bold)
                GrafikState.permissionMeta.forEach { item ->
                    val granted = permissions[item.id] == true
                    Surface(shape = RoundedCornerShape(12.dp), color = BgDark.copy(alpha = 0.85f), border = BorderStroke(1.dp, if (granted) AccentEmerald else CardBorder), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(item.subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                            Switch(checked = granted, onCheckedChange = { onTogglePermission(item.id, it) }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AccentEmerald))
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onGrantAll, modifier = Modifier.weight(1f)) {
                        Text("Izinkan Semua", color = TextPrimary)
                    }
                    Button(
                        onClick = onAccessShizuku,
                        enabled = allGranted,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald)
                    ) {
                        Text(
                            if (shizukuStatus == ShizukuStatus.CONNECTED) "Shizuku Allowed" else "Access Shizuku",
                            color = Color(0xFF042F2E),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (!allGranted) {
                    Text("Aktifkan 3 izin di atas terlebih dahulu agar Access Shizuku terbuka.", style = MaterialTheme.typography.bodyMedium, color = WarnAmber)
                }
            }
        }
    }
}

@Composable
private fun GameLauncherCard(
    games: List<GameEntry>,
    selectedGame: GameEntry,
    onSelectGame: (String) -> Unit,
    onAddGame: (String, String) -> Unit,
    onPlayGame: () -> Unit
) {
    var nameInput by remember { mutableStateOf("") }
    var pkgInput by remember { mutableStateOf("") }

    Surface(shape = RoundedCornerShape(18.dp), color = CardDark, border = BorderStroke(1.2.dp, AccentEmerald.copy(alpha = 0.65f)), modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.background(Brush.horizontalGradient(listOf(CardDark, CardElevated)))) {
            ElementBoxOverlay(accentColor = AccentEmerald, isActive = true)
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("ADD GAME FF & PLAY GAME", style = MaterialTheme.typography.labelMedium, color = AccentEmerald, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    games.take(4).forEach { game ->
                        FilterChip(
                            selected = game.packageName == selectedGame.packageName,
                            onClick = { onSelectGame(game.packageName) },
                            label = { Text(game.name) }
                        )
                    }
                }
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Nama Game (mis. FF Beta)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pkgInput,
                    onValueChange = { pkgInput = it },
                    label = { Text("Package Name (mis. com.dts.freefireth)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            onAddGame(nameInput, pkgInput)
                            nameInput = ""
                            pkgInput = ""
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Add Game FF", color = TextPrimary)
                    }
                    Button(
                        onClick = onPlayGame,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentCyan)
                    ) {
                        Text("Play ${selectedGame.name}", color = Color(0xFF050A12), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveTelemetryCard(profile: McGraphicsProfile, activeCount: Int) {
    Surface(shape = RoundedCornerShape(16.dp), color = CardDark, border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.45f)), modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.background(Brush.horizontalGradient(listOf(CardDark, CardElevated)))) {
            ElementBoxOverlay(accentColor = AccentCyan, isActive = activeCount > 0)
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("TELEMETRI ENGINE LIVE", style = MaterialTheme.typography.labelMedium, color = AccentCyan, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Touch: ${if (profile.touchBoostActive) "ON" else "OFF"}", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                    Text("LowLat: ${if (profile.lowLatencyQueue) "ON" else "OFF"}", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                    Text("Drag: ${if (profile.dragStabilizer) "ON" else "OFF"}", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                    Text("FPSLock: ${if (profile.fpsLockActive) "ON" else "OFF"}", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                }
                Text("Shadow: ${profile.shadowQuality} • Render: ${"%.2f".format(profile.renderScale)}x • Health: ${profile.healthScore}%", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }
    }
}

@Composable
private fun LiveShaderBoxCard(shaderSplit: Float, onShaderSplitChange: (Float) -> Unit) {
    val shimmer by rememberInfiniteTransition(label = "shader_shimmer").animateFloat(0.35f, 0.92f, infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Reverse), label = "shimmer")
    Surface(shape = RoundedCornerShape(18.dp), color = CardDark, border = BorderStroke(1.dp, AccentViolet.copy(alpha = shimmer)), modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.background(Brush.verticalGradient(listOf(CardElevated, CardDark)))) {
            ElementBoxOverlay(accentColor = AccentViolet, isActive = true)
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Live shader v3.5 (Cyber vs Voxel)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Surface(shape = RoundedCornerShape(6.dp), color = AccentEmerald.copy(alpha = 0.16f)) {
                        Text("Split ${(shaderSplit * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = AccentEmerald, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                }
                Box(modifier = Modifier.fillMaxWidth().height(205.dp).clip(RoundedCornerShape(12.dp)).pointerInput(Unit) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        onShaderSplitChange((change.position.x / size.width.toFloat()).coerceIn(0f, 1f))
                    }
                }) {
                    Image(painter = painterResource(id = R.drawable.live_shader_preview_v35), contentDescription = "Preview Live Shader v3.5", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val x = size.width * shaderSplit
                        drawLine(Color.White, Offset(x, 0f), Offset(x, size.height), 4f)
                        drawCircle(AccentEmerald, 16f, Offset(x, size.height / 2f))
                    }
                }
                Slider(value = shaderSplit, onValueChange = onShaderSplitChange, colors = SliderDefaults.colors(thumbColor = AccentEmerald, activeTrackColor = AccentEmerald))
            }
        }
    }
}

@Composable
private fun PresetLevelBoxCard(activePreset: PresetLevel?, fpsTarget: Int, onSelectPreset: (PresetLevel) -> Unit, onSelectFps: (Int) -> Unit) {
    val activeBorder by animateColorAsState(if (activePreset != null) AccentCyan.copy(alpha = 0.7f) else CardBorder, label = "preset_border")
    Surface(shape = RoundedCornerShape(18.dp), color = CardDark, border = BorderStroke(1.dp, activeBorder), modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.background(Brush.horizontalGradient(listOf(CardDark, CardElevated)))) {
            ElementBoxOverlay(accentColor = AccentCyan, isActive = activePreset != null)
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Level grafik (awal OFF, pindah tidak mematikan toggle)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PresetLevel.entries.forEach { level ->
                        FilterChip(selected = activePreset == level, onClick = { onSelectPreset(level) }, label = { Text(level.label) })
                    }
                }
                Text("FPS", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(30, 60, 90, 120).forEach { fps ->
                        FilterChip(selected = fpsTarget == fps, onClick = { onSelectFps(fps) }, label = { Text("$fps") })
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionSwitchCard(option: GrafikOption, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val borderColor by animateColorAsState(if (checked) AccentEmerald.copy(alpha = 0.85f) else CardBorder, label = "card_border")
    Surface(shape = RoundedCornerShape(16.dp), color = if (checked) CardElevated else CardDark, border = BorderStroke(1.dp, borderColor), modifier = Modifier.fillMaxWidth()) {
        Box {
            ElementBoxOverlay(accentColor = if (option.warningTag != null) WarnAmber else AccentEmerald, isActive = checked)
            Row(modifier = Modifier.fillMaxWidth().padding(end = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.width(5.dp).height(78.dp).background(if (checked) AccentEmerald else CardBorder.copy(alpha = 0.5f)))
                Row(modifier = Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${option.number}. ${option.title}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(option.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        if (option.warningTag != null) {
                            Text("Rekomendasi: ${option.warningTag}", style = MaterialTheme.typography.labelMedium, color = WarnAmber)
                        }
                    }
                    Switch(checked = checked, onCheckedChange = onCheckedChange, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AccentEmerald))
                }
            }
        }
    }
}
