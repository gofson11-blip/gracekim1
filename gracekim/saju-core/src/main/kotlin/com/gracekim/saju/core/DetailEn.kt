package com.gracekim.saju.core

/** English texts for [Detail]. */
internal object DetailEn {

    fun deepPersona(s: Stem): Detail.DeepPersona = when (s) {
        Stem.GAP -> Detail.DeepPersona(
            listOf(
                "Yang Wood is the first of the ten Heavenly Stems, standing for beginnings and leadership. Like a tree growing straight up, once you have a goal you look only ahead, and you prefer to make your own path rather than lean on others.",
                "Your sense of loyalty and justice is strong, so you can't walk past someone in trouble. You rarely change your mind once it's made up; when flexibility is needed, think of it as \"bending for a moment, not breaking.\"",
            ),
            "You often play the big brother or big sister who leads and looks after people. You're a rock for those below you, but pride battles with superiors come easily, so leave room to step back.",
        )
        Stem.EUL -> Detail.DeepPersona(
            listOf(
                "Like soft grass and vines, Yin Wood has a remarkable ability to thrive anywhere. You may look gentle and delicate, but inside you're tougher than you seem.",
                "You read people and situations quickly and blend in naturally where you're needed. You shine more with others than alone, and you have a good eye for beauty.",
            ),
            "You get along with almost anyone. But you find it hard to say no and sometimes lose out, so set boundaries that protect your time and feelings.",
        )
        Stem.BYEONG -> Detail.DeepPersona(
            listOf(
                "Yang Fire is the energy of the sun, lighting up everything. You hide nothing and show yourself as you are—honest and refreshing.",
                "You're a natural star who lifts the mood anywhere, so people gather around you. Your feelings show on your face, and you can heat up and cool down quickly.",
            ),
            "Bright and generous, you're very popular. Because you share your heart with so many, those closest to you may feel left out—make special time for the people who matter most.",
        )
        Stem.JEONG -> Detail.DeepPersona(
            listOf(
                "Yin Fire is like a candle in the dark, warmly lighting what's near. You may seem quiet, but you carry a passion that never goes out.",
                "Your deep focus and fine sensitivity shine in art, research and technical fields. You're also very considerate of how others feel.",
            ),
            "You prefer deep relationships over wide ones. You're endlessly devoted to those you open up to, but swallowing hurt feelings can lead to an outburst, so express them as they come.",
        )
        Stem.MU -> Detail.DeepPersona(
            listOf(
                "Yang Earth is like a great mountain—heavy and unshakable. You rarely show emotion and are always there, a dependable presence who embraces others.",
                "You think carefully and move slowly, but once you decide, you see it through. You're a natural mediator who ends up in the middle when conflicts arise.",
            ),
            "You're so reliable that people come to you with their worries. But since you rarely share your own feelings you can seem blunt, so be sure to say your thanks and love out loud.",
        )
        Stem.GI -> Detail.DeepPersona(
            listOf(
                "Yin Earth is like fertile farmland, with the power to grow and nurture. You're realistic and practical, and you never let small things slip.",
                "Your careful planning and management keep a household or team running smoothly. But overthinking can make you worry first or put off decisions.",
            ),
            "You look after people like a caring parent. You don't open up easily, but once you trust someone it lasts. When doubts arise, ask directly instead of judging alone.",
        )
        Stem.GYEONG -> Detail.DeepPersona(
            listOf(
                "Yang Metal is like solid rock or raw iron—strong and decisive. Right and wrong are clear to you, and you say what needs to be said.",
                "You're a fighter who grows stronger in tough situations. Loyalty matters to you and you protect your people to the end, but your blunt way of speaking can cause misunderstandings.",
            ),
            "You're straightforward and never hold grudges, so many people follow you. Direct words can hurt, though—practice saying the same thing more gently and your relationships will improve a lot.",
        )
        Stem.SIN -> Detail.DeepPersona(
            listOf(
                "Yin Metal is like a polished jewel—delicate and brilliant. You love things neat and refined, and you have clear standards and strong pride.",
                "Your analysis and judgment are excellent; you don't miss even small mistakes. You're as strict with yourself as you are perfectionistic, so sometimes tell yourself, \"This is good enough.\"",
            ),
            "You don't open up to just anyone, but you're warm and loyal with those close to you. Being sensitive, small words can hurt—talk honestly when something bothers you.",
        )
        Stem.IM -> Detail.DeepPersona(
            listOf(
                "Yang Water is like the wide sea or a great river—big in scale and free. Your thinking is broad and you have the wisdom to read the flow and see the big picture.",
                "You're curious about new places and people and adapt very well. But staying in one place too long feels stifling, so your plans may change often.",
            ),
            "You make friends widely and are accepting, so your network is large. You rarely reveal your deepest feelings—try opening up first to those close to you.",
        )
        Stem.GYE -> Detail.DeepPersona(
            listOf(
                "Yin Water is like rain or dew—quiet, but it soaks in deeply. You have strong intuition and imagination and sense the mood without a word.",
                "You're bright and full of ideas, and you find meaning in helping others. As rich as your feelings are, you also worry a lot and are easily affected by your mood.",
            ),
            "You're kind and empathetic, so people come to you for comfort. Don't carry everyone's emotions—make sure to take time to care for yourself too.",
        )
    }

