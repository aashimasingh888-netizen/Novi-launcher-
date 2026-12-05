package com.example

import com.example.core.backup.ThemeBackupManager
import com.example.domain.model.DefaultWidgetFactory
import com.example.domain.model.ExperienceId
import com.example.domain.model.ExperiencePresetFactory
import com.example.domain.model.NovaBackupPackage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeDnaBackupTest {

    @Test
    fun allElevenExperiencesHaveUniquePresetsAndDefaultWidgets() {
        val profiles = ExperiencePresetFactory.allDefaultProfiles()
        assertEquals(11, profiles.size)
        assertEquals(11, profiles.map { it.experienceId }.toSet().size)
        for (exp in ExperienceId.entries) {
            val widgets = DefaultWidgetFactory.builtInWidgetsFor(exp)
            assertTrue("Expected default widgets for ${exp.name}", widgets.size >= 2)
        }
    }

    @Test
    fun backupRoundTripAndValidationGuardsWork() {
        val manager = ThemeBackupManager()
        val original = NovaBackupPackage(
            schemaVersion = 1,
            exportedAtEpochMs = 1700000000000L,
            activeExperienceId = ExperienceId.GOOGLE_PIXEL.name,
            profiles = ExperiencePresetFactory.allDefaultProfiles(),
            placements = emptyList(),
            folders = emptyList(),
            customIcons = emptyList(),
            customWidgets = DefaultWidgetFactory.builtInWidgetsFor(ExperienceId.NOTHING_OS)
        )
        val json = manager.serialize(original).getOrThrow()
        val parsed = manager.parseAndValidate(json).getOrThrow()
        assertEquals(ExperienceId.GOOGLE_PIXEL.name, parsed.activeExperienceId)
        assertEquals(11, parsed.profiles.size)
        assertEquals(2, parsed.customWidgets.size)

        // Reject malformed/corrupted files cleanly
        assertTrue(manager.parseAndValidate("{invalid").isFailure)
        assertTrue(manager.parseAndValidate("").isFailure)
    }
}
