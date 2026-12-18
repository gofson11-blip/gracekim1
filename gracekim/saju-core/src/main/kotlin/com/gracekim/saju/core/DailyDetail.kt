package com.gracekim.saju.core

import java.time.LocalDate

/** 복주머니로 여는 「오늘의 상세 운세」 */
data class DailyDetailResult(
    val periods: List<Period>,
    val love: String,
    val money: String,
    val work: String,
    val luckyItems: List<String>,
    val avoid: List<String>,
    val goodZodiac: List<String>,
    val cautionZodiac: List<String>,
) {
    data class Period(val name: String, val hours: String, val stars: Int, val text: String)
}

object DailyDetail {

    private val periodBranches
        get() = listOf(
            Triple(t("오전", "Morning"), t("07~11시", "7–11 AM"), listOf(Branch.JIN, Branch.SA)),
            Triple(t("오후", "Afternoon"), t("11~17시", "11 AM–5 PM"), listOf(Branch.O, Branch.MI, Branch.SHIN)),
            Triple(t("저녁", "Evening"), t("17~23시", "5–11 PM"), listOf(Branch.YU, Branch.SUL, Branch.HAE)),
        )

    fun of(chart: SajuChart, date: LocalDate): DailyDetailResult {
        val today = SajuCalculator.dayPillarOf(date)
        val dm = chart.dayMaster
        val god = TenGod.of(dm, today.stem)
        val myBranch = chart.day.branch

        val periods = periodBranches.map { (name, hours, branches) ->
            // 그날 일간에서 시주의 천간을 구합니다 (갑기일 갑자시 …)
            val scored = branches.map { b ->
                val stem = Stem.entries[Math.floorMod((today.stem.ordinal % 5) * 2 + b.ordinal, 10)]
                val g = TenGod.of(dm, stem)
                var s = hourScore(g, chart.isStrong)
                if (Relations.isSixCombination(myBranch, b) || Relations.isTripleCombination(myBranch, b)) s += 2
                if (Relations.isClash(myBranch, b)) s -= 3
                g to s
            }
            val avg = scored.sumOf { it.second }.toDouble() / scored.size
            val stars = when {
                avg >= 3.5 -> 5
                avg >= 2.5 -> 4
                avg >= 1.5 -> 3
                avg >= 0.5 -> 2
                else -> 1
            }
            val mainGod = scored.maxBy { it.second }.first
            val clash = branches.any { Relations.isClash(myBranch, it) }
            DailyDetailResult.Period(name, hours, stars, periodText(mainGod, stars, clash))
        }

        val (love, money, work) = longTexts(god)

        val counts = chart.elementCounts
        val lucky = Element.entries.minBy { counts.getValue(it) }

        val good = Branch.entries.filter {
            it != today.branch && (Relations.isSixCombination(today.branch, it) || Relations.isTripleCombination(today.branch, it))
        }
        val caution = Branch.entries.filter { Relations.isClash(today.branch, it) || Relations.isWonjin(today.branch, it) }

        return DailyDetailResult(
            periods = periods,
            love = love,
            money = money,
            work = work,
            luckyItems = luckyItems(lucky),
            avoid = avoidList(god),
            goodZodiac = good.map { t("${it.animal}띠", it.animalEn) },
            cautionZodiac = caution.map { t("${it.animal}띠", it.animalEn) },
        )
    }

    private fun hourScore(g: TenGod, strong: Boolean): Int {
        val base = when (g) {
            TenGod.SIKSIN, TenGod.JEONGJAE, TenGod.JEONGGWAN, TenGod.JEONGIN -> 3
            TenGod.PYEONJAE -> 2
            TenGod.BIGYEON, TenGod.SANGGWAN, TenGod.PYEONIN -> 1
            TenGod.GEOPJAE, TenGod.PYEONGWAN -> 0
        }
        val helpsMe = g in setOf(TenGod.BIGYEON, TenGod.GEOPJAE, TenGod.PYEONIN, TenGod.JEONGIN)
        return base + if (helpsMe != strong) 1 else 0
    }

    private fun periodText(g: TenGod, stars: Int, clash: Boolean): String {
        if (I18n.isEn) return DailyDetailEn.periodCore(g) + DailyDetailEn.periodTail(clash, stars)
        val core = when (g) {
            TenGod.BIGYEON, TenGod.GEOPJAE -> "내 힘으로 밀고 나가기 좋은 시간입니다. 혼자 하는 일에 집중해 보세요."
            TenGod.SIKSIN, TenGod.SANGGWAN -> "아이디어와 말솜씨가 살아나는 시간입니다. 대화, 발표, 창작에 좋습니다."
            TenGod.PYEONJAE, TenGod.JEONGJAE -> "돈과 실속이 따르는 시간입니다. 장보기, 정산, 거래를 이때 처리하세요."
            TenGod.PYEONGWAN, TenGod.JEONGGWAN -> "책임감이 빛나는 시간입니다. 중요한 보고나 약속을 잡기 좋습니다."
            TenGod.PYEONIN, TenGod.JEONGIN -> "생각이 차분해지는 시간입니다. 공부, 계획, 휴식에 잘 맞습니다."
        }
        val tail = when {
            clash -> " 다만 충(沖)의 기운이 있어 이동과 말다툼은 조심하세요."
            stars >= 4 -> " 오늘 가장 힘이 실리는 때입니다."
            stars <= 2 -> " 무리하지 말고 쉬어 가는 것이 좋습니다."
            else -> ""
        }
        return core + tail
    }