    fun lucky(chart: SajuChart, e: Element): Detail.Lucky {
        val reason = if (chart.isStrong)
            "Your chart has strong energy of its own, so ${e.english} (${e.hanja}), which channels that energy outward, helps you."
        else
            "Your chart grows together with others, so ${e.english} (${e.hanja}), which lifts you up, helps you."
        return when (e) {
            Element.WOOD -> Detail.Lucky(e, "Green · Teal", "3, 8", "East", "Growing plants, morning walks, wooden objects, starting something new to learn", reason)
            Element.FIRE -> Detail.Lucky(e, "Red · Pink · Purple", "2, 7", "South", "Sunshine, a good sweaty workout, bright lighting, meeting people", reason)
            Element.EARTH -> Detail.Lucky(e, "Yellow · Beige · Brown", "5, 10", "Center (middle of your home)", "Ceramics, hiking, regular meals, a steady routine", reason)
            Element.METAL -> Detail.Lucky(e, "White · Gold · Silver", "4, 9", "West", "Metal accessories, a watch, tidying up, setting principles", reason)
            Element.WATER -> Detail.Lucky(e, "Black · Navy", "1, 6", "North", "Drinking water often, warm baths, reading and meditation, enough sleep", reason)
        }
    }

    /** title, ability, meaning, many, some, none */
    fun group(g: Detail.TenGroup): List<String> = when (g) {
        Detail.TenGroup.PEER -> listOf(
            "Peers (energy like yours)", "Independence · Drive",
            "Shows your ability to stand on your own and your ties with friends, siblings and colleagues.",
            "You have strong pride and independence and dislike interference. You can lead, but stubbornness may cause clashes, and money tends to leak through sharing or competition. Deciding alone suits you better than partnerships.",
            "Your own views and teamwork are in good balance. You know how to speak up clearly when needed.",
            "You tend to harmonize with others rather than push alone. Assert yourself a little more and build stamina and confidence.",
        )
        Detail.TenGroup.OUTPUT -> listOf(
            "Output (energy you create)", "Expression · Talent",
            "Shows your way with words, talents, creativity and luck with children.",
            "You're talented and overflowing with ideas. Your words and expression earn recognition, but saying too much can cause misunderstandings, or you may start many things and finish few.",
            "You express your thoughts well when needed and show your talents in a balanced way.",
            "You may find it hard to show your feelings. Practice putting thoughts into words or writing, and hidden talents will appear.",
        )
        Detail.TenGroup.WEALTH -> listOf(
            "Wealth (energy you manage)", "Money Sense · Realism",
            "Shows money, practical sense and activity. For men it can also mean a wife or partner.",
            "You have a good sense for making money and lots of energy. But if greed takes over you may overdo it and wear yourself out, so focus on real gains.",
            "Your practical sense and money management are solid. Saving steadily grows your wealth reliably.",
            "You value meaning over money itself. Deliberately setting up a budget and automatic savings will stabilize your finances.",
        )
        Detail.TenGroup.OFFICER -> listOf(
            "Authority (energy that guides you)", "Responsibility · Social Role",
            "Shows career, honor, rules and responsibility. For women it can also mean a husband or partner.",
            "You're very responsible and recognized in organizations, but you may take on too much pressure and stress. Don't push yourself too hard.",
            "You follow the rules without losing your own color, and you adapt to organizations without trouble.",
            "Rules and organizations feel stifling to you. Free-form work, specialist jobs or freelancing may suit you well.",
        )
        Detail.TenGroup.RESOURCE -> listOf(
            "Support (energy that helps you)", "Learning · Help from Others",
            "Shows learning, qualifications, thinking power, and help from your mother and elders.",
            "You think deeply and love to learn. Help comes easily, but you may think a lot and act late—once you decide, move right away.",
            "Learning and doing are well balanced. Someone is there to help when you need it.",
            "You learn by doing rather than relying on others. A steady study habit and a trusted mentor will be a big help.",
        )
    }

