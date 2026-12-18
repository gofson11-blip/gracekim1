package com.gracekim.saju.core

/** English readings for [Interpretation]. */
internal object InterpretationEn {

    fun dayMaster(stem: Stem): Interpretation.DayMasterReading = when (stem) {
        Stem.GAP -> Interpretation.DayMasterReading(
            "Yang Wood (甲) · The Tall, Straight Tree",
            "Like a great tree growing straight toward the sky, you have clear goals and strong drive. Your sense of justice and natural leadership suit roles where you guide others.",
            "Pioneering spirit, responsibility, steady growth, honesty",
            "You can be stubborn and find it hard to bend, which may cause friction. Sometimes the wise move is to bow a little.",
        )
        Stem.EUL -> Interpretation.DayMasterReading(
            "Yin Wood (乙) · The Flexible Vine",
            "Like grass that bends in the wind but never breaks, you are flexible and highly adaptable. Gentle and sociable, you get along easily with people.",
            "Resilience, patience, sociability, practical sense",
            "You can be swayed by what others think and tend to worry. Setting your own standards will make you stronger.",
        )
        Stem.BYEONG -> Interpretation.DayMasterReading(
            "Yang Fire (丙) · The Shining Sun",
            "Bright, passionate and open like the sun. You stand out wherever you go and light up the room.",
            "Initiative, expressiveness, optimism, generosity",
            "You may heat up quickly and cool down just as fast. Focus on finishing what you start.",
        )
        Stem.JEONG -> Interpretation.DayMasterReading(
            "Yin Fire (丁) · The Candle in the Dark",
            "Warm, delicate and deep like candlelight. You have the focus to master one field and a big heart for others.",
            "Sensitivity, devotion, artistic taste, insight",
            "Holding feelings inside can make you tense. Practicing open expression will help.",
        )
        Stem.MU -> Interpretation.DayMasterReading(
            "Yang Earth (戊) · The Great Mountain",
            "Solid and dependable like a great mountain. You are hard to shake and have room in your heart for many people.",
            "Trustworthiness, stability, tolerance, mediation",
            "You may be slow to change and keep your feelings hidden, which can seem distant.",
        )
        Stem.GI -> Interpretation.DayMasterReading(
            "Yin Earth (己) · The Fertile Field",
            "Like rich farmland, you are practical, careful and good at nurturing others. You excel at realistic planning and management.",
            "Practicality, attention to detail, self-discipline, teaching and caring",
            "Overthinking may lead you to delay decisions or become doubtful.",
        )
        Stem.GYEONG -> Interpretation.DayMasterReading(
            "Yang Metal (庚) · The Solid Rock and Iron",
            "Decisive and loyal like steel. You step forward without hesitation for what you believe is right.",
            "Decisiveness, loyalty, execution, toughness",
            "Your words and actions can come across as rough. Adding a gentle touch builds even more trust.",
        )
        Stem.SIN -> Interpretation.DayMasterReading(
            "Yin Metal (辛) · The Shining Jewel",
            "Like a polished gem, you are neat, proud and have a fine sense of beauty. You value quality and completeness.",
            "Refinement, principles, aesthetic sense, analysis",
            "You can be sensitive and easily hurt. Letting go of perfectionism a little brings peace.",
        )
        Stem.IM -> Interpretation.DayMasterReading(
            "Yang Water (壬) · The Wide Ocean and Great River",
            "Like vast water, you have big ambitions, wisdom and a talent for reading the flow. You love freedom and move in wide circles.",
            "Wisdom, open-mindedness, planning, adaptability",
            "A broad mind can become scattered or change direction too often.",
        )
        Stem.GYE -> Interpretation.DayMasterReading(
            "Yin Water (癸) · The Gentle Rain and Dew",
            "Like rain that nourishes everything, you are quiet but deeply influential. You have strong intuition, imagination and care for others.",
            "Intuition, intelligence, patience, empathy",
            "You often hide your feelings and worry alone. Sharing with someone you trust helps.",
        )
    }

    fun tenGodMeaning(god: TenGod): String = when (god) {
        TenGod.BIGYEON -> "Energy like your own. Independence, peers, siblings, competition"
        TenGod.GEOPJAE -> "Energy similar to yours but different. Drive to win, momentum, competing for money"
        TenGod.SIKSIN -> "Energy you create. Expression, talent, ease, good food and comfort"
        TenGod.SANGGWAN -> "Strong energy you create. Creativity, eloquence, a rebellious streak"
        TenGod.PYEONJAE -> "Big wealth you manage. Business sense, activity, flowing money"
        TenGod.JEONGJAE -> "Stable wealth you manage. Diligence, careful management, steady income"
        TenGod.PYEONGWAN -> "Strong energy that controls you. Charisma, responsibility, pressure and challenge"
        TenGod.JEONGGWAN -> "Proper energy that guides you. Honor, career, rules, trust"
        TenGod.PYEONIN -> "Unusual energy that supports you. Intuition, expert skills, original ideas"
        TenGod.JEONGIN -> "Proper energy that supports you. Learning, qualifications, mother, sponsorship"
    }

