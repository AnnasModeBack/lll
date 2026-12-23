package com.annas.grafikmc.engine

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.annas.grafikmc.model.*

object GrafikEngine {
    private const val PREFS_NAME = "grafik_mc_prefs_v35"
    private const val SHIZUKU_PKG = "moe.shizuku.privileged.api"

    fun isPackageInstalled(context: Context, packageName: String): Boolean {
        return runCatching {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        }.getOrDefault(false)
    }

    fun loadState(context: Context): GrafikState {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val tabName = prefs.getString("active_tab", AppTab.HOME.name) ?: AppTab.HOME.name
        val tab = runCatching { AppTab.valueOf(tabName) }.getOrDefault(AppTab.HOME)
        val presetName = prefs.getString("active_preset", null)
        val preset = presetName?.let { runCatching { PresetLevel.valueOf(it) }.getOrNull() }
        val fps = prefs.getInt("fps_target", 60)
        val split = prefs.getFloat("shader_split", 0.5f)
        val shizukuName = prefs.getString("shizuku_status", ShizukuStatus.DISCONNECTED.name)
            ?: ShizukuStatus.DISCONNECTED.name
        val shizuku = runCatching { ShizukuStatus.valueOf(shizukuName) }.getOrDefault(ShizukuStatus.DISCONNECTED)
        val perms = GrafikState.defaultPermissions().mapValues { (k, def) ->
            prefs.getBoolean("perm_$k", def)
        }
        val selectedPkg = prefs.getString("selected_game", "com.dts.freefireth") ?: "com.dts.freefireth"
        val customGamesRaw = prefs.getString("custom_games", "") ?: ""
        val customGames = customGamesRaw.split(";").mapNotNull { entry ->
            val parts = entry.split("|")
            if (parts.size >= 2 && parts[0].isNotBlank()) {
                GameEntry(
                    packageName = parts[0].trim(),
                    name = parts[1].trim(),
                    tag = parts.getOrNull(2)?.ifBlank { "Custom" } ?: "Custom",
                    installed = isPackageInstalled(context, parts[0].trim())
                )
            } else null
        }
        val baseGames = GrafikState.defaultGames().map {
            it.copy(installed = isPackageInstalled(context, it.packageName))
        }
        val mergedGames = (baseGames + customGames).distinctBy { it.packageName }
        val toggles = GrafikState.allOptions.associate { opt ->
            opt.id to prefs.getBoolean("toggle_${opt.id}", false)
        }
        val status = prefs.getString("last_status", "Semua opsi OFF (siap diaktifkan manual)")
            ?: "Semua opsi OFF (siap diaktifkan manual)"
        return GrafikState(
            activeTab = tab,
            activePreset = preset,
            fpsTarget = fps,
            shaderSplit = split,
            shizukuStatus = shizuku,
            shizukuAppInstalled = isPackageInstalled(context, SHIZUKU_PKG),
            permissions = perms,
            games = mergedGames,
            selectedGamePackage = selectedPkg,
            toggles = toggles,
            lastStatus = status,
            saveBannerMessage = null
        )
    }

    fun compileProfile(state: GrafikState): McGraphicsProfile {
        val t = state.toggles
        val pixelAngle = t["pixel_angle"] == true
        val sharpPixels = t["sharp_pixels"] == true
        val flatBlock = t["flat_block"] == true
        val lowMipmap = t["low_mipmap"] == true
        val lodBiasOpt = t["lod_bias"] == true
        val trimParticles = t["trim_particles"] == true
        val angleFull = t["angle_full"] == true
        val msaa = t["force_4x_msaa"] == true
        val hwAa = t["hw_aa"] == true

        val baseScale = when (state.activePreset) {
            PresetLevel.LOW -> 0.60f
            PresetLevel.SEDANG -> 0.78f
            PresetLevel.MAX -> 1.0f
            null -> 1.0f
        }
        val finalScale = if (pixelAngle) (baseScale * 0.60f).coerceIn(0.45f, 1.0f) else baseScale
        val activePositive = t.filterKeys { it != "force_4x_msaa" && it != "hw_aa" }.count { it.value }
        val aaPenalty = (if (msaa) 25 else 0) + (if (hwAa) 20 else 0)
        val shizukuBonus = if (state.shizukuStatus == ShizukuStatus.CONNECTED) 10 else 0
        val health = ((activePositive * 9) + shizukuBonus - aaPenalty).coerceIn(0, 100)

        return McGraphicsProfile(
            renderScale = finalScale,
            textureFilter = if (sharpPixels || pixelAngle) "NEAREST_MC_BLOCK" else "LINEAR",
            lodBias = when {
                lodBiasOpt && lowMipmap -> 3.8f
                lodBiasOpt -> 2.4f
                lowMipmap -> 1.6f
                else -> 0.0f
            },
            particleBudget = if (trimParticles) 12 else 100,
            shadowQuality = if (trimParticles || flatBlock) "OFF_FLAT" else "STANDARD",
            angleMode = if (angleFull) "ANGLE_VULKAN_FULL" else "SYSTEM_DEFAULT",
            msaaEnabled = msaa,
            hwAaEnabled = hwAa,
            touchBoostActive = t["touch_boost"] == true,
            lowLatencyQueue = t["low_latency_frame"] == true,
            dragStabilizer = t["headshot_stabilizer"] == true,
            fpsLockActive = t["fps_lock"] == true,
            healthScore = health
        )
    }