    fun status(count: Int): String = when {
        count == 0 -> "None"
        count >= 3 -> "Strong"
        else -> "Moderate"
    }

    fun spousePalace(g: TenGod): String = when (g) {
        TenGod.BIGYEON -> "You want an equal, friend-like relationship with your spouse. Mutual respect makes you strong partners, but if you both dig in, you may clash."
        TenGod.GEOPJAE -> "There's a competitive energy in your spouse palace, so the relationship can be push-and-pull. Keep money matters transparent and respect each other's space."
        TenGod.SIKSIN -> "You value ease and laughter at home. You're affectionate and attentive to your spouse, building a peaceful home full of good food and fun."
        TenGod.SANGGWAN -> "You often connect with a spouse who is witty and full of personality. Honest feelings keep things lively, but take a breath before arguing."
        TenGod.PYEONJAE -> "You build an active, social home. Travel and hobbies together are great; plan your spending together."
        TenGod.JEONGJAE -> "This position builds a sincere, stable home. You're blessed in marriage and your household grows steadily."
        TenGod.PYEONGWAN -> "You often meet a spouse with charisma or great responsibility. There may be tension, but you grow together by challenging each other."
        TenGod.JEONGGWAN -> "This position meets an upright, trustworthy spouse. With mutual courtesy you easily build a stable, model family."
        TenGod.PYEONIN -> "You want a deep mental connection with your spouse. You each need time alone, so respect each other's personal space."
        TenGod.JEONGIN -> "You receive care and help from your spouse. You build a warm, cozy home, with support from elders in the family too."
    }

    fun socialPalace(g: TenGod): String = when (g) {
        TenGod.BIGYEON -> "You're strong in work with colleagues and in independent work. Running your own business or leading a team suits you."
        TenGod.GEOPJAE -> "Competition actually energizes you. You're strong in sales, sports and anything with winners and losers, but be careful with partnerships."
        TenGod.SIKSIN -> "You're recognized for expert skills and talent. Work where you steadily build mastery—cooking, teaching, research, creative work—suits you."
        TenGod.SANGGWAN -> "You compete with ideas and words. Expressive work like planning, broadcasting, marketing and lecturing suits you."
        TenGod.PYEONJAE -> "You move widely and seize opportunities. Wide-ranging work like business, trade, investing and distribution suits you."
        TenGod.JEONGJAE -> "Careful and diligent, you get the job done. Stable work like finance, accounting and management suits you."
        TenGod.PYEONGWAN -> "You're a problem solver for tough situations. Work that takes grit—police, military, medicine, law, crisis management—suits you."
        TenGod.JEONGGWAN -> "You earn trust and promotions in organizations. Structured places like public service, large companies and schools suit you."
        TenGod.PYEONIN -> "You compete with a unique view and expertise. In-depth work like IT, research, design and counseling suits you."
        TenGod.JEONGIN -> "You grow by learning and teaching. Education, academia, licensed professions and document-related work suit you."
    }