    private fun longTexts(g: TenGod): Triple<String, String, String> = if (I18n.isEn) DailyDetailEn.longTexts(g) else when (g) {
        TenGod.BIGYEON -> Triple(
            "친구처럼 편안한 대화가 마음을 가깝게 만듭니다. 연인이 있다면 함께 운동이나 산책을 해 보세요. 혼자라면 친구 모임에서 좋은 인연을 만날 수 있습니다.",
            "들어오는 만큼 나가는 날입니다. 동업이나 돈을 합치자는 제안은 오늘 결정하지 마세요. 더치페이가 마음 편한 날입니다.",
            "스스로 판단하고 밀고 나가는 힘이 강합니다. 혼자 맡은 일은 속도가 붙지만 협업에서는 고집으로 보일 수 있어요. 동료 의견을 한 번 더 들어 주세요.",
        )
        TenGod.GEOPJAE -> Triple(
            "질투나 비교하는 마음이 생기기 쉬운 날입니다. 상대의 휴대폰이나 SNS에 예민해지지 마세요. 너그러운 한마디가 관계를 지켜 줍니다.",
            "지출이 새기 쉬운 날입니다. 충동구매, 돈 빌려주기, 보증은 오늘만큼은 피하세요. 카드보다 정해 둔 현금만 쓰면 좋습니다.",
            "경쟁자가 신경 쓰이는 날입니다. 남과 비교하기보다 내 일의 완성도에 집중하면 결과가 따라옵니다. 회의에서 감정적인 말은 아끼세요.",
        )
        TenGod.SIKSIN -> Triple(
            "다정하고 여유로운 모습이 호감을 부릅니다. 맛집 데이트나 함께하는 취미가 관계를 따뜻하게 합니다. 솔로라면 웃음이 많은 자리에서 인연이 생깁니다.",
            "작은 즐거움에 쓰는 돈은 아깝지 않은 날입니다. 재능이나 취미가 소소한 수입으로 이어질 수 있어요. 다만 배달·간식비는 살짝 줄여 보세요.",
            "일이 즐겁게 손에 붙는 날입니다. 창의적인 기획, 고객 응대, 콘텐츠 작업에 특히 좋습니다. 주변을 챙기는 모습이 좋은 평판으로 돌아옵니다.",
        )
        TenGod.SANGGWAN -> Triple(
            "솔직한 표현이 매력으로 보이지만 날카로운 말은 상처가 됩니다. 서운한 점은 부드럽게 돌려 말해 주세요. 깜짝 이벤트에는 좋은 반응이 옵니다.",
            "아이디어가 돈이 되는 날입니다. 떠오르는 생각은 바로 메모해 두세요. 다만 기분에 따라 지르는 소비는 조심해야 합니다.",
            "표현력과 순발력이 빛납니다. 발표나 제안에는 좋지만 윗사람과 부딪히기 쉬우니 한 템포 쉬고 말하세요. 규칙을 바꾸자는 말은 다음으로 미루세요.",
        )
        TenGod.PYEONJAE -> Triple(
            "활동 범위가 넓어지며 새로운 만남의 기회가 생깁니다. 모임이나 소개 자리에 적극적으로 나가 보세요. 연인과는 평소와 다른 곳으로 나들이가 좋습니다.",
            "뜻밖의 수입이나 기회가 찾아오는 날입니다. 부수입, 중고 거래, 이벤트 응모에 좋은 기운이 있어요. 단, 큰돈을 거는 투자는 신중하게.",
            "바쁘게 움직일수록 성과가 나는 날입니다. 외근, 영업, 협상에 유리합니다. 여러 일을 벌이기 쉬우니 우선순위를 정해 두세요.",
        )
        TenGod.JEONGJAE -> Triple(
            "믿음직하고 성실한 모습이 상대에게 신뢰를 줍니다. 작은 약속을 잘 지키는 것이 최고의 애정 표현입니다. 진지한 대화를 나누기에 좋은 날입니다.",
            "안정적인 재물운입니다. 저축, 가계부 정리, 고정비 점검에 아주 좋은 날이에요. 꼼꼼히 비교하고 사면 알뜰한 소비가 됩니다.",
            "꼼꼼함이 인정받는 날입니다. 마감, 정산, 서류 정리 같은 일을 끝내기 좋습니다. 꾸준히 해 온 일이 결실을 맺습니다.",
        )
        TenGod.PYEONGWAN -> Triple(
            "상대에게 내 기준을 강요하지 않도록 주의하세요. 피곤하면 예민해지기 쉬우니 중요한 이야기는 다음으로 미루는 것이 좋습니다. 짧은 안부 연락이 오히려 효과적입니다.",
            "갑작스러운 지출이 생길 수 있습니다. 여유 자금을 남겨 두고 과태료·연체료가 없는지 확인해 보세요. 오늘은 지키는 재테크가 정답입니다.",
            "갑자기 일이 몰리거나 책임이 무거워질 수 있습니다. 하나씩 차분히 처리하면 오히려 능력을 인정받습니다. 무리한 야근보다 효율을 챙기세요.",
        )
        TenGod.JEONGGWAN -> Triple(
            "예의 바르고 단정한 모습이 호감을 높입니다. 가족이나 어른께 연인을 소개하기에도 좋은 날입니다. 솔로라면 소개팅 운이 좋습니다.",
            "정당한 보상과 평가를 받는 날입니다. 급여, 환급, 정산 관련 일이 순조롭습니다. 규칙에 맞게 처리하면 손해 볼 일이 없습니다.",
            "인정받고 신뢰를 얻는 날입니다. 면접, 보고, 공식 미팅에 아주 좋습니다. 맡은 일을 기한 안에 끝내면 칭찬이 따릅니다.",
        )
        TenGod.PYEONIN -> Triple(
            "혼자만의 시간이 필요할 수 있습니다. 연락이 뜸해져도 서운해하지 않도록 솔직하게 말해 주세요. 조용한 카페나 전시 데이트가 잘 맞습니다.",
            "돈보다 배움에 투자하기 좋은 날입니다. 책, 강의, 자격증 준비에 쓰는 돈은 나중에 크게 돌아옵니다. 즉흥적인 구독 결제는 조심하세요.",
            "직감과 분석력이 예리합니다. 연구, 기획, 문제 해결에 강하지만 생각이 너무 많아질 수 있어요. 결론을 정해 두고 일하면 효율이 오릅니다.",
        )
        TenGod.JEONGIN -> Triple(
            "따뜻하게 챙겨 주는 사람이 곁에 있는 날입니다. 고마운 마음을 표현하면 관계가 한층 깊어집니다. 가족과 함께하는 시간도 좋습니다.",
            "문서와 계약에 이득이 있는 날입니다. 계약서 검토, 보험·통장 정리, 서류 작업을 처리하기 좋습니다. 윗사람의 조언이 돈이 됩니다.",
            "도움의 손길이 오는 날입니다. 막힌 일은 선배나 상사에게 물어보면 쉽게 풀립니다. 교육, 시험, 자격증 공부에도 좋은 기운이 있습니다.",
        )
    }

