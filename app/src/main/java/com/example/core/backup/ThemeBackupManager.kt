package com.example.core.backup

import com.example.domain.model.ExperienceId
import com.example.domain.model.NovaBackupPackage
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class ThemeBackupManager {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(NovaBackupPackage::class.java).indent("  ")

    companion object {
        private const val MAX_IMPORT_BYTES = 5 * 1024 * 1024 // 5 MB safety guard
        private const val SUPPORTED_SCHEMA_VERSION = 1
    }

    fun serialize(backup: NovaBackupPackage): Result<String> = runCatching {
        adapter.toJson(backup)
    }

    fun parseAndValidate(rawJson: String): Result<NovaBackupPackage> = runCatching {
        if (rawJson.isBlank()) error("Backup file is empty.")
        if (rawJson.toByteArray(Charsets.UTF_8).size > MAX_IMPORT_BYTES) {
            error("Backup package exceeds 5 MB security limit.")
        }
        val parsed = adapter.fromJson(rawJson) ?: error("Invalid Nova backup JSON structure.")
        if (parsed.schemaVersion != SUPPORTED_SCHEMA_VERSION) {
            error("Unsupported backup schema version: ${parsed.schemaVersion}")
        }
        val validIds = ExperienceId.entries.map { it.name }.toSet()
        val sanitizedProfiles = parsed.profiles
            .filter { it.experienceId in validIds }
            .map { profile ->
                profile.copy(
                    gridColumns = profile.gridColumns.coerceIn(3, 7),
                    gridRows = profile.gridRows.coerceIn(4, 8),
                    iconSizeDp = profile.iconSizeDp.coerceIn(36, 76),
                    iconSpacingDp = profile.iconSpacingDp.coerceIn(4, 28),
                    dockColumns = profile.dockColumns.coerceIn(3, 6),
                    drawerColumns = profile.drawerColumns.coerceIn(3, 6),
                    widgetCornerRadiusDp = profile.widgetCornerRadiusDp.coerceIn(0, 36),
                    wallpaperDim = profile.wallpaperDim.coerceIn(0f, 0.85f),
                    wallpaperScale = profile.wallpaperScale.coerceIn(1.0f, 1.8f),
                    homePageCount = profile.homePageCount.coerceIn(1, 5)
                )
            }
        if (sanitizedProfiles.isEmpty()) {
            error("Backup does not contain any valid Experience profiles.")
        }
        val safeActive = if (parsed.activeExperienceId in validIds) {
            parsed.activeExperienceId
        } else {
            ExperienceId.NOTHING_OS.name
        }
        parsed.copy(
            activeExperienceId = safeActive,
            profiles = sanitizedProfiles,
            placements = parsed.placements.filter { it.experienceId in validIds },
            folders = parsed.folders.filter { it.experienceId in validIds }
        )
    }
}
