package com.example.domain

import com.example.data.catalog.EquipmentType
import com.example.data.catalog.ExerciseCatalog
import com.example.data.catalog.ExerciseInfo
import com.example.data.catalog.MuscleGroup
import com.example.data.local.DietMealEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WorkoutDayEntity
import com.example.data.local.WorkoutExerciseEntity
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.round
import kotlin.math.roundToInt
import kotlin.random.Random

data class UserOnboardingInput(
    val fullName: String,
    val age: Int,
    val gender: String, // "مرد" یا "زن"
    val heightCm: Int,
    val weightKg: Float,
    val targetWeightKg: Float,
    val experienceMonths: Int,
    val trainingDaysPerWeek: Int,
    val goal: String,
    val equipment: String,
    val activityLevel: String
)

data class GeneratedPlanBundle(
    val profile: UserProfileEntity,
    val workoutDays: List<Pair<WorkoutDayEntity, List<WorkoutExerciseEntity>>>,
    val dietMeals: List<DietMealEntity>
)

object FitnessPlanGenerator {

    val goals = listOf(
        "افزایش حجم عضلانی",
        "چربی‌سوزی و کات",
        "قدرت و استقامت",
        "تناسب و فرم‌دهی"
    )

    val equipmentOptions = listOf(
        EquipmentType.GYM_FULL.labelFa,
        EquipmentType.DUMBBELL_BARBELL.labelFa,
        EquipmentType.BODYWEIGHT.labelFa
    )

    val activityLevels = listOf(
        "کم‌تحرک (کار نشسته)",
        "متوسط (فعالیت روزانه عادی)",
        "پرتحرک (شغل فعال)"
    )

    fun calculateBmi(weightKg: Float, heightCm: Int): Float {
        if (heightCm <= 0) return 0f
        val hMeters = heightCm / 100f
        return weightKg / (hMeters * hMeters)
    }

    fun bmiLabel(bmi: Float): String = when {
        bmi < 18.5f -> "کمبود وزن"
        bmi < 25f -> "محدوده نرمال"
        bmi < 30f -> "اضافه‌وزن"
        else -> "چاقی"
    }

    fun experienceTier(months: Int): String = when {
        months < 4 -> "تازه‌کار"
        months < 12 -> "مقدماتی"
        months < 24 -> "متوسط"
        else -> "پیشرفته"
    }

