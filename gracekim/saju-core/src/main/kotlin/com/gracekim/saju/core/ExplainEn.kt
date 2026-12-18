package com.gracekim.saju.core

/** English texts for [Explain]. */
internal object ExplainEn {

    fun stemImage(s: Stem): String = when (s) {
        Stem.GAP -> "a great tree"; Stem.EUL -> "grass and flowers"; Stem.BYEONG -> "the sun"; Stem.JEONG -> "a candle"; Stem.MU -> "a great mountain"
        Stem.GI -> "a field"; Stem.GYEONG -> "rock and iron"; Stem.SIN -> "a jewel"; Stem.IM -> "the ocean"; Stem.GYE -> "rain"
    }

    fun season(b: Branch): String = when (b) {
        Branch.JA -> "midwinter (Dec)"; Branch.CHUK -> "late winter (Jan)"; Branch.IN -> "early spring (Feb)"; Branch.MYO -> "spring (Mar)"
        Branch.JIN -> "late spring (Apr)"; Branch.SA -> "early summer (May)"; Branch.O -> "midsummer (Jun)"; Branch.MI -> "late summer (Jul)"
        Branch.SHIN -> "early autumn (Aug)"; Branch.YU -> "autumn (Sep)"; Branch.SUL -> "late autumn (Oct)"; Branch.HAE -> "early winter (Nov)"
    }

    fun animalPersonality(b: Branch): String = when (b) {
        Branch.JA -> "Clever, quick-witted and hardworking. You have a knack for seizing opportunities."
        Branch.CHUK -> "Sincere and steady. Once you start something, you see it through."
        Branch.IN -> "Brave and confident. You have leadership and a strong sense of justice."
        Branch.MYO -> "Gentle and tasteful. You get along smoothly with people."
        Branch.JIN -> "Big dreams and lots of confidence. Your presence shines anywhere."
        Branch.SA -> "Wise and careful. Calm on the outside but passionate inside."
        Branch.O -> "Lively and free-spirited. Great drive and energy for action."
        Branch.MI -> "Kind and peace-loving. Deeply artistic and considerate."
        Branch.SHIN -> "Witty and versatile. Excellent at solving problems."
        Branch.YU -> "Meticulous and diligent. You manage yourself well and keep your principles."
        Branch.SUL -> "Loyal and honest. You treasure every bond you make."
        Branch.HAE -> "Generous and blessed. Honest and warm-hearted, so people gather around you."
    }

    fun element(e: Element): Explain.ElementInfo = when (e) {
        Element.WOOD -> Explain.ElementInfo("🌳", "Wood", "Growth · Beginnings · Kindness", "An energy that stretches out like spring. It stands for new beginnings, growth and benevolence.")
        Element.FIRE -> Explain.ElementInfo("🔥", "Fire", "Passion · Expression · Brightness", "A hot energy like summer sun. It stands for passion, expression and courtesy.")
        Element.EARTH -> Explain.ElementInfo("⛰️", "Earth", "Stability · Trust · Acceptance", "The energy of the ground that supports everything. It stands for stability, trust and mediation.")
        Element.METAL -> Explain.ElementInfo("💎", "Metal", "Decisiveness · Order · Loyalty", "An energy that hardens like autumn fruit. It stands for decisiveness, principles and order.")
        Element.WATER -> Explain.ElementInfo("💧", "Water", "Wisdom · Rest · Flexibility", "A deep, still energy like winter water. It stands for wisdom, thought and flexibility.")
    }

    fun elementStatus(count: Int): String = when {
        count == 0 -> "None"
        count == 1 -> "A little low"
        count == 2 -> "Balanced"
        count == 3 -> "Plenty"
        else -> "Very strong"
    }

    fun pillarRole(index: Int): Explain.PillarRole = when (index) {
        0 -> Explain.PillarRole("Hour", "Children · Later life", "The pillar of your birth hour · the fruit. Shows children, later life (60+) and how things finish.")
        1 -> Explain.PillarRole("Day", "Self · Spouse", "The pillar of your birth day · the flower. Shows you, your spouse and middle age (40–60).")
        2 -> Explain.PillarRole("Month", "Parents · Society", "The pillar of your birth month · the stem. Shows parents and siblings, social life and young adulthood (20–40).")
        else -> Explain.PillarRole("Year", "Ancestors · Childhood", "The pillar of your birth year · the root. Shows ancestors, family background and childhood (to 20).")
    }

    fun tenGodShort(g: TenGod): String = when (g) {
        TenGod.BIGYEON -> "friends · peers"
        TenGod.GEOPJAE -> "competition · winning"
        TenGod.SIKSIN -> "talent · ease"
        TenGod.SANGGWAN -> "flair · eloquence"
        TenGod.PYEONJAE -> "big money · business"
        TenGod.JEONGJAE -> "salary · savings"
        TenGod.PYEONGWAN -> "challenge · duty"
        TenGod.JEONGGWAN -> "honor · career"
        TenGod.PYEONIN -> "intuition · skills"
        TenGod.JEONGIN -> "learning · help"
    }

