package com.example.model

enum class AsaClass(val code: String, val description: String) {
    I("I", "Здоровый"),
    II("II", "Лёгкое системное заболевание"),
    III("III", "Тяжёлое системное заболевание"),
    IV("IV", "Тяжёлое заболевание, угрожающее жизни"),
    V("V", "Умирающий пациент"),
    VI("VI", "Смерть мозга (донор)")
}

enum class LeeFactor(val title: String, val points: Int = 1) {
    HIGH_RISK_SURGERY("Высокорисковая операция (аорта, крупные сосуды, торакотомия, большая абдоминальная)"),
    ISCHEMIC_HEART_DISEASE("ИБС в анамнезе (ИМ, стенокардия, положительный стресс-тест, нитраты, Q на ЭКГ)"),
    CHF("ХСН в анамнезе (отёк лёгких, ночная одышка, S3, усиленный лёгочный рисунок)"),
    CEREBROVASCULAR("Цереброваскулярная болезнь (ОНМК / ТИА)"),
    INSULIN_DIABETES("Сахарный диабет на инсулине"),
    HIGH_CREATININE("Креатинин > 177 мкмоль/л (> 2,0 мг/дл)")
}

enum class CapriniAgeGroup(val label: String, val points: Int) {
    AGE_41_60("Возраст 41–60 лет", 1),
    AGE_61_74("Возраст 61–74 лет", 2),
    AGE_75_PLUS("Возраст ≥ 75 лет", 3)
}

enum class CapriniFactor(val title: String, val points: Int) {
    BMI_OVER_25("ИМТ > 25 кг/м²", 1),
    MAJOR_OPEN_SURGERY("Большая открытая операция (> 45 мин)", 2),
    LAPAROSCOPIC_SURGERY("Лапароскопическая операция (> 45 мин)", 2),
    MALIGNANCY("Онкология", 2),
    BED_REST("Постельный режим > 3 сут", 2),
    HISTORY_VTE("ВТЭО в анамнезе", 3),
    FAMILY_HISTORY_VTE("Семейный анамнез ВТЭО", 3),
    THROMBOPHILIA("Тромбофилия (Лейден, протромбин, АФС и др.)", 3),
    MAJOR_JOINT_OR_FRACTURE("Замена крупного сустава / перелом бедра/таза", 5)
}

enum class MallampatiClass(val code: String, val description: String) {
    I("I", "Видны мягкое нёбо, язычок, зев, миндалины"),
    II("II", "Видны мягкое нёбо, язычок, зев"),
    III("III", "Видно только мягкое нёбо"),
    IV("IV", "Видно только твёрдое нёбо")
}

enum class AntithromboticGroup(val title: String) {
    ANTIPLATELET("Антиагреганты"),
    ANTICOAGULANT("Антикоагулянты")
}

