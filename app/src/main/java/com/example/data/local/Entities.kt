package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val fullName: String,
    val age: Int,
    val gender: String, // "مرد" or "زن"
    val heightCm: Int,
    val weightKg: Float,
    val targetWeightKg: Float,
    val experienceMonths: Int,
    val trainingDaysPerWeek: Int,
    val goal: String,
    val equipment: String,
    val activityLevel: String,
    val profileSignature: Long,
    val dailyCalories: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val waterLiters: Float,
    val splitName: String,
    val coachSummary: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "workout_days")
data class WorkoutDayEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dayNumber: Int,
    val title: String,
    val focusArea: String,
    val estimatedMinutes: Int,
    val warmupTip: String
)

@Entity(tableName = "workout_exercises")
data class WorkoutExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dayId: Int,
    val exerciseId: String,
    val exerciseName: String,
    val muscleGroup: String,
    val orderIndex: Int,
    val targetSets: Int,
    val targetReps: String,
    val targetRestSeconds: Int,
    val suggestedWeightKg: Float,
    val tempo: String,
    val coachNote: String
)

@Entity(tableName = "workout_logs")
data class WorkoutLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dayNumber: Int,
    val dayTitle: String,
    val completedAt: Long = System.currentTimeMillis(),
    val durationMinutes: Int,
    val totalVolumeKg: Float,
    val completedSetsCount: Int,
    val note: String = ""
)

@Entity(tableName = "weight_notes")
data class WeightNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val exerciseId: String,
    val exerciseName: String,
    val weightKg: Float,
    val reps: Int,
    val setNumber: Int = 1,
    val note: String = "",
    val sessionLogId: Int? = null,
    val recordedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "body_measurements")
data class BodyMeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val weightKg: Float,
    val waistCm: Float? = null,
    val armCm: Float? = null,
    val note: String = "",
    val recordedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "diet_meals")
data class DietMealEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dayVariant: Int, // 0, 1, 2 for rotating unique daily menus
    val slotOrder: Int,
    val slotName: String, // صبحانه، میان‌وعده اول، ...
    val title: String,
    val description: String,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val swapTip: String
)

@Entity(tableName = "meal_completions")
data class MealCompletionEntity(
    @PrimaryKey val key: String, // "$dateKey:$mealId"
    val dateKey: String,
    val mealId: Int,
    val completed: Boolean
)

@Entity(tableName = "water_logs")
data class WaterLogEntity(
    @PrimaryKey val dateKey: String,
    val glassesCount: Int
)

@Entity(tableName = "trial_record")
data class TrialRecordEntity(
    @PrimaryKey val id: Int = 1,
    val deviceHash: String,
    val firstInstallMillis: Long,
    val isProUnlocked: Boolean = false
)