    fun yearAreas(g: TenGod): Detail.AreaFortune = when (g) {
        TenGod.BIGYEON -> Detail.AreaFortune(
            "Income is steady, but money shared with others increases. Better to avoid lending and co-signing.",
            "A good year to go independent, start a business or build a new team. Working with colleagues multiplies results.",
            "A comfortable, friend-like connection comes your way. In a relationship, support each other's pride.",
            "A year of good stamina. Just avoid overwork and excessive exercise.",
        )
        TenGod.GEOPJAE -> Detail.AreaFortune(
            "Spending and competition increase. Be careful with investments and partnerships, and keep an emergency fund.",
            "Rivals appear, but your fighting spirit can win through.",
            "Jealousy and misunderstandings arise easily. Actions that build trust matter most.",
            "Watch out for stress-related fatigue and rest enough.",
        )
        TenGod.SIKSIN -> Detail.AreaFortune(
            "Money comes from your talents. A side job or hobby could become income.",
            "Your skills are recognized and work becomes enjoyable. A good time to learn new skills.",
            "Good luck in love. Sharing good food and trips brings you closer.",
            "A year in good shape. Just watch out for overeating and weight gain.",
        )
        TenGod.SANGGWAN -> Detail.AreaFortune(
            "A year when ideas turn into money. But read contracts carefully.",
            "The urge for change and a new job grows. Avoid friction with superiors and let your skills speak.",
            "Your charm stands out and you're popular. Be careful a single word doesn't start a fight.",
            "Your nerves may be on edge. Take care of your throat and breathing.",
        )
        TenGod.PYEONJAE -> Detail.AreaFortune(
            "A year of big money moving. Plenty of chances, but no reckless investments.",
            "Your field of activity widens, with lots of travel. Good for sales and business.",
            "Lots of new encounters. Romance is especially lively for men.",
            "Running around may tire you out. Rest whenever you can.",
        )
        TenGod.JEONGJAE -> Detail.AreaFortune(
            "Good luck with steady income and savings. A great year to plan for a home or savings goals.",
            "Your diligence is recognized and you achieve stable results.",
            "Luck for serious relationships and marriage, especially for men.",
            "A good year to protect your health with a regular routine.",
        )
        TenGod.PYEONGWAN -> Detail.AreaFortune(
            "Unexpected expenses may come up. Prepare with insurance and an emergency fund.",
            "You take on big responsibilities. It's hard, but overcoming them brings great recognition.",
            "An intense connection arrives, but conflict may grow too. Romance is especially lively for women.",
            "Beware of overwork, stress and accidents. Don't push too hard.",
        )
        TenGod.JEONGGWAN -> Detail.AreaFortune(
            "Fair rewards and promotions stabilize your income.",
            "Good luck for promotions, new jobs and passing exams. You shine in formal settings.",
            "Luck with a trustworthy partner and marriage, especially for women.",
            "A steady year. Keep up healthy habits.",
        )
        TenGod.PYEONIN -> Detail.AreaFortune(
            "Better to invest in learning and qualifications than chase big money.",
            "Good for deepening expertise and studying new fields. Strengthen your foundation rather than changing jobs.",
            "You need time alone, so you may be a little passive in love.",
            "Overthinking may cut into your sleep. Meditation and walks are recommended.",
        )
        TenGod.JEONGIN -> Detail.AreaFortune(
            "Good luck with documents and contracts—gains in real estate or agreements.",
            "A good year for exams, certifications and promotions. Elders help you.",
            "A warm, caring connection arrives. Your family supports you too.",
            "A year of ease in body and mind. Rest well and recharge.",
        )
    }

    fun monthText(g: TenGod): String = when (g) {
        TenGod.BIGYEON -> "A month to push forward your way. Teamwork doubles your strength."
        TenGod.GEOPJAE -> "Watch competition and spending this month. Keep your wallet closed."
        TenGod.SIKSIN -> "A relaxed, joyful month. Luck in hobbies, creative work and good food."
        TenGod.SANGGWAN -> "A month of shining ideas. Mind your words and results will be great."
        TenGod.PYEONJAE -> "A month full of chances. Be active, but careful with big investments."
        TenGod.JEONGJAE -> "Diligence pays off this month. Good for saving and organizing."
        TenGod.PYEONGWAN -> "A month of heavy responsibility. Don't overdo it; handle things one by one."
        TenGod.JEONGGWAN -> "A month of recognition. Good for interviews, reports and formal matters."
        TenGod.PYEONIN -> "Good for study and research. Take time to organize your thoughts."
        TenGod.JEONGIN -> "A month of help. Good for documents, contracts and exams."
    }