    fun tenGodExplain(g: TenGod): String = when (g) {
        TenGod.BIGYEON -> "Energy exactly like yours. It means independence, friends and siblings, and strength in togetherness."
        TenGod.GEOPJAE -> "Energy like yours but competing. It means the drive to win, momentum, and spending or rivalry."
        TenGod.SIKSIN -> "Energy you produce. It means talent, good food and peace of mind."
        TenGod.SANGGWAN -> "Energy you express outward. It means creativity, eloquence and individuality."
        TenGod.PYEONJAE -> "Big wealth you handle. It means business sense, big money and wide activity."
        TenGod.JEONGJAE -> "Stable wealth you handle. It means steady income, diligence and thrift."
        TenGod.PYEONGWAN -> "Energy that toughens you. It means responsibility, charisma, challenge and pressure."
        TenGod.JEONGGWAN -> "Energy that guides you rightly. It means career, honor, rules and trust."
        TenGod.PYEONIN -> "Special energy that helps you. It means intuition, expert skills and original ideas."
        TenGod.JEONGIN -> "Warm energy that helps you. It means learning, certificates, motherly support and luck with documents."
    }

    fun persona(s: Stem): Explain.Persona = when (s) {
        Stem.GAP -> Explain.Persona(
            listOf("Leadership", "Honesty", "Drive"),
            "You love steadily and protect one person for a long time. Pride makes it hard to give in first, so don't hold back on showing your feelings.",
            "Work that draws the big picture and leads people suits you: management, planning, education, public service, architecture.",
            "Once you set a goal, you save steadily. Just watch big spending done to keep up appearances.",
            "Your shoulders and neck stiffen easily and fatigue builds up. Stretch and rest well.",
        )
        Stem.EUL -> Explain.Persona(
            listOf("Flexibility", "Friendliness", "Resilience"),
            "You love kindly and attentively. Don't wear yourself out adapting to your partner—be sure to share your own feelings.",
            "Work that uses people skills and taste suits you: design, counseling, service, education, marketing.",
            "You spend thriftily and realistically, with a knack for growing small sums.",
            "Stress shows up in your body easily. Take light walks and keep regular sleep.",
        )
        Stem.BYEONG -> Explain.Persona(
            listOf("Passion", "Brightness", "Expression"),
            "You fall hard at first sight. Show steady interest so no one mistakes you for having cooled off.",
            "Work where you shine in front of people suits you: broadcasting, sales, lecturing, PR, performing.",
            "You think big—you earn well and spend well. Cut impulse buys and savings pile up fast.",
            "You run hot and can tire easily. Drink water often and get enough sleep.",
        )
        Stem.JEONG -> Explain.Persona(
            listOf("Sensitivity", "Consideration", "Focus"),
            "Your love burns quietly and long. Don't let hurt feelings pile up—express them as they come.",
            "Work that digs deep into one field suits you: research, art, caregiving, writing, technical expertise.",
            "You spend and save with a plan. Set limits so helping others doesn't drain your wallet.",
            "When tense, you may sleep poorly. Build a calming evening routine.",
        )
        Stem.MU -> Explain.Persona(
            listOf("Trust", "Acceptance", "Stability"),
            "Your love is like a sturdy fence. You may seem blunt, so put your feelings into words.",
            "Work where trust and consistency matter suits you: real estate, finance, administration, management and mediation.",
            "You're a steady saver who loves stability. You don't need to hesitate so much before a good opportunity.",
            "Watch your digestion and weight, and move your body regularly.",
        )
        Stem.GI -> Explain.Persona(
            listOf("Attention to detail", "Practicality", "Care"),
            "You love attentively and deepen slowly. Offer trust before doubt.",
            "Work that nurtures, cares and manages suits you: accounting, education, cooking, administration, social welfare.",
            "You're a thrifty household manager. A budget and saving habit build your wealth step by step.",
            "Overthinking upsets your stomach. Regular meals are the best medicine.",
        )
        Stem.GYEONG -> Explain.Persona(
            listOf("Decisiveness", "Loyalty", "Action"),
            "Once you decide, your love is certain. Express yourself gently so blunt words don't hurt.",
            "Work that needs decisions and action suits you: police or military, law, engineering, sports, technology and manufacturing.",
            "You invest boldly. Spread your investments and keep your principles to make your wealth solid.",
            "Watch your lungs and dry skin; sweaty workouts suit you well.",
        )
        Stem.SIN -> Explain.Persona(
            listOf("Refinement", "Principles", "Perfectionism"),
            "You have clear tastes in love. You'll be happier with someone comfortable than someone perfect.",
            "Work that needs precision suits you: design, fashion and beauty, finance, analysis, quality control.",
            "You spend on things of value. Set a budget so pretty things don't take it all.",
            "Your skin and breathing are sensitive. Moisturize and keep indoor air clean.",
        )
        Stem.IM -> Explain.Persona(
            listOf("Wisdom", "Ambition", "Freedom"),
            "You love with a wide, embracing heart. Give your partner as much time as the freedom you want.",
            "Work that moves widely and reads the flow suits you: trade, travel, IT, planning, distribution, research.",
            "You earn by seeing the big picture. Money goes out as easily as it comes, so set up automatic savings.",
            "Keep your body warm and cut back on drinking and overloaded schedules.",
        )
        Stem.GYE -> Explain.Persona(
            listOf("Intuition", "Empathy", "Brilliance"),
            "You love by understanding deeply without words. Don't hide your heart—share it honestly.",
            "Work that uses feeling and intuition suits you: counseling, psychology, art, research, planning.",
            "You have a talent for earning with ideas. Just watch mood-driven spending.",
            "You may swell and get cold easily. Enjoy warm tea and plenty of rest.",
        )
    }

