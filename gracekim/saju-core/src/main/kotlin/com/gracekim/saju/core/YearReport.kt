package com.gracekim.saju.core

/** 신년운세(한 해 운세) 종합 보고서 */
object YearReport {

    data class ScoredMonth(val month: Detail.MonthFortune, val score: Int)

    data class Report(
        val year: Int,
        val pillar: Pillar,
        val title: String,
        val stemGod: TenGod,
        val branchGod: TenGod,
        val score: Int,
        val keyword: String,
        val paragraphs: List<String>,
        val areas: Detail.AreaFortune,
        val months: List<ScoredMonth>,
        val bestMonths: List<ScoredMonth>,
        val cautionMonths: List<ScoredMonth>,
    )

    private fun colorName(e: Element) = if (I18n.isEn) when (e) {
        Element.WOOD -> "Blue"; Element.FIRE -> "Red"; Element.EARTH -> "Golden"; Element.METAL -> "White"; Element.WATER -> "Black"
    } else when (e) {
        Element.WOOD -> "푸른"
        Element.FIRE -> "붉은"
        Element.EARTH -> "황금"
        Element.METAL -> "하얀"
        Element.WATER -> "검은"
    }

    /** 십신과 내 사주의 강약, 지지 관계로 점수를 냅니다. (오늘의 운세와 같은 기준) */
    fun scoreOf(chart: SajuChart, god: TenGod, branch: Branch): Int {
        var score = when (god) {
            TenGod.SIKSIN, TenGod.JEONGJAE, TenGod.JEONGGWAN, TenGod.JEONGIN -> 85
            TenGod.PYEONJAE -> 80
            TenGod.BIGYEON, TenGod.SANGGWAN, TenGod.PYEONIN -> 72
            TenGod.GEOPJAE, TenGod.PYEONGWAN -> 62
        }
        val helpsMe = god in setOf(TenGod.BIGYEON, TenGod.GEOPJAE, TenGod.PYEONIN, TenGod.JEONGIN)
        score += if (helpsMe != chart.isStrong) 5 else -3
        val mine = chart.day.branch
        score += when {
            Relations.isSixCombination(mine, branch) -> 8
            Relations.isTripleCombination(mine, branch) -> 5
            Relations.isClash(mine, branch) -> -12
            Relations.isWonjin(mine, branch) -> -6
            else -> 0
        }
        return score.coerceIn(40, 98)
    }

    fun keyword(g: TenGod): String = if (I18n.isEn) when (g) {
        TenGod.BIGYEON -> "Independence & confidence"
        TenGod.GEOPJAE -> "Challenge & competition"
        TenGod.SIKSIN -> "Ease & talent"
        TenGod.SANGGWAN -> "Expression & change"
        TenGod.PYEONJAE -> "Opportunity & expansion"
        TenGod.JEONGJAE -> "Stability & reward"
        TenGod.PYEONGWAN -> "Responsibility & growth"
        TenGod.JEONGGWAN -> "Recognition & honor"
        TenGod.PYEONIN -> "Learning & inner self"
        TenGod.JEONGIN -> "Support & documents"
    } else when (g) {
        TenGod.BIGYEON -> "독립과 자신감"
        TenGod.GEOPJAE -> "도전과 경쟁"
        TenGod.SIKSIN -> "여유와 재능"
        TenGod.SANGGWAN -> "표현과 변화"
        TenGod.PYEONJAE -> "기회와 확장"
        TenGod.JEONGJAE -> "안정과 결실"
        TenGod.PYEONGWAN -> "책임과 성장"
        TenGod.JEONGGWAN -> "인정과 명예"
        TenGod.PYEONIN -> "배움과 내면"
        TenGod.JEONGIN -> "도움과 문서"
    }