    fun relationTag(mine: Branch, other: Branch): String? = when {
        Relations.isSixCombination(mine, other) -> "Combination · In sync"
        Relations.isTripleCombination(mine, other) -> "Triple harmony · Smooth teamwork"
        Relations.isClash(mine, other) -> "Clash · Watch changes and travel"
        Relations.isWonjin(mine, other) -> "Tension · Watch misunderstandings"
        else -> null
    }

    fun daeunAreas(g: TenGod): Detail.DaeunAreas = when (g) {
        TenGod.BIGYEON -> Detail.DaeunAreas("More independence, startups or leadership roles.", "You share as much as you earn. Be careful with joint investments.", "You grow together with a friend-like partner.")
        TenGod.GEOPJAE -> Detail.DaeunAreas("Competition sharpens your skills.", "Managing spending matters most.", "Watch out for power struggles in relationships.")
        TenGod.SIKSIN -> Detail.DaeunAreas("Recognized for expert skills and talent.", "Your talents turn into stable income.", "A harmonious home and good luck with children.")
        TenGod.SANGGWAN -> Detail.DaeunAreas("New challenges; job or career changes may be frequent.", "Chances to earn with your ideas.", "A time when honest expression becomes your charm.")
        TenGod.PYEONJAE -> Detail.DaeunAreas("Active work like business and sales grows.", "Big money comes and goes. Diversify your investments.", "More social life and many connections.")
        TenGod.JEONGJAE -> Detail.DaeunAreas("You climb steadily in a stable job.", "Savings and assets grow steadily.", "A good time for marriage and starting a family.")
        TenGod.PYEONGWAN -> Detail.DaeunAreas("You take on major roles or face big tests.", "Prepare for unexpected expenses.", "Intense connections; relationships that strengthen each other.")
        TenGod.JEONGGWAN -> Detail.DaeunAreas("Promotions, honor and a stable position.", "Fair rewards follow.", "A trustworthy partner; luck in marriage.")
        TenGod.PYEONIN -> Detail.DaeunAreas("Good for specialist research and gaining skills or licenses.", "Invest in skills rather than chasing big money.", "Time alone becomes precious.")
        TenGod.JEONGIN -> Detail.DaeunAreas("Good luck with study, qualifications and documents.", "Gains in real estate and contracts.", "Warm care and family support.")
    }

    fun dailyTodo(g: TenGod): Pair<String, String> = when (g) {
        TenGod.BIGYEON -> "Focused solo work, plans with friends" to "Lending money, being stubborn"
        TenGod.GEOPJAE -> "Burning off energy with exercise, tracking spending" to "Impulse buys, betting or investment decisions"
        TenGod.SIKSIN -> "A delicious meal, hobbies, creative work" to "Overeating, putting off tasks"
        TenGod.SANGGWAN -> "Jotting down ideas, presenting or writing" to "Blunt words to superiors, emotional messages"
        TenGod.PYEONJAE -> "Meeting new people, sales and outings" to "Big investments, overcommitting"
        TenGod.JEONGJAE -> "Budgeting, clearing backlogs, saving" to "Sudden changes of plan"
        TenGod.PYEONGWAN -> "Handling important tasks one by one, an early night" to "Overwork, reckless driving or exercise"
        TenGod.JEONGGWAN -> "Interviews, reports, formal schedules, good manners" to "Breaking the rules"
        TenGod.PYEONIN -> "Study and reading, sorting your thoughts, a walk" to "Rushing important decisions"
        TenGod.JEONGIN -> "Learning, reviewing documents, saying thank you" to "Laziness, relying too much on others"
    }
}