    fun generate(input: UserOnboardingInput, extraEntropy: Long = 0L): GeneratedPlanBundle {
        val signature = computeProfileSignature(input, extraEntropy)
        val rng = Random(signature)

        // 1. Nutrition math (Mifflin-St Jeor)
        val isMale = input.gender == "مرد"
        val bmr = if (isMale) {
            (10f * input.weightKg) + (6.25f * input.heightCm) - (5f * input.age) + 5f
        } else {
            (10f * input.weightKg) + (6.25f * input.heightCm) - (5f * input.age) - 161f
        }

        val baseActivity = when {
            input.activityLevel.startsWith("پرتحرک") -> 1.48f
            input.activityLevel.startsWith("متوسط") -> 1.35f
            else -> 1.24f
        }
        val trainingBonus = (input.trainingDaysPerWeek - 2).coerceIn(0, 4) * 0.055f
        val tdee = bmr * (baseActivity + trainingBonus)

        val weightDiff = input.targetWeightKg - input.weightKg
        val calorieAdjustment = when (input.goal) {
            "افزایش حجم عضلانی" -> (260f + (weightDiff.coerceIn(0f, 15f) * 12f)).coerceIn(240f, 440f)
            "چربی‌سوزی و کات" -> -(320f + (abs(weightDiff).coerceIn(0f, 20f) * 9f)).coerceIn(300f, 520f)
            "قدرت و استقامت" -> if (weightDiff > 2f) 180f else 80f
            else -> when {
                weightDiff < -3f -> -220f
                weightDiff > 3f -> 150f
                else -> 0f
            }
        }
        val floorCalories = if (isMale) 1500 else 1250
        val dailyCalories = max(floorCalories, ((tdee + calorieAdjustment) / 10f).roundToInt() * 10)

        val proteinFactor = when (input.goal) {
            "چربی‌سوزی و کات" -> 2.05f
            "افزایش حجم عضلانی" -> 1.90f
            "قدرت و استقامت" -> 1.85f
            else -> 1.75f
        }
        val proteinG = (input.weightKg * proteinFactor).roundToInt().coerceIn(70, 250)
        val fatRatio = if (isMale) 0.25f else 0.28f
        val fatG = ((dailyCalories * fatRatio) / 9f).roundToInt().coerceIn(40, 120)
        val remainingCals = (dailyCalories - (proteinG * 4) - (fatG * 9)).coerceAtLeast(360)
        val carbsG = (remainingCals / 4f).roundToInt()
        val waterLiters = (((input.weightKg * 0.036f) + (input.trainingDaysPerWeek * 0.08f)) * 10f).roundToInt() / 10f

        // 2. Experience & age modifiers
        val expMultiplier = when {
            input.experienceMonths < 3 -> 0.72f
            input.experienceMonths < 9 -> 0.88f
            input.experienceMonths < 18 -> 1.05f
            input.experienceMonths < 36 -> 1.22f
            else -> 1.38f
        }
        val ageModifier = when {
            input.age < 22 -> 0.96f
            input.age <= 38 -> 1.0f
            input.age <= 50 -> 0.92f
            else -> 0.82f
        }
        val seniorFriendly = input.age >= 45

        val splitName = when (input.trainingDaysPerWeek) {
            3 -> if (input.goal == "تناسب و فرم‌دهی" && !isMale) "فول‌بادی فرم‌دهی (۳ روزه)" else "فول‌بادی علمی (۳ روزه)"
            4 -> "بالاتنه / پایین‌تنه (۴ روزه)"
            5 -> "پوش / پول / پا + ترکیبی (۵ روزه)"
            else -> "پوش / پول / پا حرفه‌ای (۶ روزه)"
        }

        val bmi = calculateBmi(input.weightKg, input.heightCm)
        val coachSummary = buildString {
            append("${input.fullName.ifBlank { "ورزشکار" }} عزیز، ")
            append("برنامه شما بر اساس سطح «${experienceTier(input.experienceMonths)}» ")
            append("و شاخص توده بدنی ${String.format("%.1f", bmi).replace('.', '/')} ")
            append("با هدف «${input.goal}» طراحی شده است. ")
            if (seniorFriendly) {
                append("با توجه به سن شما، زمان استراحت و گرم‌کردن مفاصل بهینه شده است.")
            } else {
                append("با رعایت اضافه‌بار تدریجی، هر ۲ هفته وزنه‌ها را کنترل‌شده ارتقا دهید.")
            }
        }

        val profile = UserProfileEntity(
            id = 1,
            fullName = input.fullName.ifBlank { "ورزشکار" },
            age = input.age,
            gender = input.gender,
            heightCm = input.heightCm,
            weightKg = input.weightKg,
            targetWeightKg = input.targetWeightKg,
            experienceMonths = input.experienceMonths,
            trainingDaysPerWeek = input.trainingDaysPerWeek,
            goal = input.goal,
            equipment = input.equipment,
            activityLevel = input.activityLevel,
            profileSignature = signature,
            dailyCalories = dailyCalories,
            proteinGrams = proteinG,
            carbsGrams = carbsG,
            fatGrams = fatG,
            waterLiters = waterLiters,
            splitName = splitName,
            coachSummary = coachSummary
        )

        // 3. Build Workout Days uniquely
        val availablePool = filterExercisesByEquipment(input.equipment)
        val workoutDays = buildWorkoutSplit(
            input = input,
            pool = availablePool,
            isMale = isMale,
            expMultiplier = expMultiplier,
            ageModifier = ageModifier,
            seniorFriendly = seniorFriendly,
            rng = rng
        )

        // 4. Build 3 distinct daily Iranian meal plan variants scaled exactly to user macros
        val dietMeals = buildPersonalizedDiet(
            dailyCalories = dailyCalories,
            proteinG = proteinG,
            carbsG = carbsG,
            fatG = fatG,
            goal = input.goal,
            rng = rng
        )

        return GeneratedPlanBundle(profile, workoutDays, dietMeals)
    }

    private fun computeProfileSignature(input: UserOnboardingInput, extraEntropy: Long): Long {
        val raw = "${input.fullName.trim()}|${input.age}|${input.gender}|${input.heightCm}|" +
            "${(input.weightKg * 10).toInt()}|${(input.targetWeightKg * 10).toInt()}|" +
            "${input.experienceMonths}|${input.trainingDaysPerWeek}|${input.goal}|" +
            "${input.equipment}|${input.activityLevel}|$extraEntropy"
        var hash = 1125899906842597L
        for (ch in raw) {
            hash = 31L * hash + ch.code.toLong()
        }
        return hash
    }