    fun daeunMeaning(g: TenGod): String = when (g) {
        TenGod.BIGYEON -> "A decade of standing on your own. Independence, startups and teamwork gain strength."
        TenGod.GEOPJAE -> "A decade of growing through competition. Challenges are good, but be careful with money and partnerships."
        TenGod.SIKSIN -> "A decade when talent blossoms. Enjoy what you love, with ease and good fortune in food and comfort."
        TenGod.SANGGWAN -> "A decade when individuality shines. New attempts pay off, but minding your words is a must."
        TenGod.PYEONJAE -> "A decade when your stage widens. Many business and investment chances, but be careful when betting big."
        TenGod.JEONGJAE -> "A decade of building step by step. Diligence returns as stable wealth and a happy home."
        TenGod.PYEONGWAN -> "A decade of being tested. Responsibility and pressure are heavy, but overcoming them takes you up a level."
        TenGod.JEONGGWAN -> "A decade of recognition. Good for settling into society through career, honor and marriage."
        TenGod.PYEONIN -> "A decade of depth. Good for study, expert skills and self-discovery; you'll need time alone."
        TenGod.JEONGIN -> "A decade of support. Good luck in learning, qualifications and documents, with helpful mentors."
    }

    fun charDetail(chart: SajuChart, col: Int, isStem: Boolean, pillar: Pillar): Explain.CharDetail {
        val role = pillarRole(col)
        val dm = chart.dayMaster
        return if (isStem) {
            val s = pillar.stem
            val el = element(s.element)
            val lines = mutableListOf(
                "${Explain.stemEmoji(s)} A Heavenly Stem (top character) representing ${stemImage(s)}.",
                "Element: ${el.emoji} ${s.element.english} (${s.element.hanja}) · ${if (s.isYang) "Yang (陽) — energy that reaches outward" else "Yin (陰) — energy that gathers inward"}",
            )
            if (col == 1) {
                lines += "⭐ This character is \"you\" (your Day Master). Every reading centers on it."
            } else {
                val g = TenGod.of(dm, s)
                lines += "Relation to you: ${g.english} (${tenGodShort(g)}) — ${tenGodExplain(g)}"
            }
            lines += "Position: ${role.meaning}"
            Explain.CharDetail("${s.hanja} ${s.label} · top of ${role.name} pillar", lines)
        } else {
            val b = pillar.branch
            val el = element(b.element)
            val g = TenGod.of(dm, b)
            Explain.CharDetail(
                "${b.hanja} ${b.animalEn} (${b.element.english}) · bottom of ${role.name} pillar",
                listOf(
                    "${Explain.animalEmoji(b)} An Earthly Branch (bottom character) representing the ${b.animalEn}. Its season is ${season(b)} and its hours are ${b.hourRange}.",
                    "Element: ${el.emoji} ${b.element.english} (${b.element.hanja})",
                    "Relation to you: ${g.english} (${tenGodShort(g)}) — ${tenGodExplain(g)}",
                    "Position: ${role.meaning}",
                ),
            )
        }
    }

    fun strengthFriendly(chart: SajuChart): String =
        if (chart.isStrong) "Strong on your own (Strong chart)" else "Grows with others (Gentle chart)"

    val glossary: List<Pair<String, String>> = listOf(
        "Saju (Four Pillars)" to "Korean fortune reading that turns your birth year, month, day and hour into four pillars, each with two characters—eight characters in all (palja).",
        "Heavenly Stems (top)" to "The top character of each pillar. There are 10, from Gap to Gye, showing heavenly energy and how you appear outwardly.",
        "Earthly Branches (bottom)" to "The bottom character of each pillar. There are 12, matching the zodiac animals, seasons, hours and earthly energy.",
        "Day Master" to "The top character of your birth-day pillar. It represents \"you\" and is the center of every reading.",
        "Five Elements" to "The five energies that make up the world: Wood, Fire, Earth, Metal and Water.",
        "Generating · Controlling" to "Generating cycles help each other (Wood → Fire → Earth → Metal → Water → Wood); controlling cycles hold each other back.",
        "Ten Gods" to "Ten kinds of relationship between you (Day Master) and the other characters. Used to read personality, money, career and relationships.",
        "Strong · Gentle" to "With lots of energy helping you, your chart is Strong (powerful on your own); with less, it is Gentle (grows with others).",
        "Daeun (10-Year Luck)" to "The big flow of fortune that changes every 10 years. Think of them as the seasons of your life.",
        "Yearly · Daily Luck" to "Yearly luck is the fortune of each year; daily luck is the energy of each day. Today's fortune comes from daily luck.",
    )
}