    private fun luckyItems(e: Element): List<String> = if (I18n.isEn) DailyDetailEn.luckyItems(e) else when (e) {
        Element.WOOD -> listOf("초록색 소품", "화분·식물", "나무 젓가락이나 연필")
        Element.FIRE -> listOf("빨간색 포인트", "향초·조명", "따뜻한 차")
        Element.EARTH -> listOf("노란색·베이지 옷", "도자기 컵", "고구마·견과류 간식")
        Element.METAL -> listOf("흰색·은색 액세서리", "시계", "금속 열쇠고리")
        Element.WATER -> listOf("검정·남색 옷", "물병·텀블러", "생수 한 잔")
    }

    private fun avoidList(g: TenGod): List<String> = if (I18n.isEn) DailyDetailEn.avoidList(g) else when (g) {
        TenGod.BIGYEON -> listOf("동업 결정", "고집 부리기")
        TenGod.GEOPJAE -> listOf("충동구매", "돈 빌려주기", "남과 비교하기")
        TenGod.SIKSIN -> listOf("과식·야식", "게으름")
        TenGod.SANGGWAN -> listOf("날카로운 말", "윗사람과 말다툼")
        TenGod.PYEONJAE -> listOf("큰 투자", "일 벌이기")
        TenGod.JEONGJAE -> listOf("지나친 걱정", "인색한 태도")
        TenGod.PYEONGWAN -> listOf("무리한 일정", "과속·서두르기")
        TenGod.JEONGGWAN -> listOf("지각", "규칙 어기기")
        TenGod.PYEONIN -> listOf("밤늦게까지 고민하기", "즉흥 결제")
        TenGod.JEONGIN -> listOf("남에게 다 맡기기", "미루기")
    }
}