    private fun filterExercisesByEquipment(equipment: String): List<ExerciseInfo> {
        return when (equipment) {
            EquipmentType.BODYWEIGHT.labelFa -> ExerciseCatalog.all.filter { it.supportsBodyweight }
            EquipmentType.DUMBBELL_BARBELL.labelFa -> ExerciseCatalog.all.filter { it.supportsDumbbellBarbell }
            else -> ExerciseCatalog.all
        }.ifEmpty { ExerciseCatalog.all }
    }

    private fun buildWorkoutSplit(
        input: UserOnboardingInput,
        pool: List<ExerciseInfo>,
        isMale: Boolean,
        expMultiplier: Float,
        ageModifier: Float,
        seniorFriendly: Boolean,
        rng: Random
    ): List<Pair<WorkoutDayEntity, List<WorkoutExerciseEntity>>> {
        val templates: List<Triple<String, String, List<MuscleGroup>>> = when (input.trainingDaysPerWeek) {
            3 -> if (!isMale && input.goal == "تناسب و فرم‌دهی") {
                listOf(
                    Triple("پایین‌تنه و فرم‌دهی باسن", "پا، باسن و شکم", listOf(MuscleGroup.LEGS, MuscleGroup.LEGS, MuscleGroup.LEGS, MuscleGroup.CORE, MuscleGroup.BACK)),
                    Triple("بالاتنه و اصلاح فرم", "پشت، سرشانه و سینه", listOf(MuscleGroup.BACK, MuscleGroup.SHOULDERS, MuscleGroup.CHEST, MuscleGroup.ARMS, MuscleGroup.CORE)),
                    Triple("فول‌بادی قدرت و چربی‌سوزی", "کل بدن", listOf(MuscleGroup.LEGS, MuscleGroup.LEGS, MuscleGroup.BACK, MuscleGroup.CHEST, MuscleGroup.SHOULDERS, MuscleGroup.CORE))
                )
            } else {
                listOf(
                    Triple("فول‌بادی A (فشار و چهارسر)", "سینه، پا، شانه، شکم", listOf(MuscleGroup.CHEST, MuscleGroup.LEGS, MuscleGroup.BACK, MuscleGroup.SHOULDERS, MuscleGroup.ARMS, MuscleGroup.CORE)),
                    Triple("فول‌بادی B (کشش و پشت‌پا)", "پشت، همسترینگ، بازو", listOf(MuscleGroup.BACK, MuscleGroup.LEGS, MuscleGroup.CHEST, MuscleGroup.ARMS, MuscleGroup.SHOULDERS, MuscleGroup.CORE)),
                    Triple("فول‌بادی C (هیپرتروفی ترکیبی)", "کل بدن", listOf(MuscleGroup.LEGS, MuscleGroup.BACK, MuscleGroup.CHEST, MuscleGroup.SHOULDERS, MuscleGroup.ARMS, MuscleGroup.CORE))
                )
            }
            4 -> listOf(
                Triple("بالاتنه قدرتی", "سینه، پشت، سرشانه", listOf(MuscleGroup.CHEST, MuscleGroup.BACK, MuscleGroup.CHEST, MuscleGroup.BACK, MuscleGroup.SHOULDERS, MuscleGroup.ARMS)),
                Triple("پایین‌تنه و میان‌تنه", "چهارسر، باسن، شکم", listOf(MuscleGroup.LEGS, MuscleGroup.LEGS, MuscleGroup.LEGS, MuscleGroup.LEGS, MuscleGroup.CORE)),
                Triple("بالاتنه حجمی", "پشت، سینه، بازو", listOf(MuscleGroup.BACK, MuscleGroup.CHEST, MuscleGroup.SHOULDERS, MuscleGroup.SHOULDERS, MuscleGroup.ARMS, MuscleGroup.ARMS)),
                Triple("پایین‌تنه فرم و قدرت", "همسترینگ، باسن، ساق", listOf(MuscleGroup.LEGS, MuscleGroup.LEGS, MuscleGroup.LEGS, MuscleGroup.CORE, MuscleGroup.CORE))
            )
            5 -> listOf(
                Triple("روز فشار (Push)", "سینه، سرشانه، پشت بازو", listOf(MuscleGroup.CHEST, MuscleGroup.CHEST, MuscleGroup.SHOULDERS, MuscleGroup.SHOULDERS, MuscleGroup.ARMS)),
                Triple("روز کشش (Pull)", "پشت، زیربغل، جلو بازو", listOf(MuscleGroup.BACK, MuscleGroup.BACK, MuscleGroup.BACK, MuscleGroup.SHOULDERS, MuscleGroup.ARMS)),
                Triple("روز پا و باسن", "چهارسر، همسترینگ، ساق", listOf(MuscleGroup.LEGS, MuscleGroup.LEGS, MuscleGroup.LEGS, MuscleGroup.LEGS, MuscleGroup.CORE)),
                Triple("بالاتنه ترکیبی", "سینه، پشت، سرشانه", listOf(MuscleGroup.CHEST, MuscleGroup.BACK, MuscleGroup.SHOULDERS, MuscleGroup.ARMS, MuscleGroup.CORE)),
                Triple("پایین‌تنه و فرم‌دهی", "باسن، همسترینگ، شکم", listOf(MuscleGroup.LEGS, MuscleGroup.LEGS, MuscleGroup.LEGS, MuscleGroup.CORE, MuscleGroup.CORE))
            )
            else -> listOf(
                Triple("فشار A (سنگین)", "سینه، سرشانه، پشت بازو", listOf(MuscleGroup.CHEST, MuscleGroup.CHEST, MuscleGroup.SHOULDERS, MuscleGroup.ARMS)),
                Triple("کشش A (سنگین)", "پشت، زیربغل، جلو بازو", listOf(MuscleGroup.BACK, MuscleGroup.BACK, MuscleGroup.BACK, MuscleGroup.ARMS)),
                Triple("پا و شکم A", "چهارسر، باسن، میان‌تنه", listOf(MuscleGroup.LEGS, MuscleGroup.LEGS, MuscleGroup.LEGS, MuscleGroup.CORE)),
                Triple("فشار B (حجمی)", "بالاسینه، نشر، پشت بازو", listOf(MuscleGroup.CHEST, MuscleGroup.SHOULDERS, MuscleGroup.SHOULDERS, MuscleGroup.ARMS)),
                Triple("کشش B (حجمی)", "زیربغل، پشت شانه، جلو بازو", listOf(MuscleGroup.BACK, MuscleGroup.BACK, MuscleGroup.SHOULDERS, MuscleGroup.ARMS)),
                Triple("پا و فرم‌دهی B", "همسترینگ، باسن، ساق، شکم", listOf(MuscleGroup.LEGS, MuscleGroup.LEGS, MuscleGroup.LEGS, MuscleGroup.CORE))
            )
        }

        val warmupTips = listOf(
            "۸ دقیقه نرمش پویا و چرخش مفاصل شانه و لگن پیش از ست اول.",
            "۲ ست گرم‌کردنی سبک از حرکت اول با ۵۰ درصد وزنه اصلی.",
            "تمرکز بر دامنه حرکت کامل و تنفس منظم در تمام ست‌ها.",
            "۵ دقیقه کشش ملایم در پایان جلسه برای ریکاوری سریع‌تر."
        )

        return templates.mapIndexed { dayIndex, (title, focus, slotGroups) ->
            val usedInDay = mutableSetOf<String>()
            val exerciseEntities = mutableListOf<WorkoutExerciseEntity>()

            slotGroups.forEachIndexed { idx, group ->
                val candidates = pool.filter { it.muscleGroup == group && it.id !in usedInDay }
                    .ifEmpty { ExerciseCatalog.all.filter { it.muscleGroup == group } }

                // Prefer compound early in the session, vary using seeded random
                val weightedCandidates = if (idx < 2) {
                    candidates.sortedByDescending { if (it.isCompound) 1 else 0 }.take(3)
                } else {
                    candidates.shuffled(rng)
                }
                val chosen = weightedCandidates.randomOrNull(rng) ?: candidates.first()
                usedInDay.add(chosen.id)

                val sets = computeSets(input, chosen.isCompound, seniorFriendly, idx)
                val reps = computeReps(input.goal, chosen.isCompound, chosen.id)
                val rest = computeRestSeconds(input.goal, chosen.isCompound, seniorFriendly)
                val suggestedKg = computeSuggestedWeight(
                    exercise = chosen,
                    bodyWeightKg = input.weightKg,
                    isMale = isMale,
                    expMultiplier = expMultiplier,
                    ageModifier = ageModifier,
                    rng = rng
                )
                val tempo = when (input.goal) {
                    "قدرت و استقامت" -> "۲-۱-۱"
                    "چربی‌سوزی و کات" -> "۲-۰-۱"
                    else -> "۳-۱-۱"
                }
                val coachNote = buildExerciseNote(input, chosen, suggestedKg, seniorFriendly)

                exerciseEntities.add(
                    WorkoutExerciseEntity(
                        dayId = 0, // populated inside Room transaction
                        exerciseId = chosen.id,
                        exerciseName = chosen.nameFa,
                        muscleGroup = chosen.muscleGroup.labelFa,
                        orderIndex = idx,
                        targetSets = sets,
                        targetReps = reps,
                        targetRestSeconds = rest,
                        suggestedWeightKg = suggestedKg,
                        tempo = tempo,
                        coachNote = coachNote
                    )
                )
            }

            val estMinutes = (exerciseEntities.sumOf { it.targetSets * (it.targetRestSeconds + 42) } / 60) + 10
            val dayEntity = WorkoutDayEntity(
                dayNumber = dayIndex + 1,
                title = title,
                focusArea = focus,
                estimatedMinutes = estMinutes.coerceIn(35, 85),
                warmupTip = warmupTips[(dayIndex + rng.nextInt(4)) % warmupTips.size]
            )
            dayEntity to exerciseEntities
        }
    }

