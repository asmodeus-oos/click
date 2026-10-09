package com.click.ui.bedtime

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.click.alarm.AlarmScheduler
import com.click.alarm.ClickToneEngine
import com.click.data.alarm.AlarmRepository
import com.click.data.bedtime.BedtimeRepository
import com.click.data.db.AlarmEntity
import com.click.data.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BedtimeViewModel @Inject constructor(
    private val repo: BedtimeRepository,
    private val alarmRepo: AlarmRepository,
    private val alarmScheduler: AlarmScheduler,
    private val settings: SettingsRepository,
    @param:ApplicationContext private val context: Context,
) : ViewModel() {

    val enabled = repo.enabled
    val bedtimeHour = repo.bedtimeHour
    val bedtimeMinute = repo.bedtimeMinute
    val wakeHour = repo.wakeHour
    val wakeMinute = repo.wakeMinute
    val targetSleepHours = repo.targetSleepHours
    val daysBitmask = repo.daysBitmask
    val dndEnabled = repo.dndEnabled
    val dndFilterMode = repo.dndFilterMode
    val sunriseAlarmEnabled = repo.sunriseAlarmEnabled
    val sunriseDurationMinutes = repo.sunriseDurationMinutes
    val windDownReminderMinutes = repo.windDownReminderMinutes
    val soundscapeTrack = repo.soundscapeTrack
    val zenDurationMinutes = repo.zenDurationMinutes
    val zenStrictLock = repo.zenStrictLock
    val zenSoundscape = repo.zenSoundscape
    val zenBreatheEnabled = repo.zenBreatheEnabled
    val zenAutoTransition = repo.zenAutoTransition
    val zenTotalMinutes = repo.zenTotalMinutes
    val use24h = settings.use24h

    private val _hasDndAccess = MutableStateFlow(com.click.bedtime.BedtimeDndManager.hasDndAccess(context))
    val hasDndAccess: StateFlow<Boolean> = _hasDndAccess.asStateFlow()

    private val _isPlayingPreview = MutableStateFlow<String?>(null)
    val isPlayingPreview: StateFlow<String?> = _isPlayingPreview.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null

    fun checkDndAccess() {
        _hasDndAccess.value = com.click.bedtime.BedtimeDndManager.hasDndAccess(context)
    }

    fun setBedtime(hour: Int, minute: Int) {
        viewModelScope.launch {
            repo.setBedtime(hour, minute)
        }
    }

    fun setWakeTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            repo.setWakeTime(hour, minute)
            syncWakeAlarmIfNeeded()
        }
    }

    fun setTargetSleepHours(hours: Float) {
        viewModelScope.launch {
            repo.setTargetSleepHours(hours)
        }
    }

    fun adjustTargetSleepMinutes(deltaMinutes: Int) {
        val currentTotalMinutes = (repo.targetSleepHours.value * 60f).toInt()
        val newTotalMinutes = (currentTotalMinutes + deltaMinutes).coerceIn(240, 840) // 4h to 14h
        setTargetSleepHours(newTotalMinutes / 60f)
    }

    fun setTargetSleepHoursAndMinutes(hours: Int, minutes: Int) {
        val totalMinutes = (hours * 60 + minutes).coerceIn(240, 840)
        setTargetSleepHours(totalMinutes / 60f)
    }

    fun setDaysBitmask(bitmask: Int) {
        viewModelScope.launch {
            repo.setDaysBitmask(bitmask)
            syncWakeAlarmIfNeeded()
        }
    }

    fun toggleDayBit(bitIndex: Int) {
        val current = repo.daysBitmask.value
        val mask = 1 shl bitIndex
        val updated = current xor mask
        setDaysBitmask(updated)
    }

    fun toggleEnabled(enable: Boolean) {
        viewModelScope.launch {
            repo.setEnabled(enable)
            syncWakeAlarmIfNeeded()
        }
    }

    fun toggleDnd(enable: Boolean) {
        viewModelScope.launch {
            repo.setDndEnabled(enable)
        }
    }

    fun setDndFilterMode(filterMode: Int) {
        viewModelScope.launch {
            repo.setDndFilterMode(filterMode)
        }
    }

    fun applyBedtimeDnd(): Boolean {
        return com.click.bedtime.BedtimeDndManager.applyInterruptionFilter(
            context,
            repo.dndFilterMode.value,
        )
    }

    fun restoreDnd(): Boolean {
        return com.click.bedtime.BedtimeDndManager.restoreInterruptionFilter(context)
    }

    fun toggleSunrise(enable: Boolean) {
        viewModelScope.launch {
            repo.setSunriseAlarmEnabled(enable)
            syncWakeAlarmIfNeeded()
        }
    }

    fun setSunriseDuration(minutes: Int) {
        viewModelScope.launch {
            repo.setSunriseDurationMinutes(minutes.coerceIn(5, 60))
            syncWakeAlarmIfNeeded()
        }
    }

    fun adjustSunriseDuration(deltaMinutes: Int) {
        val current = repo.sunriseDurationMinutes.value
        val updated = (current + deltaMinutes).coerceIn(5, 60)
        setSunriseDuration(updated)
    }

    fun setWindDownReminder(minutes: Int) {
        viewModelScope.launch {
            repo.setWindDownReminderMinutes(minutes.coerceIn(5, 120))
        }
    }

    fun adjustWindDownReminder(deltaMinutes: Int) {
        val current = repo.windDownReminderMinutes.value
        val updated = (current + deltaMinutes).coerceIn(5, 120)
        setWindDownReminder(updated)
    }

    fun setSoundscapeTrack(trackId: String) {
        viewModelScope.launch {
            repo.setSoundscapeTrack(trackId)
        }
    }

    fun setZenDurationMinutes(minutes: Int) {
        viewModelScope.launch {
            repo.setZenDurationMinutes(minutes.coerceIn(5, 180))
        }
    }

    fun adjustZenDurationMinutes(delta: Int) {
        val current = repo.zenDurationMinutes.value
        val updated = (current + delta).coerceIn(5, 180)
        setZenDurationMinutes(updated)
    }

    fun setZenStrictLock(enabled: Boolean) {
        viewModelScope.launch {
            repo.setZenStrictLock(enabled)
        }
    }

    fun setZenSoundscape(soundscape: String) {
        viewModelScope.launch {
            repo.setZenSoundscape(soundscape)
        }
    }

    fun setZenBreatheEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repo.setZenBreatheEnabled(enabled)
        }
    }

    fun setZenAutoTransition(enabled: Boolean) {
        viewModelScope.launch {
            repo.setZenAutoTransition(enabled)
        }
    }

    fun logCompletedZenSession(durationMinutes: Int) {
        viewModelScope.launch {
            repo.logCompletedZenSession(durationMinutes)
        }
    }

    fun toggleSoundscapePreview(trackId: String) {
        if (_isPlayingPreview.value == trackId) {
            stopPreview()
        } else {
            startPreview(trackId)
        }
    }

    private fun startPreview(trackId: String) {
        stopPreview()
        try {
            val file = ClickToneEngine.ensureToneFile(context, trackId)
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(context, Uri.fromFile(file))
                isLooping = true
                prepare()
                start()
            }
            mediaPlayer = player
            _isPlayingPreview.value = trackId
        } catch (_: Exception) {
            stopPreview()
        }
    }

    fun stopPreview() {
        mediaPlayer?.let {
            try {
                if (it.isPlaying) it.stop()
                it.release()
            } catch (_: Exception) {}
        }
        mediaPlayer = null
        _isPlayingPreview.value = null
    }

    /**
     * Synchronizes Bedtime wake-up schedule with the underlying AlarmRepository & AlarmScheduler.
     */
    private suspend fun syncWakeAlarmIfNeeded() {
        val isEnabled = repo.enabled.value
        val wakeH = repo.wakeHour.value
        val wakeM = repo.wakeMinute.value
        val mask = repo.daysBitmask.value
        val soundTrack = repo.soundscapeTrack.value
        val soundUri = ClickToneEngine.URI_PREFIX + soundTrack
        val existingId = repo.associatedAlarmId.value

        if (!isEnabled) {
            // Cancel and disable associated wake alarm
            if (existingId > 0L) {
                alarmRepo.get(existingId)?.let { alarm ->
                    alarmRepo.setEnabled(alarm, false)
                    alarmScheduler.cancelAllCounts(alarm.id)
                }
            }
            return
        }

        // Enabled: create or update wake-up alarm
        if (existingId > 0L) {
            val existing = alarmRepo.get(existingId)
            if (existing != null) {
                val updated = existing.copy(
                    hour = wakeH,
                    minute = wakeM,
                    daysBitmask = mask,
                    enabled = true,
                    label = "Wake up",
                    ringtoneUri = soundUri,
                    volumeRampSec = if (repo.sunriseAlarmEnabled.value) repo.sunriseDurationMinutes.value * 60 else 0,
                )
                alarmRepo.update(updated)
                alarmScheduler.schedule(updated.id)
                return
            }
        }

        // Create new dedicated Bedtime alarm
        val newAlarm = AlarmEntity(
            hour = wakeH,
            minute = wakeM,
            daysBitmask = mask,
            enabled = true,
            label = "Wake up",
            ringtoneUri = soundUri,
            volumeRampSec = if (repo.sunriseAlarmEnabled.value) repo.sunriseDurationMinutes.value * 60 else 0,
        )
        val newId = alarmRepo.add(newAlarm)
        repo.setAssociatedAlarmId(newId)
        alarmScheduler.schedule(newId)
    }

    override fun onCleared() {
        super.onCleared()
        stopPreview()
    }
}
