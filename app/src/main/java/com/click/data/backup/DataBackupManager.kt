package com.click.data.backup

import android.content.Context
import android.content.Intent
import com.click.BuildConfig
import com.click.alarm.AlarmScheduler
import com.click.data.alarm.AlarmRepository
import com.click.data.db.AlarmEntity
import com.click.data.settings.SettingsRepository
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.longOrNull
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Data structures for Click versioned backups (Phase 8).
 */
@Serializable
data class BackupSettings(
    val themeMode: String = "light",
    val monetEnabled: Boolean = false,
    val use24h: Boolean = false,
    val showMilliseconds: Boolean = false,
    val singleTimer: Boolean = false,
    val defaultSnoozeMinutes: Int = 10,
)

data class BackupPayload(
    val schemaVersion: Int,
    val appVersion: String,
    val exportedAt: Long,
    val settings: BackupSettings?,
    val alarms: List<AlarmEntity>,
)

@Serializable
internal data class BackupAlarmDto(
    val hour: Int,
    val minute: Int,
    val daysBitmask: Int = 0,
    val label: String = "",
    val enabled: Boolean = true,
    val ringtoneUri: String? = null,
    val vibrate: Boolean = true,
    val snoozeMinutes: Int = 10,
    val volumeRampSec: Int = 0,
    val vibration: String = "standard",
    val maxSnoozes: Int = -1,
    val challenge: String = "none",
    val themeVariant: String = "auto",
)

@Serializable
internal data class BackupPayloadDto(
    val schemaVersion: Int,
    val appVersion: String,
    val exportedAt: Long,
    val settings: BackupSettings?,
    val alarms: List<BackupAlarmDto>,
)

@Serializable
internal data class SingleAlarmExportDto(
    val type: String = "click_alarm",
    val schemaVersion: Int = 1,
    val hour: Int,
    val minute: Int,
    val daysBitmask: Int = 0,
    val label: String = "",
    val vibrate: Boolean = true,
    val snoozeMinutes: Int = 10,
    val volumeRampSec: Int = 0,
    val vibration: String = "standard",
    val challenge: String = "none",
)

/**
 * Pure validation, parsing, and serialization logic using kotlinx.serialization.
 * Fully unit-testable on JVM with zero mocking dependencies.
 */
object BackupSerializer {
    const val CURRENT_SCHEMA_VERSION = 1
    const val MAX_BACKUP_SIZE_BYTES = 512 * 1024 // 512 KB
    const val MAX_ALARMS_ALLOWED = 100

    private val jsonFormat = Json {
        ignoreUnknownKeys = true
        isLenient = true
        prettyPrint = true
        encodeDefaults = true
    }

    private val VALID_VIBRATIONS = setOf("off", "short", "standard", "long")
    private val VALID_CHALLENGES = setOf("none", "math_easy", "math_normal", "math_hard")
    private val VALID_THEMES = setOf("auto", "amber", "indigo", "crimson")

    sealed class ParseResult {
        data class Success(val payload: BackupPayload) : ParseResult()
        data class Error(val message: String) : ParseResult()
    }

    fun serialize(payload: BackupPayload): String {
        val dto = BackupPayloadDto(
            schemaVersion = payload.schemaVersion,
            appVersion = payload.appVersion,
            exportedAt = payload.exportedAt,
            settings = payload.settings,
            alarms = payload.alarms.map { a ->
                BackupAlarmDto(
                    hour = a.hour,
                    minute = a.minute,
                    daysBitmask = a.daysBitmask,
                    label = a.label,
                    enabled = a.enabled,
                    ringtoneUri = a.ringtoneUri,
                    vibrate = a.vibrate,
                    snoozeMinutes = a.snoozeMinutes,
                    volumeRampSec = a.volumeRampSec,
                    vibration = a.vibration,
                    maxSnoozes = a.maxSnoozes,
                    challenge = a.challenge,
                    themeVariant = a.themeVariant,
                )
            },
        )
        return jsonFormat.encodeToString(BackupPayloadDto.serializer(), dto)
    }