    fun build(chart: SajuChart, year: Int, ageThisYear: Int): Report {
        val pillar = SajuCalculator.yearPillarOf(year)
        val dm = chart.dayMaster
        val stemGod = TenGod.of(dm, pillar.stem)
        val branchGod = TenGod.of(dm, pillar.branch)
        if (I18n.isEn) return buildEn(chart, year, ageThisYear, pillar, stemGod, branchGod)
        val title = "${year}년 ${pillar.korean}(${pillar.hanja})년 · ${colorName(pillar.stem.element)} ${pillar.branch.animal}의 해"

        val paragraphs = mutableListOf<String>()
        paragraphs += "${year}년은 ${Explain.stemEmoji(pillar.stem)} ${Explain.josa(pillar.stem.korean + pillar.stem.element.korean, "과", "와")} " +
            "${Explain.animalEmoji(pillar.branch)} ${Explain.josa(pillar.branch.korean + pillar.branch.element.korean, "이", "가")} 만난 ${pillar.korean}년이에요. " +
            "${Explain.stemImage(dm)} 같은 기운을 타고난 나에게 올해는 '${keyword(stemGod)}'의 해예요."
        paragraphs += Interpretation.yearlyFortune(stemGod) + " " + Explain.tenGodExplain(stemGod)
        paragraphs += "한 해의 후반으로 갈수록 ${branchGod.korean}(${Explain.tenGodShort(branchGod)})의 기운이 커져요. " +
            Explain.tenGodExplain(branchGod)

        val mine = chart.day.branch
        val myYear = chart.year.branch
        paragraphs += when {
            Relations.isSixCombination(mine, pillar.branch) ->
                "올해의 띠 글자가 내 배우자 자리와 '합'을 이뤄요. 사람 운이 좋아 귀인을 만나거나 좋은 인연이 생기기 쉬운 해예요."
            Relations.isTripleCombination(mine, pillar.branch) ->
                "올해의 띠 글자가 내 배우자 자리와 '삼합'을 이뤄요. 함께하는 사람들과 힘을 합치면 일이 술술 풀려요."
            Relations.isClash(mine, pillar.branch) ->
                "올해의 띠 글자가 내 배우자 자리와 '충'을 이뤄요. 이사·이직·이동 같은 변화가 생기기 쉬우니, 큰 결정은 충분히 준비하고 내리세요."
            Relations.isWonjin(mine, pillar.branch) ->
                "올해의 띠 글자가 내 배우자 자리와 '원진'이에요. 가까운 사람과 사소한 오해가 생기기 쉬우니 말을 한 번 더 고르세요."
            Relations.isClash(myYear, pillar.branch) ->
                "올해는 내 띠와 마주 보는 해예요. 주변 환경이 바뀌기 쉬우니 건강과 안전에 조금 더 신경 쓰세요."
            pillar.branch == myYear ->
                "올해는 내 띠의 해예요. 새로운 마음으로 다시 시작하기 좋지만, 무리하지 않는 것이 중요해요."
            else -> "올해의 띠 글자와 내 사주 사이에 큰 충돌이 없어, 노력한 만큼 무난하게 흘러가는 해예요."
        }
        chart.daeunAt(ageThisYear)?.let { d ->
            val g = TenGod.of(dm, d.pillar.stem)
            paragraphs += "지금 지나고 있는 ${d.pillar.korean} 대운(${d.startAge}~${d.startAge + 9}세)의 큰 흐름은 이래요. ${Explain.daeunMeaning(g)}"
        }

        val months = Detail.monthlyFortunes(chart, year).map { ScoredMonth(it, scoreOf(chart, it.god, it.pillar.branch)) }
        val best = months.sortedByDescending { it.score }.take(3).sortedBy { months.indexOf(it) }
        val caution = months.sortedBy { it.score }.take(2).sortedBy { months.indexOf(it) }

        return Report(
            year = year,
            pillar = pillar,
            title = title,
            stemGod = stemGod,
            branchGod = branchGod,
            score = scoreOf(chart, stemGod, pillar.branch),
            keyword = keyword(stemGod),
            paragraphs = paragraphs,
            areas = Detail.yearAreas(stemGod),
            months = months,
            bestMonths = best,
            cautionMonths = caution,
        )
    }

    private fun buildEn(chart: SajuChart, year: Int, ageThisYear: Int, pillar: Pillar, stemGod: TenGod, branchGod: TenGod): Report {
        val dm = chart.dayMaster
        val title = "$year · ${pillar.label} (${pillar.hanja}) · Year of the ${colorName(pillar.stem.element)} ${pillar.branch.animalEn}"
        val paragraphs = mutableListOf<String>()
        paragraphs += "$year is a ${pillar.label} year, where ${Explain.stemEmoji(pillar.stem)} ${pillar.stem.label} meets ${Explain.animalEmoji(pillar.branch)} the ${pillar.branch.animalEn} (${pillar.branch.element.english}). " +
            "For you, born with the energy of ${Explain.stemImage(dm)}, this is a year of \"${keyword(stemGod)}.\""
        paragraphs += Interpretation.yearlyFortune(stemGod) + " " + Explain.tenGodExplain(stemGod)
        paragraphs += "In the second half of the year, the energy of ${branchGod.english} (${Explain.tenGodShort(branchGod)}) grows stronger. " +
            Explain.tenGodExplain(branchGod)
        val mine = chart.day.branch
        val myYear = chart.year.branch
        paragraphs += when {
            Relations.isSixCombination(mine, pillar.branch) ->
                "This year's branch forms a harmony with your spouse palace. Your luck with people is good—a year to meet helpers or good connections."
            Relations.isTripleCombination(mine, pillar.branch) ->
                "This year's branch forms a triple harmony with your spouse palace. Join forces with the people around you and things flow smoothly."
            Relations.isClash(mine, pillar.branch) ->
                "This year's branch clashes with your spouse palace. Changes like moving or switching jobs come easily, so prepare well before big decisions."
            Relations.isWonjin(mine, pillar.branch) ->
                "This year's branch is in tension (Wonjin) with your spouse palace. Small misunderstandings with close people come easily, so choose your words carefully."
            Relations.isClash(myYear, pillar.branch) ->
                "This year faces your own zodiac sign. Your surroundings may change easily, so take a little extra care of your health and safety."
            pillar.branch == myYear ->
                "This is the year of your own zodiac sign. Great for a fresh start—just don't overdo it."
            else -> "There's no big clash between this year's branch and your chart, so it flows steadily, rewarding the effort you put in."
        }
        chart.daeunAt(ageThisYear)?.let { d ->
            val g = TenGod.of(dm, d.pillar.stem)
            paragraphs += "The big flow of your current ${d.pillar.label} 10-year luck (ages ${d.startAge}–${d.startAge + 9}): ${Explain.daeunMeaning(g)}"
        }
        val months = Detail.monthlyFortunes(chart, year).map { ScoredMonth(it, scoreOf(chart, it.god, it.pillar.branch)) }
        val best = months.sortedByDescending { it.score }.take(3).sortedBy { months.indexOf(it) }
        val caution = months.sortedBy { it.score }.take(2).sortedBy { months.indexOf(it) }
        return Report(year, pillar, title, stemGod, branchGod, scoreOf(chart, stemGod, pillar.branch), keyword(stemGod),
            paragraphs, Detail.yearAreas(stemGod), months, best, caution)
    }
}
