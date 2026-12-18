package com.gracekim.saju.core

/** English version of [Compatibility] and [CompatibilityDetail]. */
internal object CompatibilityEn {

    private fun els(list: Collection<Element>) = list.joinToString(" · ") { it.english + " (" + it.hanja + ")" }

    fun analyze(a: SajuChart, b: SajuChart): CompatibilityResult {
        val points = mutableListOf<CompatibilityPoint>()
        val nameA = a.input.name.ifBlank { "You" }
        val nameB = b.input.name.ifBlank { "Your partner" }
        var score = 60

        val sa = a.dayMaster
        val sb = b.dayMaster
        when {
            Relations.isStemCombination(sa, sb) -> {
                score += 15
                points += CompatibilityPoint(true, "Day Masters combine (${sa.hanja}${sb.hanja}合)",
                    "Your core natures pull toward each other. From the very first meeting, you feel at ease and grow close naturally.")
            }
            sa.element.generates == sb.element || sb.element.generates == sa.element -> {
                score += 8
                val giver = if (sa.element.generates == sb.element) nameA else nameB
                points += CompatibilityPoint(true, "You nourish each other (${sa.element.english} · ${sb.element.english})",
                    "$giver lifts the other up. One gives and the other gains strength, so you can grow together.")
            }
            sa.element == sb.element -> {
                score += 4
                points += CompatibilityPoint(true, "Same element Day Masters (${sa.element.english})",
                    "Similar tendencies and values make you click like friends. Just watch out when you're both stubborn.")
            }
            else -> {
                score -= 6
                points += CompatibilityPoint(false, "Your energies check each other (${sa.element.english} · ${sb.element.english})",
                    "One side may try to press or control the other. Accept and respect your differences, and they become good motivation.")
            }
        }

        val ba = a.day.branch
        val bb = b.day.branch
        when {
            Relations.isSixCombination(ba, bb) -> {
                score += 12
                points += CompatibilityPoint(true, "Spouse palaces combine (${ba.hanja}${bb.hanja}合)",
                    "A great match for daily rhythms. You can live together happily at home and day to day.")
            }
            Relations.isTripleCombination(ba, bb) -> {
                score += 8
                points += CompatibilityPoint(true, "Spouse palaces in a triple harmony",
                    "Great for joining forces toward a common goal. Working together brings results.")
            }
            Relations.isClash(ba, bb) -> {
                score -= 10
                points += CompatibilityPoint(false, "Spouse palaces clash (${ba.hanja}${bb.hanja}沖)",
                    "Different lifestyles can lead to friction. Respecting each other's space and time is key.")
            }
            Relations.isWonjin(ba, bb) -> {
                score -= 8
                points += CompatibilityPoint(false, "Spouse palaces in tension (Wonjin)",
                    "Small hurt feelings can build up for no clear reason. Make a habit of talking things out right away.")
            }
            ba == bb -> {
                score += 2
                points += CompatibilityPoint(true, "Same day branch",
                    "Your habits are alike, so you feel comfortable together.")
            }
        }

        val ya = a.year.branch
        val yb = b.year.branch
        when {
            Relations.isSixCombination(ya, yb) || Relations.isTripleCombination(ya, yb) -> {
                score += 6
                points += CompatibilityPoint(true, "Good zodiac match (${ya.animalEn} · ${yb.animalEn})",
                    "Your zodiac signs harmonize, so relations with family and people around you tend to go smoothly.")
            }
            Relations.isClash(ya, yb) -> {
                score -= 6
                points += CompatibilityPoint(false, "Zodiac clash (${ya.animalEn} · ${yb.animalEn})",
                    "Your signs face each other, so your temperaments differ a lot. Try to see your differences as strengths.")
            }
            Relations.isWonjin(ya, yb) -> {
                score -= 5
                points += CompatibilityPoint(false, "Zodiac tension (${ya.animalEn} · ${yb.animalEn})",
                    "Feelings get hurt easily over small things. Expressing small thanks often helps a lot.")
            }
        }

        val ca = a.elementCounts
        val cb = b.elementCounts
        val filled = Element.entries.filter { (ca.getValue(it) == 0 && cb.getValue(it) >= 2) || (cb.getValue(it) == 0 && ca.getValue(it) >= 2) }
        if (filled.isNotEmpty()) {
            score += (filled.size * 4).coerceAtMost(12)
            points += CompatibilityPoint(true, "Elements fill each other in (${els(filled)})",
                "One of you supplies the energy the other lacks. Together you find balance.")
        }

        score = score.coerceIn(30, 99)
        val grade = when {
            score >= 90 -> "Match made in heaven"
            score >= 80 -> "Excellent match"
            score >= 70 -> "Good match"
            score >= 60 -> "Steady match"
            else -> "A match that takes effort"
        }
        val summary = when {
            score >= 80 -> "A wonderful bond where you give each other strength. Keep caring and showing it, and you can be together for a long time."
            score >= 60 -> "A relationship with both strengths and differences. Talking often will make it deeper."
            else -> "Your temperaments differ a lot, but compatibility is only a reference, not fate. A heart that tries to understand matters most."
        }
        return CompatibilityResult(score, grade, summary, points)
    }