    fun parse(jsonString: String): ParseResult {
        if (jsonString.toByteArray(Charsets.UTF_8).size > MAX_BACKUP_SIZE_BYTES) {
            return ParseResult.Error("Backup file exceeds 512 KB limit.")
        }

        val rootElement = try {
            jsonFormat.parseToJsonElement(jsonString)
        } catch (e: Exception) {
            return ParseResult.Error("Invalid JSON structure: ${e.message}")
        }

        val root = rootElement as? JsonObject
            ?: return ParseResult.Error("Invalid JSON structure: root must be a JSON object")

        val schema = root["schemaVersion"].intOr(-1)
        if (schema != CURRENT_SCHEMA_VERSION) {
            return ParseResult.Error("Unsupported backup schema version ($schema). Expected $CURRENT_SCHEMA_VERSION.")
        }

        val appVersion = root["appVersion"].stringOr("unknown")
        val exportedAt = root["exportedAt"].longOr(System.currentTimeMillis())

        val parsedSettings = (root["settings"] as? JsonObject)?.let { s ->
            val theme = s["themeMode"].stringOr("light").takeIf { it == "light" || it == "dark" } ?: "light"
            val snooze = s["defaultSnoozeMinutes"].intOr(10).coerceIn(1, 30)
            BackupSettings(
                themeMode = theme,
                monetEnabled = s["monetEnabled"].booleanOr(false),
                use24h = s["use24h"].booleanOr(false),
                showMilliseconds = s["showMilliseconds"].booleanOr(false),
                singleTimer = s["singleTimer"].booleanOr(false),
                defaultSnoozeMinutes = snooze,
            )
        }

        val parsedAlarms = mutableListOf<AlarmEntity>()
        val alarmsArr = (root["alarms"] as? kotlinx.serialization.json.JsonArray)
        if (alarmsArr != null) {
            val count = minOf(alarmsArr.size, MAX_ALARMS_ALLOWED)
            for (i in 0 until count) {
                val a = alarmsArr[i] as? JsonObject ?: continue

                val hour = a["hour"].intOr(-1)
                val minute = a["minute"].intOr(-1)
                if (hour !in 0..23 || minute !in 0..59) continue

                val daysBitmask = a["daysBitmask"].intOr(0).coerceIn(0, 127)
                val label = a["label"].stringOr("").take(60)
                val enabled = a["enabled"].booleanOr(true)
                val ringtoneUri = a["ringtoneUri"].stringOrNull()?.takeIf { it.isNotBlank() && it.length <= 256 }
                val vibrate = a["vibrate"].booleanOr(true)
                val snoozeMinutes = a["snoozeMinutes"].intOr(10).coerceIn(0, 30)
                val volumeRampSec = a["volumeRampSec"].intOr(0).coerceIn(0, 300)
                val vibration = a["vibration"].stringOr("standard").takeIf { it in VALID_VIBRATIONS } ?: "standard"
                val maxSnoozes = a["maxSnoozes"].intOr(-1).coerceIn(-1, 10)
                val challenge = a["challenge"].stringOr("none").takeIf { it in VALID_CHALLENGES } ?: "none"
                val themeVariant = a["themeVariant"].stringOr("auto").takeIf { it in VALID_THEMES } ?: "auto"

                parsedAlarms.add(
                    AlarmEntity(
                        id = 0L,
                        hour = hour,
                        minute = minute,
                        daysBitmask = daysBitmask,
                        label = label,
                        enabled = enabled,
                        ringtoneUri = ringtoneUri,
                        vibrate = vibrate,
                        snoozeMinutes = snoozeMinutes,
                        volumeRampSec = volumeRampSec,
                        vibration = vibration,
                        maxSnoozes = maxSnoozes,
                        challenge = challenge,
                        themeVariant = themeVariant,
                    )
                )
            }
        }

        return ParseResult.Success(
            BackupPayload(
                schemaVersion = schema,
                appVersion = appVersion,
                exportedAt = exportedAt,
                settings = parsedSettings,
                alarms = parsedAlarms,
            )
        )
    }

    fun serializeSingleAlarm(alarm: AlarmEntity): String {
        val dto = SingleAlarmExportDto(
            type = "click_alarm",
            schemaVersion = CURRENT_SCHEMA_VERSION,
            hour = alarm.hour,
            minute = alarm.minute,
            daysBitmask = alarm.daysBitmask,
            label = alarm.label,
            vibrate = alarm.vibrate,
            snoozeMinutes = alarm.snoozeMinutes,
            volumeRampSec = alarm.volumeRampSec,
            vibration = alarm.vibration,
            challenge = alarm.challenge,
        )
        return jsonFormat.encodeToString(SingleAlarmExportDto.serializer(), dto)
    }

