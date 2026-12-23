package com.annas.grafikmc.model

enum class AppTab(val title: String) {
    HOME("Home"),
    PERMISSIONS("Izin & Shizuku"),
    PROFILE("Profil")
}

enum class GrafikSection(val title: String, val badge: String) {
    TOUCH_ANTI_LAG("Bagian 1: Kontrol Layar Licin & Anti-Berat", "4 PRIORITAS"),
    MC_GRAPHICS("Bagian 2: Grafik Minecraft Enteng & Burik Pas", "6 OPSI MC"),
    ANGLE_ENGINE("Bagian 3: Engine Render ANGLE Full & GPU", "3 ENGINE")
}

enum class PresetLevel(val label: String) {
    LOW("Low"),
    SEDANG("Sedang"),
    MAX("Max")
}

enum class ShizukuStatus(val label: String, val detail: String) {
    DISCONNECTED("Shizuku Standby", "Aktifkan 3 izin dulu, lalu buka Access Shizuku & Allow"),
    CONNECTING("Membuka Shizuku...", "Memindai binder moe.shizuku.privileged.api"),
    CONNECTED("Shizuku Aktif (Allowed)", "Akses Shizuku diizinkan • Siap sinkronisasi profil FF")
}

data class PermissionItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val granted: Boolean = false
)

data class GameEntry(
    val packageName: String,
    val name: String,
    val tag: String,
    val installed: Boolean = false
)

data class GrafikOption(
    val id: String,
    val number: Int,
    val title: String,
    val description: String,
    val section: GrafikSection,
    val warningTag: String? = null
)

data class McGraphicsProfile(
    val renderScale: Float,
    val textureFilter: String,
    val lodBias: Float,
    val particleBudget: Int,
    val shadowQuality: String,
    val angleMode: String,
    val msaaEnabled: Boolean,
    val hwAaEnabled: Boolean,
    val touchBoostActive: Boolean,
    val lowLatencyQueue: Boolean,
    val dragStabilizer: Boolean,
    val fpsLockActive: Boolean,
    val healthScore: Int
)

data class GrafikState(
    val activeTab: AppTab = AppTab.HOME,
    val activePreset: PresetLevel? = null,
    val fpsTarget: Int = 60,
    val shaderSplit: Float = 0.5f,
    val shizukuStatus: ShizukuStatus = ShizukuStatus.DISCONNECTED,
    val shizukuAppInstalled: Boolean = false,
    val permissions: Map<String, Boolean> = defaultPermissions(),
    val games: List<GameEntry> = defaultGames(),
    val selectedGamePackage: String = "com.dts.freefireth",
    val toggles: Map<String, Boolean> = defaultOffToggles(),
    val lastStatus: String = "Semua opsi OFF (siap diaktifkan manual)",
    val saveBannerMessage: String? = null
) {
    val allThreePermissionsGranted: Boolean
        get() = defaultPermissions().keys.all { permissions[it] == true }

    companion object {
        fun defaultPermissions(): Map<String, Boolean> = mapOf(
            "perm_overlay" to false,
            "perm_usage" to false,
            "perm_storage_sync" to false
        )

        val permissionMeta: List<PermissionItem> = listOf(
            PermissionItem("perm_overlay", "1. Izin Overlay & Floating Radar", "Menampilkan indikator status & transisi profil game"),
            PermissionItem("perm_usage", "2. Izin Deteksi Game Aktif", "Mendeteksi Free Fire / FF Max saat tombol Play ditekan"),
            PermissionItem("perm_storage_sync", "3. Izin Sinkronisasi Profil Lokal", "Menyimpan preset & profil Grafik MC ke memori lokal")
        )

        fun defaultGames(): List<GameEntry> = listOf(
            GameEntry("com.dts.freefireth", "Free Fire", "FF Utama"),
            GameEntry("com.dts.freefiremax", "Free Fire MAX", "FF Max")
        )

        fun defaultOffToggles(): Map<String, Boolean> = allOptions.associate { it.id to false }

        val allOptions: List<GrafikOption> = listOf(
            GrafikOption("touch_boost", 1, "Pelicin Layar (Touch Response Boost)", "Meningkatkan sensitivitas sentuhan & mempercepat respons geser layar tanpa jeda", GrafikSection.TOUCH_ANTI_LAG),
            GrafikOption("low_latency_frame", 2, "Anti-Berat Geser Kamera (Low-Latency Frame)", "Memangkas antrean frame GPU agar gerakan layar mengikuti jari secara instan", GrafikSection.TOUCH_ANTI_LAG),
            GrafikOption("headshot_stabilizer", 3, "Headshot (Aim & Drag Stabilizer)", "Menjaga frame pacing tetap rata saat menarik tombol tembak agar aim tidak tersendat", GrafikSection.TOUCH_ANTI_LAG),
            GrafikOption("fps_lock", 4, "Kunci Performa & Anti-Drop FPS", "Menahan kecepatan CPU/GPU tetap stabil agar layar tidak mendadak berat saat war", GrafikSection.TOUCH_ANTI_LAG),
            GrafikOption("sharp_pixels", 5, "Sharp pixels", "Mematikan blur tekstur agar kotak piksel terlihat tajam, bersih, dan enteng", GrafikSection.MC_GRAPHICS),
            GrafikOption("pixel_angle", 6, "Pixel angle", "Menurunkan skala resolusi render lewat ANGLE agar karakter & map berbentuk piksel burik pas", GrafikSection.MC_GRAPHICS),
            GrafikOption("flat_block", 7, "Tekstur Datar (Flat Block)", "Menyederhanakan detail baju karakter & rumput menjadi blok warna datar ala MC", GrafikSection.MC_GRAPHICS),
            GrafikOption("low_mipmap", 8, "Mipmap Kotak Rendah (Low Mip)", "Memaksa GPU memuat tekstur ukuran terkecil agar beban memori grafis jauh lebih ringan", GrafikSection.MC_GRAPHICS),
            GrafikOption("lod_bias", 9, "Batas jarak tegas (LOD Bias)", "Memangkas detail objek dan vegetasi jarak jauh agar GPU tidak kerja berat", GrafikSection.MC_GRAPHICS),
            GrafikOption("trim_particles", 10, "Pangkas Bayangan & Partikel", "Mengurangi efek bayangan dan ledakan berat supaya layar tetap licin saat ramai efek", GrafikSection.MC_GRAPHICS),
            GrafikOption("angle_full", 11, "ANGLE Graphics Driver (Full)", "Mengalihkan render OpenGL ES ke Vulkan via ANGLE agar lebih stabil & suhu adem", GrafikSection.ANGLE_ENGINE),
            GrafikOption("force_4x_msaa", 12, "Force 4x MSAA", "Penghalus tepi objek (WAJIB matikan agar layar tidak berat & hasil kotak MC maksimal)", GrafikSection.ANGLE_ENGINE, "MATIKAN"),
            GrafikOption("hw_aa", 13, "Penghalus tepi hardware", "Filter penghalus garis GPU (matikan agar render lebih cepat dan geser layar makin enteng)", GrafikSection.ANGLE_ENGINE, "MATIKAN")
        )
    }
}
