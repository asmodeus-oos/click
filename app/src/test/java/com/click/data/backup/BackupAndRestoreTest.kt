package com.click.data.backup

import com.click.data.db.AlarmEntity
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pure unit tests verifying Phase 8 Versioned Backup & Restore architecture:
 * - Round-trip serialization & deserialization
 * - Schema version validation
 * - 512 KB size limit defense
 * - Defensive clamping & out-of-bounds sanitation
 * - Single-alarm sharing format
 */
class BackupAndRestoreTest {

    @Test
    fun serializeAndParse_roundTripsCorrectly() {
        val originalSettings = BackupSettings(
            themeMode = "dark",
            monetEnabled = true,
            use24h = true,
            showMilliseconds = true,
            singleTimer = false,
            defaultSnoozeMinutes = 15,
        )
        val originalAlarm = AlarmEntity(
            id = 0L,
            hour = 6,
            minute = 30,
            daysBitmask = 31,
            label = "Morning Workout",
            enabled = true,
            ringtoneUri = "click://tone/loud",
            vibrate = true,
            snoozeMinutes = 10,
            volumeRampSec = 20,
            vibration = "standard",
            maxSnoozes = 3,
            challenge = "math_easy",
            themeVariant = "amber",
        )
        val payload = BackupPayload(
            schemaVersion = BackupSerializer.CURRENT_SCHEMA_VERSION,
            appVersion = "1.0.0",
            exportedAt = 1728259200000L,
            settings = originalSettings,
            alarms = listOf(originalAlarm),
        )

        val json = BackupSerializer.serialize(payload)
        val result = BackupSerializer.parse(json)

        assertTrue(result is BackupSerializer.ParseResult.Success)
        val parsed = (result as BackupSerializer.ParseResult.Success).payload

        assertEquals(1, parsed.schemaVersion)
        assertEquals("1.0.0", parsed.appVersion)
        assertEquals(1728259200000L, parsed.exportedAt)

        assertNotNull(parsed.settings)
        assertEquals("dark", parsed.settings?.themeMode)
        assertTrue(parsed.settings!!.monetEnabled)
        assertTrue(parsed.settings!!.use24h)
        assertTrue(parsed.settings!!.showMilliseconds)
        assertEquals(15, parsed.settings!!.defaultSnoozeMinutes)

        assertEquals(1, parsed.alarms.size)
        val alarm = parsed.alarms[0]
        assertEquals(6, alarm.hour)
        assertEquals(30, alarm.minute)
        assertEquals(31, alarm.daysBitmask)
        assertEquals("Morning Workout", alarm.label)
        assertEquals("click://tone/loud", alarm.ringtoneUri)
        assertEquals("amber", alarm.themeVariant)
    }

    @Test
    fun parse_rejectsPayloadExceedingSizeLimit() {
        val hugeString = "x".repeat(513 * 1024)
        val result = BackupSerializer.parse(hugeString)
        assertTrue(result is BackupSerializer.ParseResult.Error)
        assertTrue((result as BackupSerializer.ParseResult.Error).message.contains("512 KB"))
    }

    @Test
    fun parse_rejectsMalformedJson() {
        val malformed = "{ this is definitely not valid json"
        val result = BackupSerializer.parse(malformed)
        assertTrue(result is BackupSerializer.ParseResult.Error)
        assertTrue((result as BackupSerializer.ParseResult.Error).message.contains("Invalid JSON structure"))
    }

    @Test
    fun parse_rejectsInvalidSchemaVersion() {
        val invalidSchema = """{"schemaVersion": 999}"""
        val result = BackupSerializer.parse(invalidSchema)
        assertTrue(result is BackupSerializer.ParseResult.Error)
        assertTrue((result as BackupSerializer.ParseResult.Error).message.contains("Unsupported backup schema version"))
    }

    @Test
    fun parse_clampsAndSanitizesInvalidRanges() {
        val dirtyJson = """
        {
          "schemaVersion": 1,
          "settings": {
            "themeMode": "unsupported_rainbow",
            "defaultSnoozeMinutes": 999
          },
          "alarms": [
            {
              "hour": 25,
              "minute": 10,
              "label": "Invalid hour alarm"
            },
            {
              "hour": 8,
              "minute": 0,
              "daysBitmask": 999,
              "snoozeMinutes": 100,
              "volumeRampSec": 9999,
              "vibration": "earthquake",
              "challenge": "quantum_physics",
              "themeVariant": "neon_pink"
            }
          ]
        }
        """.trimIndent()

        val result = BackupSerializer.parse(dirtyJson)
        assertTrue(result is BackupSerializer.ParseResult.Success)
        val payload = (result as BackupSerializer.ParseResult.Success).payload

        // Settings fallback & clamp
        assertEquals("light", payload.settings?.themeMode)
        assertEquals(30, payload.settings?.defaultSnoozeMinutes)

        // Hour 25 alarm was dropped
        assertEquals(1, payload.alarms.size)
        val alarm = payload.alarms[0]
        assertEquals(8, alarm.hour)
        assertEquals(0, alarm.minute)
        // Out-of-bounds fields sanitized
        assertEquals(127, alarm.daysBitmask)
        assertEquals(30, alarm.snoozeMinutes)
        assertEquals(300, alarm.volumeRampSec)
        assertEquals("standard", alarm.vibration)
        assertEquals("none", alarm.challenge)
        assertEquals("auto", alarm.themeVariant)
    }

    @Test
    fun serializeSingleAlarm_producesValidClickAlarmJson() {
        val alarm = AlarmEntity(
            id = 5L,
            hour = 8,
            minute = 15,
            daysBitmask = 0,
            label = "Dentist",
            enabled = true,
        )
        val json = BackupSerializer.serializeSingleAlarm(alarm)
        val obj = Json.parseToJsonElement(json).jsonObject
        assertEquals("click_alarm", obj["type"]?.jsonPrimitive?.content)
        assertEquals(1, obj["schemaVersion"]?.jsonPrimitive?.int)
        assertEquals(8, obj["hour"]?.jsonPrimitive?.int)
        assertEquals(15, obj["minute"]?.jsonPrimitive?.int)
        assertEquals("Dentist", obj["label"]?.jsonPrimitive?.content)
    }
}