    private fun JsonElement?.intOr(default: Int): Int =
        (this as? JsonPrimitive)?.intOrNull ?: default

    private fun JsonElement?.longOr(default: Long): Long =
        (this as? JsonPrimitive)?.longOrNull ?: default

    private fun JsonElement?.booleanOr(default: Boolean): Boolean =
        (this as? JsonPrimitive)?.booleanOrNull ?: default

    private fun JsonElement?.stringOr(default: String): String =
        (this as? JsonPrimitive)?.takeIf { it !is JsonNull }?.content ?: default

    private fun JsonElement?.stringOrNull(): String? =
        (this as? JsonPrimitive)?.takeIf { it !is JsonNull }?.content
}

/**
 * Versioned JSON Import/Export manager (Phase 8):
 * Connects BackupSerializer to Room and DataStore.
 */
@Singleton
class DataBackupManager @Inject constructor(
    private val alarmRepo: AlarmRepository,
    private val settingsRepo: SettingsRepository,
    private val scheduler: AlarmScheduler,
) {
    sealed class Result {
        data class Success(val alarmsCount: Int, val settingsUpdated: Boolean) : Result()
        data class Error(val message: String) : Result()
    }

    suspend fun exportBackupJson(): String {
        val settings = BackupSettings(
            themeMode = settingsRepo.themeMode.first(),
            monetEnabled = settingsRepo.monetEnabled.first(),
            use24h = settingsRepo.use24h.first(),
            showMilliseconds = settingsRepo.showMs.first(),
            singleTimer = settingsRepo.singleTimer.first(),
            defaultSnoozeMinutes = settingsRepo.defaultSnooze.first(),
        )
        val alarms = alarmRepo.alarms.first()
        val payload = BackupPayload(
            schemaVersion = BackupSerializer.CURRENT_SCHEMA_VERSION,
            appVersion = BuildConfig.VERSION_NAME,
            exportedAt = System.currentTimeMillis(),
            settings = settings,
            alarms = alarms,
        )
        return BackupSerializer.serialize(payload)
    }

    suspend fun importBackupJson(jsonString: String): Result {
        return when (val parseResult = BackupSerializer.parse(jsonString)) {
            is BackupSerializer.ParseResult.Error -> Result.Error(parseResult.message)
            is BackupSerializer.ParseResult.Success -> {
                val payload = parseResult.payload

                // Restore settings
                var settingsUpdated = false
                payload.settings?.let { s ->
                    settingsRepo.setThemeMode(s.themeMode)
                    settingsRepo.setMonetEnabled(s.monetEnabled)
                    settingsRepo.setUse24h(s.use24h)
                    settingsRepo.setShowMs(s.showMilliseconds)
                    settingsRepo.setSingleTimer(s.singleTimer)
                    settingsRepo.setDefaultSnooze(s.defaultSnoozeMinutes)
                    settingsUpdated = true
                }

                // Restore alarms
                var importedCount = 0
                for (alarm in payload.alarms) {
                    val newId = alarmRepo.add(alarm)
                    if (alarm.enabled) {
                        scheduler.schedule(newId)
                    }
                    importedCount++
                }

                Result.Success(importedCount, settingsUpdated)
            }
        }
    }

    fun shareSingleAlarm(context: Context, alarm: AlarmEntity) {
        val timeStr = String.format("%02d:%02d", alarm.hour, alarm.minute)
        val text = buildString {
            append("Click Alarm: $timeStr")
            if (alarm.label.isNotBlank()) append(" · ${alarm.label}")
            append("\n\n")
            append(BackupSerializer.serializeSingleAlarm(alarm))
        }

        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, text)
            putExtra(Intent.EXTRA_TITLE, "Click Alarm $timeStr")
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Share Alarm")
        shareIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(shareIntent)
    }

    fun shareBackup(context: Context, backupJson: String) {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, backupJson)
            putExtra(Intent.EXTRA_TITLE, "Click Backup")
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Export Click Backup")
        shareIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(shareIntent)
    }
}