    fun yearlyFortune(god: TenGod): String = when (god) {
        TenGod.BIGYEON -> "A year when your convictions grow clearer and the urge for independence gets stronger. Teamwork is good, but be careful with lending money or co-signing."
        TenGod.GEOPJAE -> "A year of fierce competition and rising expenses. Focus on building your skills rather than risky investments."
        TenGod.SIKSIN -> "A year to show your talents freely and enjoy more ease in daily life. Great for new hobbies, creative work and health care."
        TenGod.SANGGWAN -> "A year when your ideas and expression shine. Avoid careless words and friction with superiors to reap bigger rewards."
        TenGod.PYEONJAE -> "A year of wider activity and big money moving in and out. Opportunities are plenty, but planned money management is key."
        TenGod.JEONGJAE -> "A year of stable rewards for honest effort. Good for saving and strengthening your foundations."
        TenGod.PYEONGWAN -> "Responsibilities and pressure grow, but so do you. Take care of your health and stress."
        TenGod.JEONGGWAN -> "A year of recognition and honor. Promotions, new jobs and contracts flow well."
        TenGod.PYEONIN -> "A year overflowing with intuition and ideas. Great for study, certifications and research, though you may overthink."
        TenGod.JEONGIN -> "Helpful people appear and learning goes well. Luck with documents, contracts and exams."
    }

    fun elementAdvice(element: Element): String = when (element) {
        Element.WOOD -> "Your Wood (木) energy is low. Boost growth and planning: green colors, the east, morning walks, growing plants and learning something new help."
        Element.FIRE -> "Your Fire (火) energy is low. Boost passion and expression: red colors, the south, sunshine, exercise and time with people help."
        Element.EARTH -> "Your Earth (土) energy is low. Boost stability and trust: yellow and brown, a regular routine, hiking and steady habits help."
        Element.METAL -> "Your Metal (金) energy is low. Boost decisiveness and order: white and gold, the west, tidying up and setting principles help."
        Element.WATER -> "Your Water (水) energy is low. Boost wisdom and rest: black and navy, the north, enough sleep, reading and meditation help."
    }

    fun elementExcess(element: Element): String = when (element) {
        Element.WOOD -> "Your Wood (木) energy is strong. Great drive, but you may grow stubborn, so stay flexible."
        Element.FIRE -> "Your Fire (火) energy is strong. Full of passion, but watch out for haste and mood swings."
        Element.EARTH -> "Your Earth (土) energy is strong. Dependable, but you may resist change, so try something new."
        Element.METAL -> "Your Metal (金) energy is strong. Decisive, but beware of sharp words and coldness."
        Element.WATER -> "Your Water (水) energy is strong. Wise, but worries and thoughts may pile up, so practice taking action."
    }

    fun strength(chart: SajuChart): String = if (chart.isStrong) {
        "Your chart leans Strong (身强). Your own energy is powerful, so you tend to lead. Channel it outward through your talents (Talent/Rebel) and into money and work (Wealth/Authority)."
    } else {
        "Your chart leans Gentle (身弱). You are sensitive and harmonize well with others. You grow stronger with learning and support (Support/Intuition) and good companions (Friend/Rival)."
    }

    fun overallSummary(chart: SajuChart): String {
        val counts = chart.elementCounts
        val maxCount = counts.values.max()
        val most = counts.filter { it.value == maxCount }.keys
        val mostText = most.joinToString(" · ") { "${it.english} (${it.hanja})" }
        val missing = counts.filter { it.value == 0 }.keys
        val dm = chart.dayMaster
        return buildString {
            append("Your Day Master is ${dm.label} (${dm.hanja}), ")
            append(if (dm.isYang) "a person of Yang (陽) " else "a person of Yin (陰) ")
            append("${dm.element.english} (${dm.element.hanja}) energy. ")
            append(
                if (most.size == 1) "The most common element in your chart is $mostText"
                else "The most common elements in your chart are $mostText (tied at ${most.size})"
            )
            if (missing.isEmpty()) append(", and all five elements are present.")
            else append(", while ${missing.joinToString(" · ") { "${it.english} (${it.hanja})" }} is missing.")
        }
    }
}
