package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.QuickNote
import com.example.data.model.Routine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [QuickNote::class, Routine::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun routineDao(): RoutineDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "omni_assistant_db"
                ).addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            val routineDao = getDatabase(context).routineDao()
                            val defaultRoutines = listOf(
                                Routine(
                                    title = "Good Morning Briefing",
                                    triggerPhrase = "Good morning",
                                    description = "Checks battery, lists unread tasks, announces today's status, and sets volume to 80%",
                                    actionsJson = "BATTERY_STATUS,LIST_NOTES,SET_VOLUME:80",
                                    iconName = "wb_sunny"
                                ),
                                Routine(
                                    title = "Bedtime & Night Mode",
                                    triggerPhrase = "Good night",
                                    description = "Sets silent mode, turns off flashlight, dims device, and offers to set wake-up alarm",
                                    actionsJson = "MUTE_SOUND,TOGGLE_FLASHLIGHT:OFF,SET_ALARM:07:00",
                                    iconName = "bedtime"
                                ),
                                Routine(
                                    title = "Deep Focus / Meeting Mode",
                                    triggerPhrase = "Focus mode",
                                    description = "Enables vibrate ringer, silences media, opens DND settings",
                                    actionsJson = "VIBRATE_MODE,SET_VOLUME:0,OPEN_DND_SETTINGS",
                                    iconName = "do_not_disturb_on"
                                ),
                                Routine(
                                    title = "Commute & Navigate",
                                    triggerPhrase = "Start commute",
                                    description = "Opens Maps navigation, sets media volume to 85%",
                                    actionsJson = "SET_VOLUME:85,OPEN_MAPS_NAVIGATE",
                                    iconName = "navigation"
                                ),
                                Routine(
                                    title = "SOS Emergency Strobe",
                                    triggerPhrase = "Emergency",
                                    description = "Flashes camera strobe in SOS morse code pattern and brings up dialer",
                                    actionsJson = "SOS_FLASHLIGHT,DIAL_PHONE:911",
                                    iconName = "warning"
                                )
                            )
                            routineDao.insertRoutines(defaultRoutines)
                            
                            val noteDao = getDatabase(context).noteDao()
                            noteDao.insertNote(
                                QuickNote(
                                    title = "Welcome to Jarvis AI Assistant!",
                                    content = "Say 'Jarvis' or tap 'Live' for real-time duplex conversations like Gemini Live! You can also control flashlight, alarms, volume, and routines effortlessly.",
                                    category = "Jarvis",
                                    isPinned = true
                                )
                            )
                        }
                    }
                }).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
