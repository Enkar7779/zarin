package com.example.data.repository

import android.content.Context
import com.example.data.local.*
import com.example.domain.FitnessPlanGenerator
import com.example.domain.UserOnboardingInput
import com.example.util.AccessStatus
import com.example.util.TrialAndLicenseManager
import com.example.util.todayDateKey
import kotlinx.coroutines.flow.Flow

data class AudioSettings(
    val voiceEnabled: Boolean,
    val vibrationEnabled: Boolean,
    val warning10sEnabled: Boolean,
    val autoStartTimer: Boolean,
    val defaultRestSeconds: Int
)

class FitnessRepository(context: Context) {

    private val db = AppDatabase.getInstance(context)
    private val dao = db.fitnessDao()
    val trialManager = TrialAndLicenseManager(context)
    private val settingsPrefs = context.getSharedPreferences("zf_app_settings_v1", Context.MODE_PRIVATE)

    val userProfile: Flow<UserProfileEntity?> = dao.observeUserProfile()
    val workoutDays: Flow<List<WorkoutDayEntity>> = dao.observeWorkoutDays()
    val workoutExercises: Flow<List<WorkoutExerciseEntity>> = dao.observeAllWorkoutExercises()
    val workoutLogs: Flow<List<WorkoutLogEntity>> = dao.observeWorkoutLogs()
    val weightNotes: Flow<List<WeightNoteEntity>> = dao.observeWeightNotes()
    val bodyMeasurements: Flow<List<BodyMeasurementEntity>> = dao.observeBodyMeasurements()
    val dietMeals: Flow<List<DietMealEntity>> = dao.observeDietMeals()

    fun observeTodayMealCompletions(): Flow<List<MealCompletionEntity>> =
        dao.observeMealCompletions(todayDateKey())

    fun observeTodayWater(): Flow<WaterLogEntity?> =
        dao.observeWaterLog(todayDateKey())

    suspend fun evaluateAndSyncAccess(): AccessStatus {
        val existingRecord = dao.getTrialRecord()
        val status = trialManager.evaluateAccess(
            dbTrialFirstInstallMs = existingRecord?.firstInstallMillis,
            dbProActivated = existingRecord?.isProUnlocked ?: false
        )
        dao.upsertTrialRecord(
            TrialRecordEntity(
                id = 1,
                deviceHash = trialManager.getDeviceFingerprintHash(),
                firstInstallMillis = status.firstInstallMillis,
                isProUnlocked = status.isProActivated
            )
        )
        return status
    }

    suspend fun activateLicenseCode(code: String): Pair<Boolean, AccessStatus> {
        val ok = trialManager.activateWithCode(code)
        if (ok) {
            val current = dao.getTrialRecord()
            dao.upsertTrialRecord(
                TrialRecordEntity(
                    id = 1,
                    deviceHash = trialManager.getDeviceFingerprintHash(),
                    firstInstallMillis = current?.firstInstallMillis ?: System.currentTimeMillis(),
                    isProUnlocked = true
                )
            )
        }
        return ok to evaluateAndSyncAccess()
    }

    suspend fun saveProfileAndGeneratePlans(
        input: UserOnboardingInput,
        recordInitialWeight: Boolean = true,
        extraEntropy: Long = 0L
    ) {
        val bundle = FitnessPlanGenerator.generate(input, extraEntropy)
        dao.upsertUserProfile(bundle.profile)
        dao.replaceWorkoutPlan(bundle.workoutDays)
        dao.replaceDietPlan(bundle.dietMeals)
        if (recordInitialWeight) {
            dao.insertBodyMeasurement(
                BodyMeasurementEntity(
                    weightKg = input.weightKg,
                    note = "ثبت اولیه هنگام تنظیم مشخصات"
                )
            )
        }
    }

    suspend fun addWeightNote(
        exerciseId: String,
        exerciseName: String,
        weightKg: Float,
        reps: Int,
        setNumber: Int = 1,
        note: String = "",
        sessionLogId: Int? = null
    ) {
        dao.insertWeightNote(
            WeightNoteEntity(
                exerciseId = exerciseId,
                exerciseName = exerciseName,
                weightKg = weightKg,
                reps = reps,
                setNumber = setNumber,
                note = note.trim(),
                sessionLogId = sessionLogId
            )
        )
    }

    suspend fun deleteWeightNote(id: Int) = dao.deleteWeightNote(id)

    suspend fun saveCompletedSession(
        dayNumber: Int,
        dayTitle: String,
        durationMinutes: Int,
        completedSets: List<WeightNoteEntity>,
        sessionNote: String = ""
    ) {
        val totalVol = completedSets.sumOf { (it.weightKg * it.reps).toDouble() }.toFloat()
        val logId = dao.insertWorkoutLog(
            WorkoutLogEntity(
                dayNumber = dayNumber,
                dayTitle = dayTitle,
                durationMinutes = durationMinutes.coerceAtLeast(1),
                totalVolumeKg = totalVol,
                completedSetsCount = completedSets.size,
                note = sessionNote.trim()
            )
        ).toInt()
        if (completedSets.isNotEmpty()) {
            dao.insertWeightNotes(completedSets.map { it.copy(sessionLogId = logId) })
        }
    }

    suspend fun deleteWorkoutLog(id: Int) = dao.deleteWorkoutLog(id)

    suspend fun addBodyMeasurement(
        weightKg: Float,
        waistCm: Float? = null,
        armCm: Float? = null,
        note: String = ""
    ) {
        dao.insertBodyMeasurement(
            BodyMeasurementEntity(
                weightKg = weightKg,
                waistCm = waistCm,
                armCm = armCm,
                note = note.trim()
            )
        )
        // Also update current weight on profile card
        val profile = dao.getUserProfile()
        if (profile != null) {
            dao.upsertUserProfile(profile.copy(weightKg = weightKg))
        }
    }

    suspend fun deleteBodyMeasurement(id: Int) = dao.deleteBodyMeasurement(id)

    suspend fun toggleMealCompletion(mealId: Int, completed: Boolean) {
        val dateKey = todayDateKey()
        dao.upsertMealCompletion(
            MealCompletionEntity(
                key = "$dateKey:$mealId",
                dateKey = dateKey,
                mealId = mealId,
                completed = completed
            )
        )
    }

    suspend fun updateTodayWater(glasses: Int) {
        dao.upsertWaterLog(
            WaterLogEntity(
                dateKey = todayDateKey(),
                glassesCount = glasses.coerceIn(0, 24)
            )
        )
    }

    fun getAudioSettings(): AudioSettings {
        return AudioSettings(
            voiceEnabled = settingsPrefs.getBoolean("voice_enabled", true),
            vibrationEnabled = settingsPrefs.getBoolean("vibration_enabled", true),
            warning10sEnabled = settingsPrefs.getBoolean("warning_10s", true),
            autoStartTimer = settingsPrefs.getBoolean("auto_start_timer", true),
            defaultRestSeconds = settingsPrefs.getInt("default_rest_sec", 90)
        )
    }

    fun saveAudioSettings(settings: AudioSettings) {
        settingsPrefs.edit()
            .putBoolean("voice_enabled", settings.voiceEnabled)
            .putBoolean("vibration_enabled", settings.vibrationEnabled)
            .putBoolean("warning_10s", settings.warning10sEnabled)
            .putBoolean("auto_start_timer", settings.autoStartTimer)
            .putInt("default_rest_sec", settings.defaultRestSeconds)
            .apply()
    }
}
