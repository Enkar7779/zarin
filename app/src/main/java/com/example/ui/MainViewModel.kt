package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.*
import com.example.data.repository.AudioSettings
import com.example.data.repository.FitnessRepository
import com.example.domain.UserOnboardingInput
import com.example.util.AccessStatus
import com.example.util.TrialAndLicenseManager
import com.example.util.VoiceAlertManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class MainTab(val titleFa: String) {
    WORKOUT("تمرین"),
    EXERCISES("آموزش"),
    DIET("رژیم"),
    PROGRESS("پیشرفت"),
    SETTINGS("تنظیمات")
}

data class RestTimerState(
    val isVisible: Boolean = false,
    val isRunning: Boolean = false,
    val totalSeconds: Int = 90,
    val remainingSeconds: Int = 90,
    val exerciseName: String = "",
    val finishedRecently: Boolean = false
)

data class LoggedSetDraft(
    val key: String, // "$exerciseId:$setNumber"
    val exerciseId: String,
    val exerciseName: String,
    val setNumber: Int,
    val weightKg: Float,
    val reps: Int,
    val note: String
)

data class MainUiState(
    val isInitialized: Boolean = false,
    val profile: UserProfileEntity? = null,
    val workoutDays: List<WorkoutDayEntity> = emptyList(),
    val workoutExercises: List<WorkoutExerciseEntity> = emptyList(),
    val workoutLogs: List<WorkoutLogEntity> = emptyList(),
    val weightNotes: List<WeightNoteEntity> = emptyList(),
    val bodyMeasurements: List<BodyMeasurementEntity> = emptyList(),
    val dietMeals: List<DietMealEntity> = emptyList(),
    val completedMealIds: Set<Int> = emptySet(),
    val waterGlasses: Int = 0,
    val accessStatus: AccessStatus = AccessStatus(
        isProActivated = false,
        isTrialActive = true,
        remainingTrialMillis = TrialAndLicenseManager.TRIAL_DURATION_MILLIS,
        deviceCode = "----",
        trialTampered = false,
        firstInstallMillis = System.currentTimeMillis()
    ),
    val audioSettings: AudioSettings = AudioSettings(
        voiceEnabled = true,
        vibrationEnabled = true,
        warning10sEnabled = true,
        autoStartTimer = true,
        defaultRestSeconds = 90
    ),
    val isPersianVoiceReady: Boolean = false,
    val selectedTab: MainTab = MainTab.WORKOUT,
    val selectedDayNumber: Int = 1,
    val selectedDietVariant: Int = 0,
    val showPaywallSheet: Boolean = false,
    val showEditProfileWizard: Boolean = false,
    val isGeneratingPlan: Boolean = false,
    val sessionActiveDayNumber: Int? = null,
    val sessionStartMillis: Long = 0L,
    val activeSetDrafts: Map<String, LoggedSetDraft> = emptyMap(),
    val restTimer: RestTimerState = RestTimerState(),
    val snackMessage: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FitnessRepository(application)
    private val voiceManager = VoiceAlertManager(application)

    private val _uiState = MutableStateFlow(MainUiState(audioSettings = repository.getAudioSettings()))
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        refreshAccessStatus()
        observeDatabase()
    }

    private fun observeDatabase() {
        viewModelScope.launch {
            repository.userProfile.collect { profile ->
                _uiState.update { it.copy(profile = profile, isInitialized = true) }
            }
        }
        viewModelScope.launch {
            repository.workoutDays.collect { days ->
                _uiState.update { state ->
                    val validSelected = if (days.any { it.dayNumber == state.selectedDayNumber }) {
                        state.selectedDayNumber
                    } else {
                        days.firstOrNull()?.dayNumber ?: 1
                    }
                    state.copy(workoutDays = days, selectedDayNumber = validSelected)
                }
            }
        }
        viewModelScope.launch {
            repository.workoutExercises.collect { exercises ->
                _uiState.update { it.copy(workoutExercises = exercises) }
            }
        }
        viewModelScope.launch {
            repository.workoutLogs.collect { logs ->
                _uiState.update { it.copy(workoutLogs = logs) }
            }
        }
        viewModelScope.launch {
            repository.weightNotes.collect { notes ->
                _uiState.update { it.copy(weightNotes = notes) }
            }
        }
        viewModelScope.launch {
            repository.bodyMeasurements.collect { measurements ->
                _uiState.update { it.copy(bodyMeasurements = measurements) }
            }
        }
        viewModelScope.launch {
            repository.dietMeals.collect { meals ->
                _uiState.update { it.copy(dietMeals = meals) }
            }
        }
        viewModelScope.launch {
            repository.observeTodayMealCompletions().collect { list ->
                _uiState.update { state ->
                    state.copy(completedMealIds = list.filter { it.completed }.map { it.mealId }.toSet())
                }
            }
        }
        viewModelScope.launch {
            repository.observeTodayWater().collect { water ->
                _uiState.update { it.copy(waterGlasses = water?.glassesCount ?: 0) }
            }
        }
    }

    fun refreshAccessStatus() {
        viewModelScope.launch {
            val status = repository.evaluateAndSyncAccess()
            _uiState.update {
                it.copy(
                    accessStatus = status,
                    isPersianVoiceReady = voiceManager.isPersianVoiceInstalled()
                )
            }
        }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectWorkoutDay(dayNumber: Int) {
        val state = _uiState.value
        if (!state.accessStatus.hasProAccess && dayNumber > 2) {
            _uiState.update { it.copy(showPaywallSheet = true) }
            return
        }
        _uiState.update { it.copy(selectedDayNumber = dayNumber) }
    }

    fun selectDietVariant(variant: Int) {
        val state = _uiState.value
        if (!state.accessStatus.hasProAccess && variant > 0) {
            _uiState.update { it.copy(showPaywallSheet = true) }
            return
        }
        _uiState.update { it.copy(selectedDietVariant = variant) }
    }

    fun openPaywall() {
        refreshAccessStatus()
        _uiState.update { it.copy(showPaywallSheet = true) }
    }

    fun closePaywall() {
        _uiState.update { it.copy(showPaywallSheet = false) }
    }

    fun openEditProfileWizard() {
        _uiState.update { it.copy(showEditProfileWizard = true) }
    }

    fun closeEditProfileWizard() {
        _uiState.update { it.copy(showEditProfileWizard = false) }
    }

    fun submitProfileAndGenerate(input: UserOnboardingInput, isNewVariant: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingPlan = true) }
            delay(650)
            val entropy = if (isNewVariant) System.currentTimeMillis() else 0L
            val recordInitial = _uiState.value.profile == null
            repository.saveProfileAndGeneratePlans(input, recordInitialWeight = recordInitial, extraEntropy = entropy)
            _uiState.update {
                it.copy(
                    isGeneratingPlan = false,
                    showEditProfileWizard = false,
                    selectedDayNumber = 1,
                    selectedDietVariant = 0,
                    snackMessage = "برنامه بدنسازی و رژیم اختصاصی شما با موفقیت ساخته شد"
                )
            }
        }
    }

    fun regenerateCurrentPlan() {
        val p = _uiState.value.profile ?: return
        if (!_uiState.value.accessStatus.hasProAccess) {
            openPaywall()
            return
        }
        submitProfileAndGenerate(
            input = UserOnboardingInput(
                fullName = p.fullName,
                age = p.age,
                gender = p.gender,
                heightCm = p.heightCm,
                weightKg = p.weightKg,
                targetWeightKg = p.targetWeightKg,
                experienceMonths = p.experienceMonths,
                trainingDaysPerWeek = p.trainingDaysPerWeek,
                goal = p.goal,
                equipment = p.equipment,
                activityLevel = p.activityLevel
            ),
            isNewVariant = true
        )
    }

    // Active Workout Set Draft Logging
    fun logSetDraft(
        dayNumber: Int,
        exercise: WorkoutExerciseEntity,
        setNumber: Int,
        weightKg: Float,
        reps: Int,
        note: String
    ) {
        val key = "${exercise.exerciseId}:$setNumber"
        val current = _uiState.value
        val startMs = if (current.sessionStartMillis == 0L || current.sessionActiveDayNumber != dayNumber) {
            System.currentTimeMillis()
        } else {
            current.sessionStartMillis
        }
        val newDrafts = current.activeSetDrafts.toMutableMap().apply {
            put(
                key,
                LoggedSetDraft(
                    key = key,
                    exerciseId = exercise.exerciseId,
                    exerciseName = exercise.exerciseName,
                    setNumber = setNumber,
                    weightKg = weightKg,
                    reps = reps,
                    note = note
                )
            )
        }
        _uiState.update {
            it.copy(
                sessionActiveDayNumber = dayNumber,
                sessionStartMillis = startMs,
                activeSetDrafts = newDrafts,
                snackMessage = "ست ${setNumber} ثبت شد"
            )
        }
        if (current.audioSettings.autoStartTimer) {
            startRestTimer(exercise.targetRestSeconds, exercise.exerciseName)
        }
    }

    fun removeSetDraft(exerciseId: String, setNumber: Int) {
        val key = "$exerciseId:$setNumber"
        _uiState.update { state ->
            state.copy(activeSetDrafts = state.activeSetDrafts - key)
        }
    }

    fun finishWorkoutSession(day: WorkoutDayEntity, sessionNote: String = "") {
        viewModelScope.launch {
            val state = _uiState.value
            val drafts = state.activeSetDrafts.values.toList()
            val durationMin = if (state.sessionStartMillis > 0L) {
                (((System.currentTimeMillis() - state.sessionStartMillis) / 60000L).toInt()).coerceAtLeast(15)
            } else {
                day.estimatedMinutes
            }
            val notesToSave = drafts.map {
                WeightNoteEntity(
                    exerciseId = it.exerciseId,
                    exerciseName = it.exerciseName,
                    weightKg = it.weightKg,
                    reps = it.reps,
                    setNumber = it.setNumber,
                    note = it.note
                )
            }
            repository.saveCompletedSession(
                dayNumber = day.dayNumber,
                dayTitle = day.title,
                durationMinutes = durationMin,
                completedSets = notesToSave,
                sessionNote = sessionNote
            )
            _uiState.update {
                it.copy(
                    sessionActiveDayNumber = null,
                    sessionStartMillis = 0L,
                    activeSetDrafts = emptyMap(),
                    snackMessage = "جلسه تمرینی با موفقیت در تاریخچه ذخیره شد"
                )
            }
        }
    }

    // Weight Notes Notebook
    fun addStandaloneWeightNote(
        exerciseId: String,
        exerciseName: String,
        weightKg: Float,
        reps: Int,
        note: String
    ) {
        viewModelScope.launch {
            repository.addWeightNote(
                exerciseId = exerciseId,
                exerciseName = exerciseName,
                weightKg = weightKg,
                reps = reps,
                setNumber = 1,
                note = note
            )
            _uiState.update { it.copy(snackMessage = "وزنه جدید در دفترچه ثبت شد") }
        }
    }

    fun deleteWeightNote(id: Int) {
        viewModelScope.launch {
            repository.deleteWeightNote(id)
        }
    }

    fun deleteWorkoutLog(id: Int) {
        viewModelScope.launch {
            repository.deleteWorkoutLog(id)
        }
    }

    // Body measurements
    fun addBodyMeasurement(weightKg: Float, waistCm: Float?, armCm: Float?, note: String) {
        viewModelScope.launch {
            repository.addBodyMeasurement(weightKg, waistCm, armCm, note)
            _uiState.update { it.copy(snackMessage = "وزن و سایز جدید با موفقیت ثبت شد") }
        }
    }

    fun deleteBodyMeasurement(id: Int) {
        viewModelScope.launch {
            repository.deleteBodyMeasurement(id)
        }
    }

    // Diet & Water
    fun toggleMeal(mealId: Int, completed: Boolean) {
        viewModelScope.launch {
            repository.toggleMealCompletion(mealId, completed)
        }
    }

    fun adjustWater(delta: Int) {
        viewModelScope.launch {
            val next = (_uiState.value.waterGlasses + delta).coerceIn(0, 24)
            repository.updateTodayWater(next)
        }
    }

    // Rest Timer with Voice Guidance
    fun showRestTimer(defaultSeconds: Int? = null, exerciseName: String = "") {
        val sec = defaultSeconds ?: _uiState.value.audioSettings.defaultRestSeconds
        _uiState.update {
            it.copy(
                restTimer = RestTimerState(
                    isVisible = true,
                    isRunning = false,
                    totalSeconds = sec,
                    remainingSeconds = sec,
                    exerciseName = exerciseName,
                    finishedRecently = false
                )
            )
        }
    }

    fun startRestTimer(seconds: Int? = null, exerciseName: String? = null) {
        timerJob?.cancel()
        val state = _uiState.value
        val target = seconds ?: if (state.restTimer.remainingSeconds > 0 && !state.restTimer.finishedRecently) {
            state.restTimer.remainingSeconds
        } else {
            state.restTimer.totalSeconds
        }
        val total = seconds ?: state.restTimer.totalSeconds.coerceAtLeast(target)
        val label = exerciseName ?: state.restTimer.exerciseName

        _uiState.update {
            it.copy(
                restTimer = RestTimerState(
                    isVisible = true,
                    isRunning = true,
                    totalSeconds = total,
                    remainingSeconds = target,
                    exerciseName = label,
                    finishedRecently = false
                )
            )
        }

        timerJob = viewModelScope.launch {
            var remaining = target
            while (remaining > 0) {
                delay(1000L)
                remaining -= 1
                val audio = _uiState.value.audioSettings
                if (remaining == 10 && audio.warning10sEnabled) {
                    voiceManager.announceRestWarning(audio.voiceEnabled, audio.vibrationEnabled)
                }
                _uiState.update {
                    it.copy(
                        restTimer = it.restTimer.copy(
                            remainingSeconds = remaining,
                            isRunning = remaining > 0
                        )
                    )
                }
            }
            val audio = _uiState.value.audioSettings
            voiceManager.announceRestFinished(audio.voiceEnabled, audio.vibrationEnabled)
            _uiState.update {
                it.copy(
                    restTimer = it.restTimer.copy(
                        isRunning = false,
                        remainingSeconds = 0,
                        finishedRecently = true
                    )
                )
            }
        }
    }

    fun pauseRestTimer() {
        timerJob?.cancel()
        _uiState.update { it.copy(restTimer = it.restTimer.copy(isRunning = false)) }
    }

    fun resetRestTimer() {
        timerJob?.cancel()
        _uiState.update {
            it.copy(
                restTimer = it.restTimer.copy(
                    isRunning = false,
                    remainingSeconds = it.restTimer.totalSeconds,
                    finishedRecently = false
                )
            )
        }
    }

    fun adjustRestTimerSeconds(delta: Int) {
        val current = _uiState.value.restTimer
        val nextRem = (current.remainingSeconds + delta).coerceIn(10, 600)
        val nextTotal = if (nextRem > current.totalSeconds) nextRem else current.totalSeconds
        if (current.isRunning) {
            startRestTimer(nextRem, current.exerciseName)
        } else {
            _uiState.update {
                it.copy(
                    restTimer = current.copy(
                        totalSeconds = nextTotal,
                        remainingSeconds = nextRem,
                        finishedRecently = false
                    )
                )
            }
        }
    }

    fun dismissRestTimer() {
        timerJob?.cancel()
        _uiState.update { it.copy(restTimer = it.restTimer.copy(isVisible = false, isRunning = false)) }
    }

    fun minimizeRestTimer() {
        _uiState.update { it.copy(restTimer = it.restTimer.copy(isVisible = false)) }
    }

    fun reopenRestTimer() {
        _uiState.update { it.copy(restTimer = it.restTimer.copy(isVisible = true)) }
    }

    // Settings
    fun updateAudioSettings(transform: (AudioSettings) -> AudioSettings) {
        val updated = transform(_uiState.value.audioSettings)
        repository.saveAudioSettings(updated)
        _uiState.update { it.copy(audioSettings = updated) }
    }

    fun testVoiceAlert() {
        val audio = _uiState.value.audioSettings
        voiceManager.testVoice(audio.voiceEnabled, audio.vibrationEnabled)
        _uiState.update {
            it.copy(
                snackMessage = if (voiceManager.isPersianVoiceInstalled()) {
                    "پیام صوتی و لرزش آزمایشی پخش شد"
                } else {
                    "زنگ هشدار صوتی و لرزش پخش شد (برای کلام صوتی، بسته صدا را در تنظیمات گوشی نصب کنید)"
                }
            )
        }
    }

    fun activateProCode(code: String) {
        viewModelScope.launch {
            val (ok, status) = repository.activateLicenseCode(code)
            _uiState.update {
                it.copy(
                    accessStatus = status,
                    showPaywallSheet = if (ok) false else it.showPaywallSheet,
                    snackMessage = if (ok) {
                        "نسخه پرو با موفقیت فعال شد"
                    } else {
                        "کد فعال‌سازی معتبر نیست یا با کد دستگاه مطابقت ندارد"
                    }
                )
            }
        }
    }

    fun openMyketStore() {
        val opened = repository.trialManager.openMyketStore()
        if (!opened) {
            _uiState.update { it.copy(snackMessage = "مایکت روی این دستگاه در دسترس نیست") }
        }
    }

    fun showSnack(message: String) {
        _uiState.update { it.copy(snackMessage = message) }
    }

    fun clearSnack() {
        _uiState.update { it.copy(snackMessage = null) }
    }

    override fun onCleared() {
        timerJob?.cancel()
        voiceManager.release()
        super.onCleared()
    }
}
