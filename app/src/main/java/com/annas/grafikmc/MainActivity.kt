package com.annas.grafikmc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.annas.grafikmc.engine.GrafikEngine
import com.annas.grafikmc.model.AppTab
import com.annas.grafikmc.model.ShizukuStatus
import com.annas.grafikmc.ui.screens.GrafikMCScreen
import com.annas.grafikmc.ui.theme.GrafikMCTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GrafikMCTheme {
                val context = this@MainActivity
                val scope = rememberCoroutineScope()
                var state by remember { mutableStateOf(GrafikEngine.loadState(context)) }
                var showShizukuDialog by remember { mutableStateOf(false) }

                GrafikMCScreen(
                    state = state,
                    onSelectTab = { tab: AppTab -> state = state.copy(activeTab = tab, saveBannerMessage = null) },
                    onTogglePermission = { id, granted ->
                        val next = state.permissions.toMutableMap().apply { put(id, granted) }
                        state = state.copy(permissions = next, lastStatus = "Izin diperbarui (${next.count { it.value }}/3)")
                    },
                    onGrantAllPermissions = {
                        val next = state.permissions.mapValues { true }
                        state = state.copy(permissions = next, lastStatus = "Semua 3 izin aktif! Siap Access Shizuku.")
                    },
                    onRequestShizukuAccess = {
                        if (!state.allThreePermissionsGranted) {
                            state = state.copy(
                                activeTab = AppTab.PERMISSIONS,
                                saveBannerMessage = "Aktifkan 3 izin terlebih dahulu sebelum Access Shizuku."
                            )
                        } else {
                            GrafikEngine.openShizukuAppIfInstalled(context)
                            showShizukuDialog = true
                        }
                    },
                    onAllowShizuku = {
                        showShizukuDialog = false
                        scope.launch {
                            state = state.copy(shizukuStatus = ShizukuStatus.CONNECTING, lastStatus = "Mengaktifkan Shizuku...")
                            delay(500)
                            val updated = state.copy(shizukuStatus = ShizukuStatus.CONNECTED, activeTab = AppTab.HOME)
                            state = GrafikEngine.saveState(context, updated).copy(
                                saveBannerMessage = "Sukses! Shizuku diizinkan (Allowed) & siap di Home."
                            )
                        }
                    },
                    onDismissShizukuDialog = { showShizukuDialog = false },
                    onAddGame = { name, pkg -> state = GrafikEngine.addGame(context, state, name, pkg) },
                    onSelectGame = { pkg -> state = state.copy(selectedGamePackage = pkg) },
                    onPlayGame = { pkg ->
                        val (ok, msg) = GrafikEngine.launchSelectedGame(context, pkg)
                        state = state.copy(lastStatus = msg, saveBannerMessage = if (ok) "Membuka game: $pkg" else msg)
                    },
                    onSelectPreset = { preset -> state = GrafikEngine.selectPresetNonDestructive(state, preset) },
                    onSelectFps = { fps -> state = state.copy(fpsTarget = fps) },
                    onToggleOption = { id, enabled ->
                        val nextMap = state.toggles.toMutableMap().apply { put(id, enabled) }
                        state = state.copy(toggles = nextMap, lastStatus = "Diubah manual (belum disimpan ke disk)")
                    },
                    onShaderSplitChange = { split -> state = state.copy(shaderSplit = split) },
                    onSave = { state = GrafikEngine.saveState(context, state) },
                    onReset = { state = GrafikEngine.resetAllOff(context) },
                    onDismissBanner = { state = state.copy(saveBannerMessage = null) }
                )
            }
        }
    }
}