enum class AntithromboticDrug(
    val title: String,
    val group: AntithromboticGroup,
    val tacticsOptions: List<String>,
    val standardDoses: List<String>,
    val standardIndications: List<String>,
    val requiresInr: Boolean = false,
    val hasRenalNote: Boolean = false,
    val clinicalNote: String? = null
) {
    // Антиагреганты
    ASA(
        title = "АСК (Аспирин Кардио)",
        group = AntithromboticGroup.ANTIPLATELET,
        tacticsOptions = listOf("Продолжить", "Отмена"),
        standardDoses = listOf("75 мг", "100 мг", "150 мг", "300 мг"),
        standardIndications = listOf(
            "ИБС / стенокардия",
            "Постинфарктный кардиосклероз",
            "Стентирование КА / АКШ",
            "ОНМК / ТИА в анамнезе",
            "Атеросклероз артерий н/к"
        )
    ),
    CLOPIDOGREL(
        title = "Клопидогрел (Плавикс)",
        group = AntithromboticGroup.ANTIPLATELET,
        tacticsOptions = listOf("Отмена за 5 сут"),
        standardDoses = listOf("75 мг", "150 мг", "300 мг", "600 мг"),
        standardIndications = listOf(
            "ОКС / инфаркт миокарда",
            "ЧКВ / стентирование КА",
            "ДАТТ после стентирования",
            "ОНМК / ТИА в анамнезе",
            "Атеросклероз артерий н/к"
        )
    ),
    TICAGRELOR(
        title = "Тикагрелор (Брилинта)",
        group = AntithromboticGroup.ANTIPLATELET,
        tacticsOptions = listOf("Отмена за 5 сут"),
        standardDoses = listOf("60 мг 2 р/сут", "90 мг 2 р/сут", "180 мг (нагр.)"),
        standardIndications = listOf(
            "ОКС / инфаркт миокарда",
            "ЧКВ / стентирование КА",
            "ДАТТ (до 12 мес)"
        )
    ),
    PRASUGREL(
        title = "Прасугрел (Эффиент)",
        group = AntithromboticGroup.ANTIPLATELET,
        tacticsOptions = listOf("Отмена за 7 сут"),
        standardDoses = listOf("5 мг", "10 мг", "60 мг (нагр.)"),
        standardIndications = listOf(
            "ОКС (ЧКВ / стентирование КА)",
            "Инфаркт миокарда с подъёмом ST"
        )
    ),

    // Антикоагулянты
    WARFARIN(
        title = "Варфарин (Варфарин Никомед)",
        group = AntithromboticGroup.ANTICOAGULANT,
        tacticsOptions = listOf("Отмена за 5 сут + мост"),
        standardDoses = listOf("2,5 мг", "3,75 мг", "5 мг", "7,5 мг", "10 мг"),
        standardIndications = listOf(
            "Фибрилляция предсердий",
            "Механический протез клапана",
            "ТГВ / ТЭЛА",
            "Тромбофилия / АФС",
            "Тромб в полости ЛЖ"
        ),
        requiresInr = true,
        clinicalNote = "Отмена за 5 сут, назначить мост-терапию (антикоагулянты 1,5 мг/кг 1 раз/сут) — начинать на 3-й день прекращения приёма. Контроль МНО вечером накануне операции и утром в день операции (утром операции МНО должно быть < 1,5)."
    ),
    DABIGATRAN(
        title = "Дабигатран (Прадакса)",
        group = AntithromboticGroup.ANTICOAGULANT,
        tacticsOptions = listOf("Отмена за 24–96 ч*"),
        standardDoses = listOf("75 мг 2 р/сут", "110 мг 2 р/сут", "150 мг 2 р/сут", "220 мг 1 р/сут"),
        standardIndications = listOf(
            "Фибрилляция предсердий",
            "ТГВ / ТЭЛА (лечение)",
            "Профилактика ВТЭО после ортопедии"
        ),
        hasRenalNote = true
    ),
    RIVAROXABAN(
        title = "Ривароксабан (Ксарелто)",
        group = AntithromboticGroup.ANTICOAGULANT,
        tacticsOptions = listOf("Отмена за 24–72 ч*", "Лечебная доза (15–20 мг) + мост Клексаном"),
        standardDoses = listOf("2,5 мг 2 р/сут", "10 мг 1 р/сут", "15 мг 1 р/сут", "20 мг 1 р/сут", "15 мг 2 р/сут"),
        standardIndications = listOf(
            "Фибрилляция предсердий",
            "ТГВ / ТЭЛА (лечение и профилактика)",
            "ИБС / ЗПА (2,5 мг + АСК)",
            "Профилактика ВТЭО после эндопротезирования"
        ),
        hasRenalNote = true,
        clinicalNote = "В лечебной дозе (15–20 мг 1 раз/сут) — мост-терапия Клексаном в лечебной дозе. Начало антикоагулянтов через 24 ч после операции."
    ),
    APIXABAN(
        title = "Апиксабан (Эликвис)",
        group = AntithromboticGroup.ANTICOAGULANT,
        tacticsOptions = listOf("Отмена за 3 дня (> 2,5 мг)", "Операция через 48 ч (2,5 мг)"),
        standardDoses = listOf("2,5 мг 2 р/сут", "5 мг 2 р/сут", "10 мг 2 р/сут"),
        standardIndications = listOf(
            "Фибрилляция предсердий",
            "ТГВ / ТЭЛА (лечение и профилактика)",
            "Профилактика ВТЭО после эндопротезирования"
        ),
        hasRenalNote = true,
        clinicalNote = "Доза > 2,5 мг: отмена за 3 дня, возобновление через 24 ч после удаления эпидурального катетера. Доза 2,5 мг: операция через 48 ч после последнего приёма. Мост-терапия не нужна."
    ),
    LMWH_PROPHYLAXIS(
        title = "НМГ, профилактика (Клексан)",
        group = AntithromboticGroup.ANTICOAGULANT,
        tacticsOptions = listOf("Отмена за 12 ч"),
        standardDoses = listOf("20 мг (0,2 мл)", "40 мг (0,4 мл)", "60 мг (0,6 мл)"),
        standardIndications = listOf(
            "Профилактика ВТЭО (высокий риск)",
            "Послеоперационная профилактика ВТЭО",
            "Иммобилизация / постельный режим"
        )
    ),
    LMWH_THERAPY(
        title = "НМГ, терапия (Клексан)",
        group = AntithromboticGroup.ANTICOAGULANT,
        tacticsOptions = listOf("Отмена за 24 ч"),
        standardDoses = listOf("1 мг/кг 2 р/сут", "1,5 мг/кг 1 р/сут", "60 мг 2 р/сут", "80 мг 2 р/сут", "100 мг 2 р/сут"),
        standardIndications = listOf(
            "ТГВ / ТЭЛА",
            "Мост-терапия (отмена АВК/ПОАК)",
            "ОКС / нестабильная стенокардия"
        )
    ),
    UFH(
        title = "НФГ (Гепарин)",
        group = AntithromboticGroup.ANTICOAGULANT,
        tacticsOptions = listOf("Отмена за 4–6 ч"),
        standardDoses = listOf("5000 ЕД п/к 2 р/сут", "5000 ЕД п/к 3 р/сут", "Инфузия в/в"),
        standardIndications = listOf(
            "ОКС / ТЭЛА (острый период)",
            "Мост-терапия в стационаре",
            "Гемодиализ / тяжёлая ХБП",
            "Профилактика ВТЭО"
        )
    ),
    FONDAPARINUX(
        title = "Фондапаринукс (Арикстра)",
        group = AntithromboticGroup.ANTICOAGULANT,
        tacticsOptions = listOf("Отмена за 36–72 ч"),
        standardDoses = listOf("2,5 мг 1 р/сут", "5 мг 1 р/сут", "7,5 мг 1 р/сут", "10 мг 1 р/сут"),
        standardIndications = listOf(
            "Профилактика ВТЭО",
            "ТГВ / ТЭЛА",
            "ОКС",
            "ГИТ в анамнезе"
        )
    )
}

