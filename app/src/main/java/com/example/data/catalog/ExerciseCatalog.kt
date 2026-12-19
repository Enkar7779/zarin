package com.example.data.catalog

import com.example.R

enum class MuscleGroup(val labelFa: String) {
    CHEST("سینه"),
    BACK("پشت و زیربغل"),
    SHOULDERS("سرشانه"),
    ARMS("بازو"),
    LEGS("پا و باسن"),
    CORE("شکم و میان‌تنه")
}

enum class EquipmentType(val labelFa: String) {
    GYM_FULL("باشگاه کامل"),
    DUMBBELL_BARBELL("دمبل و هالتر"),
    BODYWEIGHT("وزن بدن")
}

data class ExerciseInfo(
    val id: String,
    val nameFa: String,
    val muscleGroup: MuscleGroup,
    val secondaryMuscles: String,
    val equipment: String,
    val difficulty: String, // مبتدی / متوسط / حرفه‌ای
    val imageRes: Int,
    val highlightZone: String, // chest, back, shoulders, biceps, triceps, quads, glutes, hamstrings, calves, core
    val weightRatioMale: Float, // starting working weight fraction of bodyweight for novice/avg baseline
    val weightRatioFemale: Float,
    val isCompound: Boolean,
    val supportsFullGym: Boolean = true,
    val supportsDumbbellBarbell: Boolean = true,
    val supportsBodyweight: Boolean = false,
    val steps: List<String>,
    val breathingCue: String,
    val commonMistake: String
)

object ExerciseCatalog {