    private fun computeSets(
        input: UserOnboardingInput,
        isCompound: Boolean,
        seniorFriendly: Boolean,
        orderIndex: Int
    ): Int {
        var sets = if (isCompound) 4 else 3
        if (input.experienceMonths < 3) sets = if (isCompound) 3 else 2
        if (input.experienceMonths >= 24 && isCompound && orderIndex == 0) sets = 4
        if (seniorFriendly && sets > 3) sets = 3
        if (input.goal == "تناسب و فرم‌دهی" && !isCompound) sets = 3
        return sets.coerceIn(2, 4)
    }

    private fun computeReps(goal: String, isCompound: Boolean, exerciseId: String): String {
        if (exerciseId == "plank_hold") {
            return when (goal) {
                "قدرت و استقامت" -> "۴۵ تا ۶۰ ثانیه"
                "چربی‌سوزی و کات" -> "۴۰ تا ۵۰ ثانیه"
                else -> "۳۰ تا ۴۵ ثانیه"
            }
        }
        return when (goal) {
            "افزایش حجم عضلانی" -> if (isCompound) "۸ تا ۱۰" else "۱۰ تا ۱۲"
            "چربی‌سوزی و کات" -> if (isCompound) "۱۰ تا ۱۲" else "۱۲ تا ۱۵"
            "قدرت و استقامت" -> if (isCompound) "۶ تا ۸" else "۱۰ تا ۱۲"
            else -> if (isCompound) "۱۰ تا ۱۲" else "۱۲ تا ۱۵"
        }
    }