data class DrugEntryState(
    val isSelected: Boolean = false,
    val dose: String = "",
    val lastIntake: String = "",
    val inr: String = "",
    val indication: String = "",
    val selectedTactic: String = ""
)

enum class RiskLevel { LOW, MODERATE, HIGH, VERY_HIGH }

data class RiskInterpretation(val label: String, val level: RiskLevel)

data class RiskAssessmentState(
    val selectedAsa: AsaClass? = null,
    val selectedLeeFactors: Set<LeeFactor> = emptySet(),
    val selectedCapriniAge: CapriniAgeGroup? = null,
    val selectedCapriniFactors: Set<CapriniFactor> = emptySet(),
    val selectedMallampati: MallampatiClass? = null,
    val drugEntries: Map<AntithromboticDrug, DrugEntryState> =
        AntithromboticDrug.entries.associateWith { DrugEntryState() }
) {
    val leeScore: Int
        get() = selectedLeeFactors.sumOf { it.points }

    val leeInterpretation: RiskInterpretation
        get() = when (leeScore) {
            0 -> RiskInterpretation("Очень низкий риск", RiskLevel.LOW)
            1 -> RiskInterpretation("Низкий риск", RiskLevel.LOW)
            2 -> RiskInterpretation("Умеренный риск", RiskLevel.MODERATE)
            else -> RiskInterpretation("Высокий риск", RiskLevel.HIGH)
        }

    val capriniScore: Int
        get() = (selectedCapriniAge?.points ?: 0) + selectedCapriniFactors.sumOf { it.points }

    val capriniInterpretation: RiskInterpretation
        get() = when {
            capriniScore <= 2 -> RiskInterpretation("Низкий риск", RiskLevel.LOW)
            capriniScore <= 4 -> RiskInterpretation("Умеренный риск", RiskLevel.MODERATE)
            capriniScore <= 6 -> RiskInterpretation("Высокий риск", RiskLevel.HIGH)
            else -> RiskInterpretation("Очень высокий риск", RiskLevel.VERY_HIGH)
        }

    val selectedDrugsCount: Int
        get() = drugEntries.values.count { it.isSelected }
}

fun pluralizePoints(points: Int): String {
    val mod100 = points % 100
    val mod10 = points % 10
    val word = when {
        mod100 in 11..14 -> "баллов"
        mod10 == 1 -> "балл"
        mod10 in 2..4 -> "балла"
        else -> "баллов"
    }
    return "$points $word"
}
