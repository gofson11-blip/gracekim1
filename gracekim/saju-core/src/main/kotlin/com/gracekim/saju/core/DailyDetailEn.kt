package com.gracekim.saju.core

/** English texts for [DailyDetail]. */
internal object DailyDetailEn {

    fun periodCore(g: TenGod): String = when (g) {
        TenGod.BIGYEON, TenGod.GEOPJAE -> "A good time to push ahead on your own. Focus on solo tasks."
        TenGod.SIKSIN, TenGod.SANGGWAN -> "Your ideas and words come alive. Great for conversations, presentations and creative work."
        TenGod.PYEONJAE, TenGod.JEONGJAE -> "Money and practical gains follow. Handle shopping, payments and deals now."
        TenGod.PYEONGWAN, TenGod.JEONGGWAN -> "Your sense of responsibility shines. Good for important reports or appointments."
        TenGod.PYEONIN, TenGod.JEONGIN -> "Your mind settles down. Well suited to study, planning and rest."
    }

    fun periodTail(clash: Boolean, stars: Int): String = when {
        clash -> " But there is a clashing (沖) energy, so be careful when traveling and avoid arguments."
        stars >= 4 -> " This is your strongest time of the day."
        stars <= 2 -> " Don't push yourself; take it easy."
        else -> ""
    }

    fun longTexts(g: TenGod): Triple<String, String, String> = when (g) {
        TenGod.BIGYEON -> Triple(
            "Easy, friendly conversation brings hearts closer. If you're in a relationship, try a workout or a walk together. If single, you may meet someone special at a gathering of friends.",
            "Money comes in and goes out in equal measure. Don't decide on partnerships or pooling money today. Splitting the bill feels best.",
            "Your drive to judge and push forward is strong. Solo tasks speed up, but in teamwork you may seem stubborn. Listen to your colleagues once more.",
        )
        TenGod.GEOPJAE -> Triple(
            "Jealousy and comparison come easily today. Don't get sensitive about your partner's phone or social media. A generous word protects the relationship.",
            "Money slips away easily. Avoid impulse buys, lending money and co-signing just for today. Spending only the cash you set aside works well.",
            "Rivals are on your mind. Focus on the quality of your own work rather than comparing, and results will follow. Hold back emotional words in meetings.",
        )
        TenGod.SIKSIN -> Triple(
            "Your warm, relaxed side draws affection. A food date or a shared hobby warms the relationship. If single, love may spark where there's lots of laughter.",
            "Money spent on small joys is well spent today. A talent or hobby may turn into a little income. Just cut back a bit on delivery and snacks.",
            "Work feels enjoyable and flows easily. Especially good for creative planning, customer care and content work. Caring for others builds your reputation.",
        )
        TenGod.SANGGWAN -> Triple(
            "Honest expression looks charming, but sharp words can hurt. Share your disappointments gently. Surprises will be well received.",
            "Ideas can turn into money today. Write down thoughts as soon as they come. But watch out for mood-driven spending.",
            "Your expression and quick wit shine. Great for presentations and proposals, but you may clash with superiors, so pause before you speak. Save talk of changing the rules for another day.",
        )
        TenGod.PYEONJAE -> Triple(
            "Your world widens and chances to meet new people appear. Go out to gatherings and introductions. With your partner, try an outing somewhere new.",
            "Unexpected income or opportunities arrive. Good energy for side income, selling secondhand items and entering giveaways. Just be careful with big-money investments.",
            "The busier you are, the better the results. Favorable for field work, sales and negotiations. You may take on too much, so set priorities.",
        )
        TenGod.JEONGJAE -> Triple(
            "Your reliable, sincere side earns trust. Keeping small promises is the best way to show love. A good day for a serious talk.",
            "Stable money luck. A great day for saving, budgeting and checking fixed expenses. Compare carefully before buying and you'll spend wisely.",
            "Your attention to detail is recognized. Good for finishing deadlines, settlements and paperwork. Steady effort pays off.",
        )
        TenGod.PYEONGWAN -> Triple(
            "Be careful not to force your standards on others. Tiredness makes you sensitive, so save important talks for later. A short check-in message works better.",
            "Sudden expenses may come up. Keep some money in reserve and check for unpaid fines or late fees. Today, protecting your money is the right strategy.",
            "Work may pile up or responsibilities grow heavy. Handle things one at a time and you'll actually earn recognition. Choose efficiency over overtime.",
        )
        TenGod.JEONGGWAN -> Triple(
            "Polite, neat manners raise your appeal. A good day to introduce your partner to family or elders. If single, blind-date luck is good.",
            "You receive fair rewards and evaluations. Salary, refunds and settlements go smoothly. Follow the rules and you won't lose out.",
            "A day to earn recognition and trust. Excellent for interviews, reports and official meetings. Finish your tasks on time and praise will follow.",
        )
        TenGod.PYEONIN -> Triple(
            "You may need some time alone. Say so honestly so no one feels hurt if you're quiet. A calm café or an exhibition date suits you.",
            "A good day to invest in learning rather than money. Spending on books, courses and certifications pays off later. Watch out for impulsive subscriptions.",
            "Your intuition and analysis are sharp. Strong for research, planning and problem solving, but you may overthink. Decide on a conclusion first to work efficiently.",
        )
        TenGod.JEONGIN -> Triple(
            "Someone caring is by your side today. Expressing gratitude deepens the bond. Time with family is good too.",
            "Documents and contracts bring gains. Good for reviewing contracts, organizing insurance and bank accounts, and paperwork. Advice from elders turns into money.",
            "Help comes your way. Ask a senior or your boss about anything stuck and it will clear up easily. Good energy for education, exams and certifications.",
        )
    }

    fun luckyItems(e: Element): List<String> = when (e) {
        Element.WOOD -> listOf("Something green", "A potted plant", "Wooden chopsticks or a pencil")
        Element.FIRE -> listOf("A touch of red", "A scented candle or warm lighting", "A cup of hot tea")
        Element.EARTH -> listOf("Yellow or beige clothes", "A ceramic mug", "Sweet potato or nut snacks")
        Element.METAL -> listOf("White or silver accessories", "A watch", "A metal keychain")
        Element.WATER -> listOf("Black or navy clothes", "A water bottle or tumbler", "A glass of water")
    }

    fun avoidList(g: TenGod): List<String> = when (g) {
        TenGod.BIGYEON -> listOf("Deciding on partnerships", "Being stubborn")
        TenGod.GEOPJAE -> listOf("Impulse buys", "Lending money", "Comparing yourself to others")
        TenGod.SIKSIN -> listOf("Overeating and late-night snacks", "Laziness")
        TenGod.SANGGWAN -> listOf("Sharp words", "Arguing with superiors")
        TenGod.PYEONJAE -> listOf("Big investments", "Starting too many things")
        TenGod.JEONGJAE -> listOf("Excessive worry", "Being stingy")
        TenGod.PYEONGWAN -> listOf("Overloaded schedules", "Speeding and rushing")
        TenGod.JEONGGWAN -> listOf("Being late", "Breaking rules")
        TenGod.PYEONIN -> listOf("Worrying late into the night", "Impulsive payments")
        TenGod.JEONGIN -> listOf("Leaving everything to others", "Procrastinating")
    }
}
