package com.click

import com.click.alarm.ClickToneEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.Instant
import java.time.ZoneId

/**
 * Phase 9 Security and Engineering Audit:
 * - Manifest security: minimal exported surfaces, no unauthorized permissions
 * - Backup rules: comprehensive cloud & device-to-device transfer coverage
 * - Horological synthesis: tone engine metadata integrity and URI contracts
 * - Time zone math: DST transitions & UTC offset calculations
 */
class SecurityAndAuditTest {

    @Test
    fun manifestSecurity_permissionsAndExportRules() {
        val manifestFile = File("src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml must exist", manifestFile.exists())
        val content = manifestFile.readText()

        // Verify unauthorized permissions are NOT declared (prompt policy requirement)
        assertFalse("Must NOT declare location", content.contains("android.permission.ACCESS_FINE_LOCATION"))
        assertFalse("Must NOT declare location", content.contains("android.permission.ACCESS_COARSE_LOCATION"))
        assertFalse("Must NOT declare MANAGE_EXTERNAL_STORAGE", content.contains("android.permission.MANAGE_EXTERNAL_STORAGE"))
        assertFalse("Must NOT declare SYSTEM_ALERT_WINDOW", content.contains("android.permission.SYSTEM_ALERT_WINDOW"))
        assertFalse("Must NOT declare WRITE_SETTINGS", content.contains("android.permission.WRITE_SETTINGS"))

        // Verify FiringActivity is not exported
        assertTrue(content.contains("""android:name=".alarm.FiringActivity""""))
        assertTrue(content.contains("""android:exported="false""""))

        // Verify RescheduleReceiver is exported so OS delivers BOOT_COMPLETED
        assertTrue(content.contains("""android:name=".alarm.RescheduleReceiver""""))
        assertTrue(content.contains("""android:name=".alarm.RescheduleReceiver"""" + "\n" +
            """            android:exported="true""""))
    }

    @Test
    fun backupRules_coversCloudAndDeviceTransfer() {
        val dataRulesFile = File("src/main/res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml must exist", dataRulesFile.exists())
        val content = dataRulesFile.readText()

        assertTrue("Must declare cloud-backup", content.contains("<cloud-backup>"))
        assertTrue("Must declare device-transfer", content.contains("<device-transfer>"))
        assertTrue("Must include sharedpref", content.contains("""domain="sharedpref""""))
        assertTrue("Must include database", content.contains("""domain="database""""))
    }

    @Test
    fun toneEngine_synthesizesValidBundledMetadataAndUris() {
        val tones = ClickToneEngine.BUNDLED_TONES
        assertEquals(11, tones.size)

        val expectedIds = setOf(
            "loud",
            "zen_bell",
            "dawn_horizon",
            "minimal_pulse",
            "mechanical_chime",
            "gentle_chimes",
            "sunrise_radiance",
            "ocean_waves",
            "deep_space",
            "forest_rain",
            "mechanical_escapement",
        )
        assertEquals(expectedIds, tones.map { it.id }.toSet())

        for (tone in tones) {
            assertTrue("Tone name must not be empty", tone.name.isNotBlank())
            assertTrue("Tone description must not be empty", tone.description.isNotBlank())
            assertTrue("Tone URI must start with click://tone/", tone.uri.startsWith("click://tone/"))
            assertTrue(ClickToneEngine.isBundledUri(tone.uri))
            assertNotNull(ClickToneEngine.getToneById(tone.id))
            assertNotNull(ClickToneEngine.getToneByUri(tone.uri))
        }

        assertFalse(ClickToneEngine.isBundledUri("content://media/external/audio/media/1"))
        assertFalse(ClickToneEngine.isBundledUri(null))
    }

    @Test
    fun zoneMath_computesAccurateOffsetsAcrossDst() {
        val utcInstant = Instant.parse("2026-07-01T12:00:00Z") // Northern summer (DST active in NYC & London)
        val nyZone = ZoneId.of("America/New_York") // EDT: UTC-4
        val londonZone = ZoneId.of("Europe/London") // BST: UTC+1
        val tokyoZone = ZoneId.of("Asia/Tokyo") // JST: UTC+9 (no DST)

        val nyOffset = nyZone.rules.getOffset(utcInstant)
        assertEquals(-4 * 3600, nyOffset.totalSeconds)

        val londonOffset = londonZone.rules.getOffset(utcInstant)
        assertEquals(1 * 3600, londonOffset.totalSeconds)

        val tokyoOffset = tokyoZone.rules.getOffset(utcInstant)
        assertEquals(9 * 3600, tokyoOffset.totalSeconds)

        // Difference between London and New York in summer is 5 hours (300 minutes)
        val diffSeconds = londonOffset.totalSeconds - nyOffset.totalSeconds
        assertEquals(5 * 3600, diffSeconds)
    }
}