    private fun computeRestSeconds(goal: String, isCompound: Boolean, seniorFriendly: Boolean): Int {
        val base = when (goal) {
            "قدرت و استقامت" -> if (isCompound) 120 else 75
            "افزایش حجم عضلانی" -> if (isCompound) 90 else 60
            "چربی‌سوزی و کات" -> if (isCompound) 60 else 45
            else -> if (isCompound) 75 else 60
        }
        return if (seniorFriendly) base + 15 else base
    }

    private fun computeSuggestedWeight(
        exercise: ExerciseInfo,
        bodyWeightKg: Float,
        isMale: Boolean,
        expMultiplier: Float,
        ageModifier: Float,
        rng: Random
    ): Float {
        val baseRatio = if (isMale) exercise.weightRatioMale else exercise.weightRatioFemale
        if (baseRatio <= 0f) return 0f
        val jitter = 0.94f + rng.nextFloat() * 0.12f
        val raw = bodyWeightKg * baseRatio * expMultiplier * ageModifier * jitter
        val step = if (exercise.equipment.contains("دمبل")) 1f else 2.5f
        return (round(raw / step) * step).coerceAtLeast(if (exercise.equipment.contains("دمبل")) 2f else 5f)
    }

    private fun buildExerciseNote(
        input: UserOnboardingInput,
        exercise: ExerciseInfo,
        suggestedKg: Float,
        seniorFriendly: Boolean
    ): String {
        val weightHint = if (suggestedKg > 0f) {
            "شروع پیشنهادی حدود ${if (suggestedKg % 1f == 0f) suggestedKg.toInt() else suggestedKg} کیلوگرم."
        } else {
            "با تمرکز کامل روی وزن بدن و کنترل فرم اجرا شود."
        }
        val extra = when {
            seniorFriendly -> " کنترل مفاصل و تنفس آرام اولویت اصلی است."
            input.goal == "چربی‌سوزی و کات" -> " استراحت بین ست را دقیق رعایت کنید."
            input.goal == "افزایش حجم عضلانی" -> " در ست آخر ۱ تا ۲ تکرار تا ناتوانی نگه دارید."
            else -> " ریتم آرام و انقباض اوج حرکت را حفظ کنید."
        }
        return weightHint + extra
    }