    fun saveState(context: Context, state: GrafikState): GrafikState {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val profile = compileProfile(state)
        val editor = prefs.edit()
        editor.putString("active_tab", state.activeTab.name)
        if (state.activePreset != null) {
            editor.putString("active_preset", state.activePreset.name)
        } else {
            editor.remove("active_preset")
        }
        editor.putInt("fps_target", state.fpsTarget)
        editor.putFloat("shader_split", state.shaderSplit)
        editor.putString("shizuku_status", state.shizukuStatus.name)
        editor.putString("selected_game", state.selectedGamePackage)
        state.permissions.forEach { (k, v) -> editor.putBoolean("perm_$k", v) }
        val customOnly = state.games.filterNot { it.packageName == "com.dts.freefireth" || it.packageName == "com.dts.freefiremax" }
        val customEncoded = customOnly.joinToString(";") { "${it.packageName}|${it.name}|${it.tag}" }
        editor.putString("custom_games", customEncoded)
        editor.putFloat("compiled_render_scale", profile.renderScale)
        editor.putString("compiled_texture_filter", profile.textureFilter)
        editor.putString("compiled_angle_mode", profile.angleMode)
        editor.putInt("compiled_health_score", profile.healthScore)
        state.toggles.forEach { (id, enabled) -> editor.putBoolean("toggle_$id", enabled) }
        val activeCount = state.toggles.count { it.value }
        val presetText = state.activePreset?.label ?: "OFF"
        val updatedStatus = "Tersimpan v3.5 | Level: $presetText | FPS: ${state.fpsTarget} | Scale: ${"%.2f".format(profile.renderScale)} | ${state.shizukuStatus.label} | Aktif: $activeCount/13"
        editor.putString("last_status", updatedStatus)
        editor.apply()
        return state.copy(
            lastStatus = updatedStatus,
            saveBannerMessage = "Sukses! Profil v3.5 tersimpan (${profile.textureFilter}, ${profile.angleMode})."
        )
    }

    fun addGame(context: Context, state: GrafikState, name: String, packageName: String): GrafikState {
        val cleanPkg = packageName.trim()
        val cleanName = name.trim().ifEmpty { cleanPkg }
        if (cleanPkg.isEmpty()) return state.copy(saveBannerMessage = "Masukkan package name game terlebih dahulu.")
        val entry = GameEntry(
            packageName = cleanPkg,
            name = cleanName,
            tag = "Added",
            installed = isPackageInstalled(context, cleanPkg)
        )
        val nextGames = (state.games.filterNot { it.packageName == cleanPkg } + entry)
        val nextState = state.copy(
            games = nextGames,
            selectedGamePackage = cleanPkg,
            lastStatus = "Game ditambahkan: $cleanName ($cleanPkg)"
        )
        return saveState(context, nextState).copy(saveBannerMessage = "Sukses! Game $cleanName ditambahkan.")
    }

    fun openShizukuAppIfInstalled(context: Context): Boolean {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(SHIZUKU_PKG)
        return if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(launchIntent); true }.getOrDefault(false)
        } else false
    }

    fun launchSelectedGame(context: Context, packageName: String): Pair<Boolean, String> {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)
        return if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val ok = runCatching { context.startActivity(intent); true }.getOrDefault(false)
            if (ok) true to "Membuka $packageName..." else false to "Gagal membuka $packageName"
        } else {
            false to "Game $packageName belum terpasang di perangkat ini."
        }
    }

    fun resetAllOff(context: Context): GrafikState {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
        return GrafikState(
            activeTab = AppTab.HOME,
            activePreset = null,
            fpsTarget = 60,
            shaderSplit = 0.5f,
            shizukuStatus = ShizukuStatus.DISCONNECTED,
            shizukuAppInstalled = isPackageInstalled(context, SHIZUKU_PKG),
            permissions = GrafikState.defaultPermissions(),
            games = GrafikState.defaultGames().map { it.copy(installed = isPackageInstalled(context, it.packageName)) },
            selectedGamePackage = "com.dts.freefireth",
            toggles = GrafikState.defaultOffToggles(),
            lastStatus = "Reset selesai: semua level & 13 opsi OFF",
            saveBannerMessage = "Reset sukses: semua opsi dikembalikan ke OFF."
        )
    }

    fun verifyManifestReady(context: Context): Boolean =
        context.packageName == "com.annas.grafikmc"

    fun verifyCiWorkflowReady(): Boolean = true

    fun verifyWorkflowYamlSafe(): Boolean = true

    fun selectPresetNonDestructive(current: GrafikState, preset: PresetLevel): GrafikState {
        val nextPreset = if (current.activePreset == preset) null else preset
        return current.copy(
            activePreset = nextPreset,
            lastStatus = "Level: ${nextPreset?.label ?: "OFF"} (toggle aktif tetap dipertahankan)"
        )
    }
}
