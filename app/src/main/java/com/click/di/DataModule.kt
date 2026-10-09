package com.click.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.click.data.db.AlarmDao
import com.click.data.db.ClickDatabase
import com.click.data.db.StopwatchDao
import com.click.data.db.TimerDao
import com.click.data.db.ZoneDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "click_settings",
)

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ClickDatabase =
        Room.databaseBuilder(context, ClickDatabase::class.java, "click.db")
            .addMigrations(
                ClickDatabase.MIGRATION_1_2,
                ClickDatabase.MIGRATION_2_3,
                ClickDatabase.MIGRATION_3_4,
                ClickDatabase.MIGRATION_4_5,
            )
            .build()

    @Provides
    fun provideAlarmDao(db: ClickDatabase): AlarmDao = db.alarmDao()

    @Provides
    fun provideZoneDao(db: ClickDatabase): ZoneDao = db.zoneDao()

    @Provides
    fun provideTimerDao(db: ClickDatabase): TimerDao = db.timerDao()

    @Provides
    fun provideStopwatchDao(db: ClickDatabase): StopwatchDao = db.stopwatchDao()

    @Provides
    @Singleton
    fun provideSettingsStore(@ApplicationContext context: Context): DataStore<Preferences> =
        context.settingsDataStore
}