    private data class MealTemplate(
        val slotOrder: Int,
        val slotName: String,
        val title: String,
        val baseProteinRatio: Float,
        val baseCarbsRatio: Float,
        val baseFatRatio: Float,
        val ingredientsBuilder: (pG: Int, cG: Int, fG: Int) -> String,
        val swapTip: String
    )

    private fun buildPersonalizedDiet(
        dailyCalories: Int,
        proteinG: Int,
        carbsG: Int,
        fatG: Int,
        goal: String,
        rng: Random
    ): List<DietMealEntity> {
        val breakfasts = listOf(
            MealTemplate(
                1, "صبحانه", "املت پروتئینی با نان سنگک", 0.22f, 0.22f, 0.25f,
                { p, c, f ->
                    val eggs = (p / 7f).roundToInt().coerceIn(2, 6)
                    val bread = (c * 1.9f).roundToInt().coerceIn(40, 130)
                    val cheese = (f * 2.2f).roundToInt().coerceIn(15, 50)
                    "${eggs} عدد سفیده + ۲ عدد تخم‌مرغ کامل، ${bread} گرم نان سنگک سبوس‌دار، ${cheese} گرم پنیر کم‌چرب، خیار و گوجه."
                },
                "می‌توانید به‌جای نان سنگک از ${"۵۰"} تا ۷۰ گرم جو دوسر پرک استفاده کنید."
            ),
            MealTemplate(
                1, "صبحانه", "اوتمیل انرژی‌بخش با شیر و موز", 0.20f, 0.26f, 0.22f,
                { p, c, f ->
                    val oats = (c * 1.25f).roundToInt().coerceIn(35, 110)
                    val milk = (p * 7f).roundToInt().coerceIn(150, 320)
                    val walnuts = (f / 4f).roundToInt().coerceIn(2, 6)
                    "${oats} گرم جو دوسر پرک پخته‌شده در ${milk} میلی‌لیتر شیر کم‌چرب، نصف موز، ${walnuts} عدد مغز گردو و دارچین."
                },
                "برای پروتئین بیشتر یک اسکوپ وی یا ۱۰۰ گرم ماست ایسلندی اضافه کنید."
            ),
            MealTemplate(
                1, "صبحانه", "نان جو، پنیر لیقوان کم‌نمک و گردو", 0.19f, 0.23f, 0.28f,
                { p, c, f ->
                    val bread = (c * 1.8f).roundToInt().coerceIn(40, 120)
                    val cheese = (p * 2.2f).roundToInt().coerceIn(35, 95)
                    val walnuts = (f / 4.5f).roundToInt().coerceIn(2, 6)
                    "${bread} گرم نان بربری یا جو، ${cheese} گرم پنیر کم‌نمک و کم‌چرب، ${walnuts} عدد گردو و چای سبز بدون قند."
                },
                "اضافه کردن ۲ عدد تخم‌مرغ آب‌پز کیفیت آمینواسید این وعده را عالی می‌کند."
            )
        )

        val midMornings = listOf(
            MealTemplate(
                2, "میان‌وعده صبح", "ماست ایسلندی و میوه فصل", 0.15f, 0.12f, 0.12f,
                { p, c, f ->
                    val yogurt = (p * 9f).roundToInt().coerceIn(120, 280)
                    val almonds = (f * 1.3f).roundToInt().coerceIn(8, 22)
                    val apple = if (c > 25) "۱ عدد سیب متوسط" else "نصف عدد سیب"
                    "${yogurt} گرم ماست ایسلندی یا یونانی کم‌چرب، $apple و ${almonds} عدد بادام خام."
                },
                "می‌توانید به‌جای بادام از ۱۵ گرم تخمه کدو بو داده بدون نمک استفاده کنید."
            ),
            MealTemplate(
                2, "میان‌وعده صبح", "خرما، کره بادام‌زمینی و شیر", 0.12f, 0.15f, 0.18f,
                { p, c, f ->
                    val dates = (c / 11f).roundToInt().coerceIn(2, 5)
                    val pb = (f * 1.8f).roundToInt().coerceIn(10, 28)
                    val milk = (p * 9f).roundToInt().coerceIn(150, 280)
                    "${dates} عدد خرما، ${pb} گرم کره بادام‌زمینی طبیعی و ${milk} میلی‌لیتر شیر کم‌چرب."
                },
                "در دوره کات مقدار خرما را به ۲ عدد کاهش دهید."
            ),
            MealTemplate(
                2, "میان‌وعده صبح", "ساندویچ سبک تخم‌مرغ آب‌پز", 0.16f, 0.13f, 0.14f,
                { p, c, f ->
                    val eggs = (p / 6.5f).roundToInt().coerceIn(2, 4)
                    val bread = (c * 1.8f).roundToInt().coerceIn(30, 80)
                    "${eggs} عدد تخم‌مرغ آب‌پز (یا سفیده)، ${bread} گرم نان سبوس‌دار، کاهو و فلفل سیاه."
                },
                "اضافه کردن چند قطره روغن زیتون فرابکر طعم و چربی مفید را تکمیل می‌کند."
            )
        )

        val lunches = listOf(
            MealTemplate(
                3, "ناهار", "چلو سینه مرغ گریل و سالاد شیرازی", 0.30f, 0.33f, 0.18f,
                { p, c, f ->
                    val chicken = (p * 3.4f).roundToInt().coerceIn(110, 260)
                    val rice = (c * 3.2f).roundToInt().coerceIn(90, 280)
                    val oil = (f * 0.8f).roundToInt().coerceIn(4, 14)
                    "${chicken} گرم سینه مرغ گریل یا کبابی، ${rice} گرم برنج کته کم‌روغن، سالاد شیرازی با ${oil} گرم روغن زیتون."
                },
                "برنج را می‌توان با همان وزن برنج قهوه‌ای یا سیب‌زمینی تنوری جایگزین کرد."
            ),
            MealTemplate(
                3, "ناهار", "عدس‌پلو رژیمی با گوشت چرخ‌کرده کم‌چرب", 0.28f, 0.34f, 0.22f,
                { p, c, f ->
                    val meat = (p * 3.7f).roundToInt().coerceIn(100, 230)
                    val riceLentil = (c * 3.0f).roundToInt().coerceIn(100, 270)
                    "${riceLentil} گرم عدس‌پلو دم‌کشیده کم‌روغن با ${meat} گرم گوشت گوساله کم‌چرب و یک کاسه ماست خیار."
                },
                "از کشمش کم یا بدون کشمش برای کنترل قند در برنامه چربی‌سوزی استفاده کنید."
            ),
            MealTemplate(
                3, "ناهار", "ماهی قزل‌آلا تنوری با سیب‌زمینی و سبزیجات", 0.29f, 0.30f, 0.25f,
                { p, c, f ->
                    val fish = (p * 3.9f).roundToInt().coerceIn(120, 260)
                    val potato = (c * 4.2f).roundToInt().coerceIn(130, 340)
                    "${fish} گرم فیله ماهی قزل‌آلا پخته‌شده با لیمو، ${potato} گرم سیب‌زمینی تنوری، بروکلی و کدو بخارپز."
                },
                "به‌جای ماهی می‌توانید از کنسرو تن ماهی در آب نمک (آبکش‌شده) استفاده کنید."
            )
        )

        val preWorkouts = listOf(
            MealTemplate(
                4, "عصرانه و قبل تمرین", "موز، قهوه تلخ و مغز بادام", 0.08f, 0.17f, 0.12f,
                { _, c, f ->
                    val banana = if (c > 32) "۱ عدد موز بزرگ" else "۱ عدد موز متوسط"
                    val almonds = (f * 1.1f).roundToInt().coerceIn(6, 16)
                    "$banana، یک فنجان قهوه تلخ یا اسپرسو (۴۵ دقیقه قبل تمرین) و ${almonds} عدد بادام."
                },
                "اگر تمرین شما شب است، قهوه را با چای بدون کافئین جایگزین کنید."
            ),
            MealTemplate(
                4, "عصرانه و قبل تمرین", "سیب‌زمینی آب‌پز با ماست و نعنا", 0.10f, 0.18f, 0.08f,
                { p, c, _ ->
                    val potato = (c * 4.4f).roundToInt().coerceIn(110, 260)
                    val yogurt = (p * 8f).roundToInt().coerceIn(100, 190)
                    "${potato} گرم سیب‌زمینی آب‌پز، ${yogurt} گرم ماست کم‌چرب، نعنا خشک و کمی نمک."
                },
                "گزینه عالی برای تامین انرژی پایدار در جلسات سنگین پا."
            ),
            MealTemplate(
                4, "عصرانه و قبل تمرین", "نان تست سبوس‌دار با عسل و شیر کم‌چرب", 0.10f, 0.19f, 0.10f,
                { p, c, _ ->
                    val slices = (c / 15f).roundToInt().coerceIn(1, 3)
                    val honey = (c * 0.25f).roundToInt().coerceIn(6, 15)
                    "${slices} برش نان تست سبوس‌دار، ${honey} گرم عسل طبیعی و یک لیوان شیر کم‌چرب."
                },
                "در صورت عدم تحمل لاکتوز از شیر بدون لاکتوز یا شیر سویا استفاده کنید."
            )
        )

        val dinners = listOf(
            MealTemplate(
                5, "شام و ریکاوری", "کباب تابه مرغ با نان سبوس‌دار و سبزیجات", 0.25f, 0.14f, 0.20f,
                { p, c, f ->
                    val chicken = (p * 3.5f).roundToInt().coerceIn(110, 240)
                    val bread = (c * 1.8f).roundToInt().coerceIn(30, 95)
                    "${chicken} گرم کباب تابه سینه مرغ با پیاز و سماق، ${bread} گرم نان سنگک و گوجه کبابی."
                },
                "برای سبک‌تر شدن شام، مقدار نان را نصف کرده و سبزیجات بیشتری اضافه کنید."
            ),
            MealTemplate(
                5, "شام و ریکاوری", "خوراک عدس یا لوبیا چیتی با فیله بوقلمون", 0.26f, 0.16f, 0.18f,
                { p, c, _ ->
                    val turkey = (p * 3.4f).roundToInt().coerceIn(100, 220)
                    val beans = (c * 3.6f).roundToInt().coerceIn(90, 220)
                    "${turkey} گرم فیله بوقلمون یا مرغ گریل، ${beans} گرم خوراک لوبیا چیتی یا عدسی کم‌روغن و سالاد فصل."
                },
                "فیبر بالای حبوبات به سیری طولانی‌مدت در شب کمک می‌کند."
            ),
            MealTemplate(
                5, "شام و ریکاوری", "سالاد تن ماهی با نخودفرنگی و تخم‌مرغ", 0.27f, 0.12f, 0.22f,
                { p, c, f ->
                    val tuna = (p * 3.2f).roundToInt().coerceIn(100, 190)
                    val oil = (f * 0.7f).roundToInt().coerceIn(5, 14)
                    val bread = (c * 1.7f).roundToInt().coerceIn(25, 70)
                    "${tuna} گرم تن ماهی آبکش‌شده، ۲ عدد سفیده تخم‌مرغ، کاهو، خیار، ${oil} گرم روغن زیتون و ${bread} گرم نان جو."
                },
                "چاشنی آب‌لیمو تازه و آویشن جایگزین عالی سس‌های پرکالری است."
            )
        )

        val result = mutableListOf<DietMealEntity>()
        val goalTipSuffix = when (goal) {
            "چربی‌سوزی و کات" -> " (تمرکز بر کنترل روغن و قند ساده)"
            "افزایش حجم عضلانی" -> " (مناسب برای ریکاوری و عضله‌سازی)"
            else -> ""
        }

        for (dayVariant in 0..2) {
            val picked = listOf(
                breakfasts[(dayVariant + rng.nextInt(3)) % breakfasts.size],
                midMornings[(dayVariant + rng.nextInt(3)) % midMornings.size],
                lunches[(dayVariant + rng.nextInt(3)) % lunches.size],
                preWorkouts[(dayVariant + rng.nextInt(3)) % preWorkouts.size],
                dinners[(dayVariant + rng.nextInt(3)) % dinners.size]
            )
            // Normalize ratios per day so exact daily sum matches user target macros
            val sumP = picked.sumOf { it.baseProteinRatio.toDouble() }.toFloat()
            val sumC = picked.sumOf { it.baseCarbsRatio.toDouble() }.toFloat()
            val sumF = picked.sumOf { it.baseFatRatio.toDouble() }.toFloat()

            picked.forEach { tmpl ->
                val p = (proteinG * (tmpl.baseProteinRatio / sumP)).roundToInt()
                val c = (carbsG * (tmpl.baseCarbsRatio / sumC)).roundToInt()
                val f = (fatG * (tmpl.baseFatRatio / sumF)).roundToInt()
                val cal = (p * 4) + (c * 4) + (f * 9)
                result.add(
                    DietMealEntity(
                        dayVariant = dayVariant,
                        slotOrder = tmpl.slotOrder,
                        slotName = tmpl.slotName,
                        title = tmpl.title,
                        description = tmpl.ingredientsBuilder(p, c, f) + goalTipSuffix,
                        calories = cal,
                        proteinG = p,
                        carbsG = c,
                        fatG = f,
                        swapTip = tmpl.swapTip
                    )
                )
            }
        }
        return result
    }
}
