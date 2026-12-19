package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface FitnessDao {

    // User profile
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun observeUserProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUserProfile(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProfile(profile: UserProfileEntity)

    // Workout Days & Exercises
    @Query("SELECT * FROM workout_days ORDER BY dayNumber ASC")
    fun observeWorkoutDays(): Flow<List<WorkoutDayEntity>>

    @Query("SELECT * FROM workout_exercises ORDER BY dayId ASC, orderIndex ASC")
    fun observeAllWorkoutExercises(): Flow<List<WorkoutExerciseEntity>>

    @Insert
    suspend fun insertWorkoutDay(day: WorkoutDayEntity): Long

    @Insert
    suspend fun insertWorkoutExercises(exercises: List<WorkoutExerciseEntity>)

    @Query("DELETE FROM workout_days")
    suspend fun clearWorkoutDays()

    @Query("DELETE FROM workout_exercises")
    suspend fun clearWorkoutExercises()

    @Transaction
    suspend fun replaceWorkoutPlan(
        daysWithExercises: List<Pair<WorkoutDayEntity, List<WorkoutExerciseEntity>>>
    ) {
        clearWorkoutExercises()
        clearWorkoutDays()
        for ((day, exercises) in daysWithExercises) {
            val dayId = insertWorkoutDay(day).toInt()
            insertWorkoutExercises(exercises.map { it.copy(dayId = dayId) })
        }
    }

    // Workout Session Logs
    @Query("SELECT * FROM workout_logs ORDER BY completedAt DESC")
    fun observeWorkoutLogs(): Flow<List<WorkoutLogEntity>>

    @Insert
    suspend fun insertWorkoutLog(log: WorkoutLogEntity): Long

    @Query("DELETE FROM workout_logs WHERE id = :id")
    suspend fun deleteWorkoutLog(id: Int)

    // Weight Notes Notebook
    @Query("SELECT * FROM weight_notes ORDER BY recordedAt DESC")
    fun observeWeightNotes(): Flow<List<WeightNoteEntity>>

    @Insert
    suspend fun insertWeightNote(note: WeightNoteEntity)

    @Insert
    suspend fun insertWeightNotes(notes: List<WeightNoteEntity>)

    @Query("DELETE FROM weight_notes WHERE id = :id")
    suspend fun deleteWeightNote(id: Int)

    // Body Measurements
    @Query("SELECT * FROM body_measurements ORDER BY recordedAt ASC")
    fun observeBodyMeasurements(): Flow<List<BodyMeasurementEntity>>

    @Insert
    suspend fun insertBodyMeasurement(measurement: BodyMeasurementEntity)

    @Query("DELETE FROM body_measurements WHERE id = :id")
    suspend fun deleteBodyMeasurement(id: Int)

    // Diet Meals & Completions
    @Query("SELECT * FROM diet_meals ORDER BY dayVariant ASC, slotOrder ASC")
    fun observeDietMeals(): Flow<List<DietMealEntity>>

    @Insert
    suspend fun insertDietMeals(meals: List<DietMealEntity>)

    @Query("DELETE FROM diet_meals")
    suspend fun clearDietMeals()

    @Transaction
    suspend fun replaceDietPlan(meals: List<DietMealEntity>) {
        clearDietMeals()
        insertDietMeals(meals)
    }

    @Query("SELECT * FROM meal_completions WHERE dateKey = :dateKey")
    fun observeMealCompletions(dateKey: String): Flow<List<MealCompletionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMealCompletion(completion: MealCompletionEntity)

    // Water tracking
    @Query("SELECT * FROM water_logs WHERE dateKey = :dateKey LIMIT 1")
    fun observeWaterLog(dateKey: String): Flow<WaterLogEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWaterLog(log: WaterLogEntity)

    // Trial record
    @Query("SELECT * FROM trial_record WHERE id = 1 LIMIT 1")
    suspend fun getTrialRecord(): TrialRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTrialRecord(record: TrialRecordEntity)
}