    val all: List<ExerciseInfo> = listOf(
        // === CHEST ===
        ExerciseInfo(
            id = "bench_press_barbell",
            nameFa = "پرس سینه هالتر",
            muscleGroup = MuscleGroup.CHEST,
            secondaryMuscles = "سرشانه قدامی، پشت بازو",
            equipment = "هالتر و نیمکت صاف",
            difficulty = "متوسط",
            imageRes = R.drawable.img_exercise_chest_push,
            highlightZone = "chest",
            weightRatioMale = 0.65f,
            weightRatioFemale = 0.35f,
            isCompound = true,
            steps = listOf(
                "روی نیمکت صاف دراز بکشید و کتف‌ها را به هم نزدیک و به سمت پایین قفل کنید.",
                "میله را کمی بازتر از عرض شانه بگیرید و کف پاها را محکم روی زمین بگذارید.",
                "هالتر را با کنترل تا نزدیکی وسط سینه پایین بیاورید (آرنج‌ها با زاویه حدود ۴۵ درجه).",
                "با فشار پاها و انقباض عضلات سینه، میله را در مسیر مستقیم به بالا پرس کنید."
            ),
            breathingCue = "هنگام پایین آوردن میله دم بگیرید و در زمان پرس به بالا بازدم کنید.",
            commonMistake = "باز کردن بیش از حد آرنج‌ها (زاویه ۹۰ درجه) یا کوبیدن میله روی سینه."
        ),
        ExerciseInfo(
            id = "incline_dumbbell_press",
            nameFa = "پرس بالاسینه دمبل",
            muscleGroup = MuscleGroup.CHEST,
            secondaryMuscles = "سرشانه جلو، پشت بازو",
            equipment = "دمبل و نیمکت شیب‌دار",
            difficulty = "مبتدی",
            imageRes = R.drawable.img_exercise_chest_push,
            highlightZone = "chest",
            weightRatioMale = 0.22f,
            weightRatioFemale = 0.13f,
            isCompound = true,
            steps = listOf(
                "شیب نیمکت را روی ۳۰ درجه تنظیم کنید و دمبل‌ها را بالای شانه نگه دارید.",
                "سینه را بالا بدهید و کمر را در حالت قوس طبیعی حفظ کنید.",
                "دمبل‌ها را با کنترل پایین بیاورید تا کشش ملایمی در بخش بالایی سینه حس شود.",
                "دمبل‌ها را بدون برخورد شدید به یکدیگر به سمت بالا پرس کنید."
            ),
            breathingCue = "در فاز فرود دم عمیق و در فاز فشار به بالا بازدم کنترل‌شده.",
            commonMistake = "شیب زیاد نیمکت (بیش از ۴۵ درجه) که فشار را به سرشانه منتقل می‌کند."
        ),
        ExerciseInfo(
            id = "cable_chest_fly",
            nameFa = "کراس‌اور یا قفسه سیم‌کش",
            muscleGroup = MuscleGroup.CHEST,
            secondaryMuscles = "سرشانه قدامی",
            equipment = "دستگاه سیم‌کش",
            difficulty = "مبتدی",
            imageRes = R.drawable.img_exercise_chest_push,
            highlightZone = "chest",
            weightRatioMale = 0.18f,
            weightRatioFemale = 0.10f,
            isCompound = false,
            supportsDumbbellBarbell = false,
            steps = listOf(
                "قرقره‌ها را کمی بالاتر از شانه بگذارید و یک قدم جلوتر بایستید.",
                "آرنج‌ها را کمی خم و ثابت نگه دارید و بالاتنه را کمی متمایل به جلو کنید.",
                "دسته‌ها را با قوس نرم مقابل وسط سینه به هم نزدیک کنید و یک ثانیه مکث کنید.",
                "با کنترل کامل به نقطه شروع برگردید تا کشش کامل ایجاد شود."
            ),
            breathingCue = "هنگام جمع کردن دست‌ها بازدم و هنگام باز کردن دم.",
            commonMistake = "خم و راست کردن آرنج‌ها و تبدیل حرکت به پرس."
        ),
        ExerciseInfo(
            id = "dumbbell_fly",
            nameFa = "قفسه سینه دمبل",
            muscleGroup = MuscleGroup.CHEST,
            secondaryMuscles = "سرشانه قدامی",
            equipment = "دمبل و نیمکت صاف",
            difficulty = "مبتدی",
            imageRes = R.drawable.img_exercise_chest_push,
            highlightZone = "chest",
            weightRatioMale = 0.14f,
            weightRatioFemale = 0.08f,
            isCompound = false,
            steps = listOf(
                "روی نیمکت صاف دراز بکشید و دمبل‌ها را با کف دست‌های روبه‌روی هم بالا نگه دارید.",
                "با خمیدگی ثابت در آرنج، دست‌ها را مانند در آغوش گرفتن یک درخت باز کنید.",
                "تا سطح شانه پایین بروید و سپس با انقباض سینه دست‌ها را بالا برگردانید."
            ),
            breathingCue = "دم هنگام باز شدن دست‌ها و بازدم هنگام جمع کردن.",
            commonMistake = "پایین بردن بیش از حد دمبل‌ها و ایجاد فشار روی مفصل شانه."
        ),
        ExerciseInfo(
            id = "push_up",
            nameFa = "شنا سوئدی استاندارد",
            muscleGroup = MuscleGroup.CHEST,
            secondaryMuscles = "پشت بازو، سرشانه، میان‌تنه",
            equipment = "وزن بدن",
            difficulty = "مبتدی",
            imageRes = R.drawable.img_exercise_chest_push,
            highlightZone = "chest",
            weightRatioMale = 0f,
            weightRatioFemale = 0f,
            isCompound = true,
            supportsBodyweight = true,
            steps = listOf(
                "دست‌ها را کمی بازتر از عرض شانه روی زمین بگذارید و بدن را در یک خط صاف نگه دارید.",
                "عضلات شکم و باسن را منقبض کنید تا گودی کمر ایجاد نشود.",
                "سینه را تا نزدیکی زمین پایین بیاورید و با فشار کف دست به بالا برگردید."
            ),
            breathingCue = "دم در پایین آمدن، بازدم هنگام بالا رفتن.",
            commonMistake = "افتادن لگن به سمت زمین یا بالا بردن بیش از حد باسن."
        ),

        // === BACK ===
        ExerciseInfo(
            id = "barbell_row",
            nameFa = "زیربغل هالتر خم",
            muscleGroup = MuscleGroup.BACK,
            secondaryMuscles = "جلو بازو، فیله کمر، دلتوئید خلفی",
            equipment = "هالتر",
            difficulty = "متوسط",
            imageRes = R.drawable.img_exercise_back_pull,
            highlightZone = "back",
            weightRatioMale = 0.58f,
            weightRatioFemale = 0.34f,
            isCompound = true,
            steps = listOf(
                "پاها را به عرض شانه باز کنید و از لگن به زاویه ۴۵ درجه به جلو خم شوید.",
                "کمر را کاملا صاف و سر را در راستای ستون فقرات نگه دارید.",
                "هالتر را با کشیدن آرنج‌ها به عقب به سمت ناف بکشید و کتف‌ها را منقبض کنید.",
                "با کنترل و بدون تکان دادن بالاتنه به نقطه شروع بازگردانید."
            ),
            breathingCue = "بازدم هنگام کشیدن هالتر به سمت شکم و دم در فاز فرود.",
            commonMistake = "قوز کردن کمر یا استفاده از ضربه زدن بالاتنه برای بالا کشیدن وزنه."
        ),
        ExerciseInfo(
            id = "lat_pulldown",
            nameFa = "لت سیم‌کش دست‌باز",
            muscleGroup = MuscleGroup.BACK,
            secondaryMuscles = "جلو بازو، میان‌پشت",
            equipment = "دستگاه لت سیم‌کش",
            difficulty = "مبتدی",
            imageRes = R.drawable.img_exercise_back_pull,
            highlightZone = "back",
            weightRatioMale = 0.55f,
            weightRatioFemale = 0.35f,
            isCompound = true,
            supportsDumbbellBarbell = false,
            steps = listOf(
                "پد ران را محکم تنظیم کنید و میله را کمی بازتر از عرض شانه بگیرید.",
                "قفسه سینه را بالا بدهید و کمی (حدود ۱۵ درجه) به عقب متمایل شوید.",
                "آرنج‌ها را به سمت پایین و کنار بدن بکشید تا میله به بالای سینه برسد.",
                "مکث کوتاه در پایین داشته باشید و سپس با کنترل اجازه دهید دست‌ها کشیده شوند."
            ),
            breathingCue = "بازدم هنگام کشیدن میله به پایین و دم در برگشت آرام.",
            commonMistake = "کشیدن میله به پشت گردن یا تاب خوردن شدید کمر."
        ),
        ExerciseInfo(
            id = "one_arm_dumbbell_row",
            nameFa = "زیربغل دمبل تک‌خم",
            muscleGroup = MuscleGroup.BACK,
            secondaryMuscles = "جلو بازو، پشت سرشانه",
            equipment = "دمبل و نیمکت",
            difficulty = "مبتدی",
            imageRes = R.drawable.img_exercise_back_pull,
            highlightZone = "back",
            weightRatioMale = 0.28f,
            weightRatioFemale = 0.16f,
            isCompound = true,
            steps = listOf(
                "یک زانو و کف دست هم‌سمت را روی نیمکت تکیه دهید و کمر را صاف کنید.",
                "دمبل را با دست مخالف بردارید و اجازه دهید شانه کمی کشیده شود.",
                "آرنج را نزدیک پهلو به سمت لگن بالا بکشید و یک ثانیه انقباض را نگه دارید."
            ),
            breathingCue = "بازدم در کشش بالا، دم در پایین آمدن.",
            commonMistake = "چرخاندن تنه به طرفین برای بلند کردن دمبل سنگین."
        ),
        ExerciseInfo(
            id = "seated_cable_row",
            nameFa = "قایقی سیم‌کش دست‌جمع",
            muscleGroup = MuscleGroup.BACK,
            secondaryMuscles = "جلو بازو، رومبوئید، ذوزنقه",
            equipment = "دستگاه سیم‌کش قایقی",
            difficulty = "مبتدی",
            imageRes = R.drawable.img_exercise_back_pull,
            highlightZone = "back",
            weightRatioMale = 0.56f,
            weightRatioFemale = 0.34f,
            isCompound = true,
            supportsDumbbellBarbell = false,
            steps = listOf(
                "بنشینید، زانوها را کمی خم نگه دارید و ستون فقرات را کاملا صاف کنید.",
                "دسته V را به سمت بخش پایینی سینه بکشید و کتف‌ها را به هم فشار دهید.",
                "در برگشت تنها شانه‌ها را با کنترل رها کنید تا کشش ملایم در پشت ایجاد شود."
            ),
            breathingCue = "بازدم هنگام کشیدن دسته، دم در بازگشت.",
            commonMistake = "عقب و جلو کردن زیاد کمر هنگام کشش."
        ),
        ExerciseInfo(
            id = "pull_up_bodyweight",
            nameFa = "بارفیکس (یا بارفیکس کمکی)",
            muscleGroup = MuscleGroup.BACK,
            secondaryMuscles = "جلو بازو، میان‌تنه",
            equipment = "میله بارفیکس",
            difficulty = "حرفه‌ای",
            imageRes = R.drawable.img_exercise_back_pull,
            highlightZone = "back",
            weightRatioMale = 0f,
            weightRatioFemale = 0f,
            isCompound = true,
            supportsBodyweight = true,
            steps = listOf(
                "میله را کمی بازتر از عرض شانه بگیرید و شانه‌ها را از گوش‌ها دور نگه دارید.",
                "با تمرکز بر پایین کشیدن آرنج‌ها، سینه را به سمت میله بالا بکشید.",
                "با کنترل کامل پایین بیایید تا آرنج‌ها صاف شوند."
            ),
            breathingCue = "بازدم هنگام بالا رفتن، دم در پایین آمدن.",
            commonMistake = "تکان دادن پاها (کیپ زدن) و نیمه‌کاره پایین آمدن."
        ),

        // === SHOULDERS ===
        ExerciseInfo(
            id = "overhead_dumbbell_press",
            nameFa = "پرس سرشانه دمبل نشسته",
            muscleGroup = MuscleGroup.SHOULDERS,
            secondaryMuscles = "پشت بازو، بالای سینه",
            equipment = "دمبل و نیمکت",
            difficulty = "مبتدی",
            imageRes = R.drawable.img_exercise_chest_push,
            highlightZone = "shoulders",
            weightRatioMale = 0.20f,
            weightRatioFemale = 0.11f,
            isCompound = true,
            steps = listOf(
                "روی نیمکت با تکیه‌گاه عمودی بنشینید و کمر را به پشتی بچسبانید.",
                "دمبل‌ها را کنار گوش و با آرنج کمی جلوتر از خط شانه قرار دهید.",
                "وزنه‌ها را صاف به سمت بالا پرس کنید بدون اینکه آرنج‌ها کاملا قفل شوند."
            ),
            breathingCue = "بازدم در پرس بالا و دم هنگام پایین آوردن.",
            commonMistake = "قوس دادن بیش از حد به کمر برای بلند کردن دمبل سنگین."
        ),
        ExerciseInfo(
            id = "lateral_raise",
            nameFa = "نشر از جانب دمبل",
            muscleGroup = MuscleGroup.SHOULDERS,
            secondaryMuscles = "ذوزنقه بالایی",
            equipment = "دمبل",
            difficulty = "مبتدی",
            imageRes = R.drawable.img_exercise_chest_push,
            highlightZone = "shoulders",
            weightRatioMale = 0.10f,
            weightRatioFemale = 0.06f,
            isCompound = false,
            steps = listOf(
                "بایستید و دمبل‌ها را کنار ران نگه دارید؛ آرنج‌ها اندکی خم باشد.",
                "دست‌ها را کمی مایل به جلو تا موازی شدن با زمین بالا ببرید.",
                "در بالاترین نقطه لحظه‌ای مکث کنید و در ۳ ثانیه آرام پایین بیایید."
            ),
            breathingCue = "بازدم هنگام بالا بردن و دم هنگام فرود.",
            commonMistake = "شانه بالا انداختن و تاب دادن بدن برای کمک گرفتن."
        ),
        ExerciseInfo(
            id = "face_pull",
            nameFa = "فیس‌پول طنابی سیم‌کش",
            muscleGroup = MuscleGroup.SHOULDERS,
            secondaryMuscles = "پشت سرشانه، ذوزنقه میانی",
            equipment = "دستگاه سیم‌کش و طناب",
            difficulty = "مبتدی",
            imageRes = R.drawable.img_exercise_back_pull,
            highlightZone = "shoulders",
            weightRatioMale = 0.22f,
            weightRatioFemale = 0.14f,
            isCompound = false,
            supportsDumbbellBarbell = false,
            steps = listOf(
                "قرقره را هم‌سطح پیشانی تنظیم کنید و طناب را با انگشتان شست رو به عقب بگیرید.",
                "طناب را به سمت صورت بکشید و در انتها آرنج‌ها را باز و دست‌ها را به عقب بچرخانید.",
                "انقباض پشت شانه را ۲ ثانیه نگه دارید و با کنترل برگردید."
            ),
            breathingCue = "بازدم در کشش و دم در بازگشت.",
            commonMistake = "استفاده از وزنه خیلی سنگین که باعث خم شدن کمر می‌شود."
        ),
        ExerciseInfo(
            id = "pike_push_up",
            nameFa = "شنا پایک (سرشانه وزن بدن)",
            muscleGroup = MuscleGroup.SHOULDERS,
            secondaryMuscles = "پشت بازو، میان‌تنه",
            equipment = "وزن بدن",
            difficulty = "متوسط",
            imageRes = R.drawable.img_exercise_chest_push,
            highlightZone = "shoulders",
            weightRatioMale = 0f,
            weightRatioFemale = 0f,
            isCompound = true,
            supportsBodyweight = true,
            steps = listOf(
                "در حالت هشت (باسن بالا) روی دست‌ها و پنجه پا قرار بگیرید.",
                "تاج سر را با خم کردن آرنج‌ها به سمت زمین مقابل دست‌ها پایین بیاورید.",
                "با قدرت سرشانه‌ها به نقطه شروع فشار بیاورید."
            ),
            breathingCue = "دم هنگام پایین رفتن، بازدم در بالا آمدن.",
            commonMistake = "باز کردن آرنج‌ها مستقیم به طرفین."
        ),

        // === ARMS ===
        ExerciseInfo(
            id = "barbell_bicep_curl",
            nameFa = "جلو بازو هالتر ایستاده",
            muscleGroup = MuscleGroup.ARMS,
            secondaryMuscles = "ساعد",
            equipment = "هالتر صاف یا EZ",
            difficulty = "مبتدی",
            imageRes = R.drawable.img_exercise_back_pull,
            highlightZone = "biceps",
            weightRatioMale = 0.32f,
            weightRatioFemale = 0.18f,
            isCompound = false,
            steps = listOf(
                "صاف بایستید، آرنج‌ها را کنار پهلو ثابت نگه دارید و میله را به عرض شانه بگیرید.",
                "میله را بدون جلو رفتن آرنج‌ها تا انقباض کامل جلو بازو بالا بیاورید.",
                "در ۳ ثانیه آرام پایین ببرید تا کشش کامل ایجاد شود."
            ),
            breathingCue = "بازدم هنگام بالا آوردن، دم هنگام پایین بردن.",
            commonMistake = "تاب دادن کمر برای بالا کشیدن هالتر."
        ),
        ExerciseInfo(
            id = "hammer_curl",
            nameFa = "جلو بازو دمبل چکشی",
            muscleGroup = MuscleGroup.ARMS,
            secondaryMuscles = "براکیالیس، ساعد",
            equipment = "دمبل",
            difficulty = "مبتدی",
            imageRes = R.drawable.img_exercise_back_pull,
            highlightZone = "biceps",
            weightRatioMale = 0.16f,
            weightRatioFemale = 0.09f,
            isCompound = false,
            steps = listOf(
                "دمبل‌ها را طوری بگیرید که کف دست‌ها روبه‌روی هم باشند.",
                "آرنج را ثابت نگه دارید و دمبل‌ها را به‌صورت متناوب یا هم‌زمان بالا بیاورید.",
                "با کنترل و بدون شتاب به موقعیت اول بازگردید."
            ),
            breathingCue = "بازدم در انقباض و دم در برگشت.",
            commonMistake = "چرخاندن مچ در میانه حرکت."
        ),
        ExerciseInfo(
            id = "triceps_rope_pushdown",
            nameFa = "پشت بازو سیم‌کش طنابی",
            muscleGroup = MuscleGroup.ARMS,
            secondaryMuscles = "ساعد",
            equipment = "دستگاه سیم‌کش و طناب",
            difficulty = "مبتدی",
            imageRes = R.drawable.img_exercise_chest_push,
            highlightZone = "triceps",
            weightRatioMale = 0.25f,
            weightRatioFemale = 0.14f,
            isCompound = false,
            supportsDumbbellBarbell = false,
            steps = listOf(
                "کمی به جلو متمایل شوید و آرنج‌ها را کنار دنده‌ها قفل کنید.",
                "طناب را به پایین بکشید و در انتها دو سر آن را به طرفین باز کنید.",
                "یک ثانیه فشار کامل پشت بازو را حفظ کنید و آرام بالا بیایید."
            ),
            breathingCue = "بازدم هنگام فشار رو به پایین، دم در برگشت.",
            commonMistake = "حرکت دادن بازوها به جلو و عقب به‌جای ثابت نگه داشتن آرنج."
        ),
        ExerciseInfo(
            id = "overhead_triceps_ext",
            nameFa = "پشت بازو دمبل بالای سر",
            muscleGroup = MuscleGroup.ARMS,
            secondaryMuscles = "سر بلند پشت بازو",
            equipment = "دمبل",
            difficulty = "مبتدی",
            imageRes = R.drawable.img_exercise_chest_push,
            highlightZone = "triceps",
            weightRatioMale = 0.20f,
            weightRatioFemale = 0.11f,
            isCompound = false,
            steps = listOf(
                "دمبل را با هر دو دست پشت سر نگه دارید و آرنج‌ها را نزدیک سر حفظ کنید.",
                "با ثابت نگه داشتن بازو، ساعدها را به سمت بالا صاف کنید.",
                "آرام پشت سر پایین بیاورید تا کشش خوبی در پشت بازو احساس شود."
            ),
            breathingCue = "بازدم هنگام صاف کردن دست‌ها و دم هنگام فرود.",
            commonMistake = "باز شدن بیش از حد آرنج‌ها به طرفین."
        ),
        ExerciseInfo(
            id = "bench_dip",
            nameFa = "دیپ پشت بازو روی نیمکت",
            muscleGroup = MuscleGroup.ARMS,
            secondaryMuscles = "سرشانه جلو، سینه",
            equipment = "وزن بدن و نیمکت",
            difficulty = "مبتدی",
            imageRes = R.drawable.img_exercise_chest_push,
            highlightZone = "triceps",
            weightRatioMale = 0f,
            weightRatioFemale = 0f,
            isCompound = true,
            supportsBodyweight = true,
            steps = listOf(
                "کف دست‌ها را لبه نیمکت قرار دهید و پاها را صاف یا کمی خم جلو بگذارید.",
                "آرنج‌ها را به سمت عقب خم کنید تا زاویه حدود ۹۰ درجه ساخته شود.",
                "با فشار کف دست و انقباض پشت بازو به بالا برگردید."
            ),
            breathingCue = "دم هنگام پایین رفتن، بازدم در بالا آمدن.",
            commonMistake = "دور شدن زیاد باسن از نیمکت یا پایین رفتن بیش از اندازه."
        ),

        // === LEGS & GLUTES ===
        ExerciseInfo(
            id = "barbell_squat",
            nameFa = "اسکوات هالتر",
            muscleGroup = MuscleGroup.LEGS,
            secondaryMuscles = "سرینی، همسترینگ، میان‌تنه",
            equipment = "هالتر و رک اسکوات",
            difficulty = "متوسط",
            imageRes = R.drawable.img_exercise_legs_core,
            highlightZone = "quads",
            weightRatioMale = 0.80f,
            weightRatioFemale = 0.52f,
            isCompound = true,
            steps = listOf(
                "میله را روی عضلات ذوزنقه پشت گردن قرار دهید و پاها را کمی بازتر از شانه بگذارید.",
                "سینه را بالا، شکم را منقبض و پنجه‌ها را اندکی رو به بیرون نگه دارید.",
                "با فرستادن لگن به عقب و پایین بنشینید تا ران حداقل موازی زمین شود.",
                "با فشار از میان کف پاها و پاشنه، با قدرت بایستید."
            ),
            breathingCue = "دم عمیق پیش از پایین رفتن، حبس کوتاه شکم و بازدم در انتهای ایستادن.",
            commonMistake = "جمع شدن زانوها به داخل یا بلند شدن پاشنه از زمین."
        ),
        ExerciseInfo(
            id = "romanian_deadlift",
            nameFa = "ددلیفت رومانیایی",
            muscleGroup = MuscleGroup.LEGS,
            secondaryMuscles = "باسن، فیله کمر، زیربغل",
            equipment = "هالتر یا دمبل",
            difficulty = "متوسط",
            imageRes = R.drawable.img_exercise_legs_core,
            highlightZone = "hamstrings",
            weightRatioMale = 0.72f,
            weightRatioFemale = 0.50f,
            isCompound = true,
            steps = listOf(
                "بایستید و وزنه را نزدیک ران نگه دارید، زانوها اندکی خم باشد.",
                "لگن را به سمت عقب هل دهید و بالاتنه را با کمر کاملا صاف پایین ببرید.",
                "وقتی کشش قوی در پشت پا (همسترینگ) حس شد، با فشار لگن به جلو بلند شوید."
            ),
            breathingCue = "دم هنگام خم شدن به جلو و بازدم هنگام ایستادن.",
            commonMistake = "قوز کردن کمر یا دور شدن میله از بدن."
        ),
        ExerciseInfo(
            id = "hip_thrust",
            nameFa = "هیپ‌تراست (پل باسن وزنه‌دار)",
            muscleGroup = MuscleGroup.LEGS,
            secondaryMuscles = "همسترینگ، چهارسر، شکم",
            equipment = "هالتر/دمبل و نیمکت",
            difficulty = "متوسط",
            imageRes = R.drawable.img_exercise_legs_core,
            highlightZone = "glutes",
            weightRatioMale = 0.70f,
            weightRatioFemale = 0.65f,
            isCompound = true,
            steps = listOf(
                "بخش پایینی کتف‌ها را روی لبه نیمکت بگذارید و هالتر را با پد روی لگن قرار دهید.",
                "پاشنه‌ها را طوری بگذارید که در اوج حرکت ساق پا عمود بر زمین باشد.",
                "لگن را بالا بزنید، چانه را کمی جمع نگه دارید و ۲ ثانیه باسن را منقبض کنید."
            ),
            breathingCue = "بازدم هنگام بالا آوردن لگن و دم در پایین آمدن.",
            commonMistake = "قوس دادن بیش از حد به کمر به‌جای انقباض کامل باسن."
        ),
        ExerciseInfo(
            id = "walking_lunge",
            nameFa = "لانگز دمبل متناوب",
            muscleGroup = MuscleGroup.LEGS,
            secondaryMuscles = "باسن، همسترینگ، تعادل مرکزی",
            equipment = "دمبل یا وزن بدن",
            difficulty = "مبتدی",
            imageRes = R.drawable.img_exercise_legs_core,
            highlightZone = "quads",
            weightRatioMale = 0.16f,
            weightRatioFemale = 0.12f,
            isCompound = true,
            supportsBodyweight = true,
            steps = listOf(
                "یک قدم بلند به جلو بردارید و تنه را صاف نگه دارید.",
                "زانوی عقب را تا نزدیکی زمین پایین بیاورید (هر دو زانو زاویه ۹۰ درجه).",
                "با فشار پاشنه پای جلو به حالت ایستاده برگردید و پا را عوض کنید."
            ),
            breathingCue = "دم هنگام پایین رفتن و بازدم در بالا آمدن.",
            commonMistake = "افتادن زانوی جلو به سمت داخل یا کوبیدن زانوی عقب به زمین."
        ),
        ExerciseInfo(
            id = "leg_press_machine",
            nameFa = "پرس پا دستگاه",
            muscleGroup = MuscleGroup.LEGS,
            secondaryMuscles = "باسن، همسترینگ",
            equipment = "دستگاه پرس پا",
            difficulty = "مبتدی",
            imageRes = R.drawable.img_exercise_legs_core,
            highlightZone = "quads",
            weightRatioMale = 1.25f,
            weightRatioFemale = 0.85f,
            isCompound = true,
            supportsDumbbellBarbell = false,
            steps = listOf(
                "کمر و لگن را کاملا به پشتی دستگاه بچسبانید و پاها را به عرض شانه روی صفحه بگذارید.",
                "وزنه را با کنترل پایین بیاورید تا زانوها حدود ۹۰ درجه خم شوند.",
                "بدون قفل کردن کامل زانوها، صفحه را به بالا فشار دهید."
            ),
            breathingCue = "دم در پایین آمدن و بازدم هنگام فشار به بالا.",
            commonMistake = "جدا شدن پایین کمر از صندلی یا قفل کردن کامل مفصل زانو."
        ),
        ExerciseInfo(
            id = "standing_calf_raise",
            nameFa = "ساق پا ایستاده",
            muscleGroup = MuscleGroup.LEGS,
            secondaryMuscles = "تعادل مچ پا",
            equipment = "دستگاه ساق یا دمبل",
            difficulty = "مبتدی",
            imageRes = R.drawable.img_exercise_legs_core,
            highlightZone = "calves",
            weightRatioMale = 0.50f,
            weightRatioFemale = 0.35f,
            isCompound = false,
            supportsBodyweight = true,
            steps = listOf(
                "سینه پا را روی لبه پله یا سکوی دستگاه قرار دهید.",
                "پاشنه‌ها را تا کشش کامل پایین ببرید و سپس روی پنجه بالا بیایید.",
                "یک ثانیه در اوج مکث کنید تا انقباض کامل ساق پا حس شود."
            ),
            breathingCue = "بازدم در بالا رفتن و دم در پایین آمدن.",
            commonMistake = "اجرای سریع و پرشی بدون مکث در پایین و بالا."
        ),

        // === CORE ===
        ExerciseInfo(
            id = "plank_hold",
            nameFa = "پلانک کلاسیک",
            muscleGroup = MuscleGroup.CORE,
            secondaryMuscles = "سرشانه، باسن، عضلات عمقی شکم",
            equipment = "وزن بدن",
            difficulty = "مبتدی",
            imageRes = R.drawable.img_exercise_legs_core,
            highlightZone = "core",
            weightRatioMale = 0f,
            weightRatioFemale = 0f,
            isCompound = true,
            supportsBodyweight = true,
            steps = listOf(
                "روی ساعدها و پنجه پا قرار بگیرید؛ آرنج‌ها دقیقا زیر سرشانه باشد.",
                "شکم را به داخل بکشید و باسن را منقبض کنید تا بدن خطی صاف بسازد.",
                "نگاه خود را به زمین بدوزید و در تمام مدت نفس آرام و منظم بکشید."
            ),
            breathingCue = "تنفس آرام، عمیق و پیوسته؛ از حبس نفس خودداری کنید.",
            commonMistake = "افتادن کمر به سمت پایین یا بالا بردن بیش از حد باسن."
        ),
        ExerciseInfo(
            id = "hanging_knee_raise",
            nameFa = "زیرشکم خلبانی یا آویزان",
            muscleGroup = MuscleGroup.CORE,
            secondaryMuscles = "عضلات خم‌کننده لگن، ساعد",
            equipment = "بارفیکس یا پایه خلبانی",
            difficulty = "متوسط",
            imageRes = R.drawable.img_exercise_legs_core,
            highlightZone = "core",
            weightRatioMale = 0f,
            weightRatioFemale = 0f,
            isCompound = false,
            supportsBodyweight = true,
            steps = listOf(
                "از میله آویزان شوید یا ساعدها را روی پد دستگاه قرار دهید.",
                "با چرخاندن ملایم لگن به سمت بالا، زانوها را به طرف سینه جمع کنید.",
                "آرام و بدون تاب خوردن بدن به پایین برگردانید."
            ),
            breathingCue = "بازدم هنگام جمع کردن زانوها و دم هنگام برگشت.",
            commonMistake = "استفاده از تاب خوردن برای بالا آوردن پاها."
        ),
        ExerciseInfo(
            id = "cable_crunch",
            nameFa = "کرانچ سیم‌کش زانوزده",
            muscleGroup = MuscleGroup.CORE,
            secondaryMuscles = "مورب شکمی",
            equipment = "دستگاه سیم‌کش و طناب",
            difficulty = "متوسط",
            imageRes = R.drawable.img_exercise_legs_core,
            highlightZone = "core",
            weightRatioMale = 0.35f,
            weightRatioFemale = 0.22f,
            isCompound = false,
            supportsDumbbellBarbell = false,
            steps = listOf(
                "روبه‌روی سیم‌کش بالا زانو بزنید و طناب را دو طرف سر نگه دارید.",
                "با قفل نگه داشتن لگن، ستون فقرات را جمع کنید و آرنج‌ها را به سمت ران بکشید.",
                "در اوج انقباض شکم بازدم کامل انجام دهید و آرام برگردید."
            ),
            breathingCue = "بازدم عمیق در انقباض، دم در بالا آمدن.",
            commonMistake = "نشستن روی پاشنه‌ها به‌جای جمع کردن عضلات شکم."
        )
    )

    fun findById(id: String): ExerciseInfo? = all.firstOrNull { it.id == id }
}
