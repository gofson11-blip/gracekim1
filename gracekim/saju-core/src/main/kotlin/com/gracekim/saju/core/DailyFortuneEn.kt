package com.gracekim.saju.core

/** English texts for [DailyFortune]. */
internal object DailyFortuneEn {

    const val SIX = "Today's branch forms a combination (合) with your day branch. You and the people around you work in sync."
    const val TRIPLE = "Today's branch forms a triple harmony with your day branch. Work flows smoothly when you cooperate."
    const val CLASH = "Today's branch clashes (沖) with your day branch. Be careful with travel, contracts and arguments, and leave room in your schedule."
    const val WONJIN = "Today's branch is in a tense (怨嗔) relation with your day branch. Choose your words carefully to avoid misunderstandings."

    fun color(e: Element): String = when (e) {
        Element.WOOD -> "Green"; Element.FIRE -> "Red"; Element.EARTH -> "Yellow"
        Element.METAL -> "White"; Element.WATER -> "Black · Navy"
    }

    fun direction(e: Element): String = when (e) {
        Element.WOOD -> "East"; Element.FIRE -> "South"; Element.EARTH -> "Center"
        Element.METAL -> "West"; Element.WATER -> "North"
    }

    fun texts(god: TenGod): Pair<String, String> = when (god) {
        TenGod.BIGYEON -> "A day to follow your own lead" to "Your convictions are clear and your drive to do things yourself is strong. Focus on solo work; meeting friends or colleagues is fun too."
        TenGod.GEOPJAE -> "Watch out for competition and spending" to "Competitive feelings rise and unexpected expenses come easily. Put off impulse buys and lending money, just for today."
        TenGod.SIKSIN -> "A relaxed and joyful day" to "Your mind is at ease and your talents show naturally. Luck follows good food, hobbies and creative activities."
        TenGod.SANGGWAN -> "A day of sparkling ideas" to "Your expression and ideas shine. But words may run ahead and clash with superiors, so think once more before you speak."
        TenGod.PYEONJAE -> "Opportunity knocks" to "Your world widens and unexpected chances or income may appear. Move actively, but be careful with big investments."
        TenGod.JEONGJAE -> "Hard work pays off" to "Things you've carefully tended bear fruit. Good for planned spending, saving and catching up on chores."
        TenGod.PYEONGWAN -> "A day of heavy responsibility" to "Sudden tasks or pressure may arise. Don't rush; handle them one by one and your ability will be recognized."
        TenGod.JEONGGWAN -> "A day of recognition" to "Follow the rules and finish your tasks, and praise and trust will follow. Good for interviews, reports and formal occasions."
        TenGod.PYEONIN -> "Sharp intuition" to "Intuition and inspiration come easily. Great for study and research, but you may overthink, so take a light walk."
        TenGod.JEONGIN -> "A day of help and support" to "Helping hands reach out to you today. Good energy for learning, reviewing contracts and exam prep."
    }

    fun details(god: TenGod): Triple<String, String, String> = when (god) {
        TenGod.BIGYEON -> Triple("Money in and out is about even. Be careful with partnership offers.", "Easy, friendly talk brings you closer.", "Energy is good; just avoid overdoing exercise.")
        TenGod.GEOPJAE -> Triple("Watch your spending! Keep your wallet closed.", "Jealousy and rivalry come easily, so be generous.", "Watch out for stress headaches and indigestion.")
        TenGod.SIKSIN -> Triple("Money spent on small joys is worth it today.", "One kind word wins great affection.", "Eat well and rest well; just don't overeat.")
        TenGod.SANGGWAN -> Triple("Ideas may turn into money, so jot them down.", "Honesty is good, but avoid sharp words.", "Take care of your throat and drink plenty of water.")
        TenGod.PYEONJAE -> Triple("Luck with unexpected income. Just don't bet big.", "A day with chances to meet someone new.", "You'll be busy, so rest when you can.")
        TenGod.JEONGJAE -> Triple("Stable money luck. Good for saving and budgeting.", "Your dependable side earns trust.", "Regular meals keep you in good shape.")
        TenGod.PYEONGWAN -> Triple("Urgent expenses may come up; keep some money aside.", "Don't force your standards on your partner.", "Fatigue builds up easily; go to bed early.")
        TenGod.JEONGGWAN -> Triple("You receive fair rewards and evaluations.", "Good manners raise your appeal.", "Steady condition; keep a good posture.")
        TenGod.PYEONIN -> Triple("Better to invest in learning than money today.", "You may need time alone. Say so honestly.", "Overthinking may disturb your sleep; try meditation.")
        TenGod.JEONGIN -> Triple("Gains related to documents and contracts.", "Someone caring is by your side.", "Body and mind are at ease; get plenty of rest.")
    }
}