    fun partnerRole(g: TenGod): String = when (g) {
        TenGod.BIGYEON -> "Like a friend. You talk easily on the same level."
        TenGod.GEOPJAE -> "Like a stimulating rival. Together you feel competitive and full of energy."
        TenGod.SIKSIN -> "Someone you want to care for. Being together puts your mind at ease."
        TenGod.SANGGWAN -> "Someone who brings out your personality and flair. Conversations are lively and fun."
        TenGod.PYEONJAE -> "Someone exciting and attractive. Together you share lots of new experiences."
        TenGod.JEONGJAE -> "Someone who gives you stability. A dependable partner in real life."
        TenGod.PYEONGWAN -> "Someone who keeps you on your toes and makes you stronger. A strong pull, but it can feel heavy."
        TenGod.JEONGGWAN -> "Someone you can trust and lean on. They guide you in the right direction."
        TenGod.PYEONIN -> "Someone who understands you deeply. They bring new perspectives and inspiration."
        TenGod.JEONGIN -> "Someone who looks after you warmly. Your heart feels at peace by their side."
    }

    fun detail(a: SajuChart, b: SajuChart): CompatibilityDetail.Result {
        val sa = a.dayMaster
        val sb = b.dayMaster
        val (pScore, pText) = when {
            Relations.isStemCombination(sa, sb) -> 95 to "Your core natures form a \"stem combination\" that pulls you together. You felt at ease from the start and understand each other without words."
            sa.element.generates == sb.element || sb.element.generates == sa.element ->
                85 to "A \"generating\" relationship where one lifts the other. You fill in each other's gaps and grow together."
            sa.element == sb.element -> 75 to "The same element gives you similar tendencies and values. You click like friends, but can clash if you're both stubborn."
            else -> 55 to "A \"controlling\" relationship where different energies meet. The differences feel big at first, but accepting them makes you both stronger."
        }

        val ba = a.day.branch
        val bb = b.day.branch
        val (lScore, lText) = when {
            Relations.isSixCombination(ba, bb) -> 95 to "Your spouse palaces form a six harmony. Your rhythms and habits fit well, so living together feels comfortable and warm."
            Relations.isTripleCombination(ba, bb) -> 85 to "Your spouse palaces form a triple harmony. When you join forces toward the same goal, both home and work go well."
            ba == bb -> 75 to "The same day branch means similar habits. It's comfortable, but create new excitement on purpose."
            Relations.isClash(ba, bb) -> 45 to "Your spouse palaces clash. Different lifestyles can collide, so respect each other's space and time."
            Relations.isWonjin(ba, bb) -> 50 to "Your spouse palaces are in tension (Wonjin). Hurt feelings build easily, so clear up misunderstandings by talking right away."
            else -> 70 to "No special harmony or clash in your spouse palaces, so things are steady. It gets better the more you both try."
        }

        val ya = a.year.branch
        val yb = b.year.branch
        val (fScore, fText) = when {
            Relations.isSixCombination(ya, yb) || Relations.isTripleCombination(ya, yb) ->
                90 to "${ya.animalEn} and ${yb.animalEn} are a harmonious zodiac match. Relations with both families and friends go smoothly."
            Relations.isClash(ya, yb) -> 50 to "${ya.animalEn} and ${yb.animalEn} face each other on the zodiac wheel. Your temperaments differ, so make an effort to understand each other's family culture."
            Relations.isWonjin(ya, yb) -> 55 to "${ya.animalEn} and ${yb.animalEn} are in a tense (Wonjin) relation. Small things can hurt, so say thank you often."
            else -> 75 to "${ya.animalEn} and ${yb.animalEn} are a steady zodiac match. You can grow your relationship with support from those around you."
        }

        val ca = a.elementCounts
        val cb = b.elementCounts
        val combined = Element.entries.associateWith { ca.getValue(it) + cb.getValue(it) }
        val filled = Element.entries.filter {
            (ca.getValue(it) == 0 && cb.getValue(it) >= 1) || (cb.getValue(it) == 0 && ca.getValue(it) >= 1)
        }
        val stillMissing = combined.filter { it.value == 0 }.keys
        val eScore = (70 + 8 * filled.size - 15 * stillMissing.size).coerceIn(40, 98)
        val eText = buildString {
            if (filled.isNotEmpty()) append("One of you supplies the ${els(filled)} energy the other lacks. ")
            if (stillMissing.isEmpty()) append("Together you have all five energies, which makes for great balance.")
            else append("However, neither of you has ${els(stillMissing)} energy. Try activities together that bring it in.")
        }

        val categories = listOf(
            CompatibilityDetail.Category("🧡", "Personality", pScore, pText),
            CompatibilityDetail.Category("🏠", "Daily life (spouse palace)", lScore, lText),
            CompatibilityDetail.Category("👨‍👩‍👧", "Family & friends (zodiac)", fScore, fText),
            CompatibilityDetail.Category("🌈", "Energy balance (elements)", eScore, eText),
        )

        val bToAGod = TenGod.of(sa, sb)
        val aToBGod = TenGod.of(sb, sa)

        val tips = buildList {
            add(
                when {
                    pScore >= 85 -> "You already understand each other well. Don't let familiarity make you careless—express thanks and affection often."
                    pScore >= 70 -> "You have a lot in common, so take turns following each other's ideas; it cuts down on arguments."
                    else -> "First accept that you think differently. Remember: \"not wrong, just different.\""
                }
            )
            add(
                when {
                    lScore >= 85 -> "Your rhythms match, so build shared routines (weekend walks, cooking together) to be even happier."
                    lScore >= 65 -> "Agree on house rules like chores and money in advance, and you'll avoid big fights."
                    else -> "Respecting each other's time and space matters most. Don't let hurt feelings pile up—resolve them the same day."
                }
            )
            add("Your partner brings you the energy of \"${Explain.tenGodShort(bToAGod)}.\" ${partnerRole(bToAGod)}")
        }

        val weakest = Element.entries.minBy { combined.getValue(it) }
        val dateIdea = when (weakest) {
            Element.WOOD -> "🌳 Forest walks, a botanical garden, or growing a plant together—dates that bring in nature and growth"
            Element.FIRE -> "🔥 Outdoor activities, concerts or festivals, working out together—dates that bring passion and energy"
            Element.EARTH -> "⛰️ Hiking, food tours, cooking together—dates that build stability and trust"
            Element.METAL -> "💎 Exhibitions, a tidy café, organizing your home together—dates that bring orderly energy"
            Element.WATER -> "💧 Walks by the sea or a river, hot springs, a quiet book café—dates that bring calm and rest"
        }

        return CompatibilityDetail.Result(
            categories = categories,
            bToA = bToAGod to partnerRole(bToAGod),
            aToB = aToBGod to partnerRole(aToBGod),
            combinedCounts = combined,
            tips = tips,
            dateIdea = dateIdea,
        )
    }
}
