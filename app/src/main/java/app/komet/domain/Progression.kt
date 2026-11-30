package app.komet.domain

import kotlin.math.max

data class Rank(val minStars: Int, val title: Txt)

data class RoundOutcome(
    val profile: Profile,
    val stars: Int,
    val firstTry: Int,
    val total: Int,
    val newCards: List<SpaceCard>,
    val newRank: Rank?,
    val goalReachedNow: Boolean,
    val newRecord: Boolean = false,
    val previousBest: Int = 0,
    /** Gold nuggets earned by this round, already added to [profile]. */
    val nuggets: Int = 0,
)

object Progression {
    const val KEEP_DAYS = 60

    val ranks: List<Rank> = listOf(
        Rank(0, txt("Romkadett")),
        Rank(15, txt("Pilot")),
        Rank(40, txt("Navigatør")),
        Rank(80, txt("Kaptein")),
        Rank(130, txt("Kommandør")),
        Rank(200, txt("Astronaut")),
        Rank(300, txt("Galaksehelt")),
        Rank(450, txt("Stjernemeister", "Stjernemester")),
    )

    fun rank(totalStars: Int): Rank = ranks.last { totalStars >= it.minStars }

    fun nextRank(totalStars: Int): Rank? = ranks.firstOrNull { it.minStars > totalStars }

    /** 80 % right on the first try gives three stars, half gives two, finishing gives one. */
    fun stars(firstTry: Int, total: Int): Int {
        if (total <= 0) return 0
        val ratio = firstTry.toDouble() / total
        return when {
            ratio >= 0.8 -> 3
            ratio >= 0.5 -> 2
            else -> 1
        }
    }

    fun raceStars(score: Int): Int = when {
        score >= 20 -> 3
        score >= 12 -> 2
        score >= 5 -> 1
        else -> 0
    }

    /**
     * The first level of every chapter is always open, so a child can choose freely between planets.
     * Levels below the chosen grade are open from the start; above it they open one at a time.
     */
    fun isUnlocked(profile: Profile, chapter: Chapter, index: Int): Boolean {
        if (profile.unlockAll || index == 0) return true
        val skill = chapter.skills[index]
        val previous = chapter.skills[index - 1]
        return skill.grade < profile.grade ||
            profile.stars(previous.id) > 0 ||
            profile.stars(skill.id) > 0 ||
            (skill.grade == profile.grade && previous.grade < profile.grade)
    }

    fun isUnlocked(profile: Profile, skill: Skill): Boolean {
        val chapter = Curriculum.chapterOf(skill)
        return isUnlocked(profile, chapter, chapter.skills.indexOf(skill))
    }

    private fun unlockedSkills(profile: Profile, subject: Subject): List<Pair<Skill, Int>> =
        Curriculum.chapters(subject).flatMap { chapter ->
            chapter.skills.mapIndexedNotNull { index, skill ->
                if (isUnlocked(profile, chapter, index)) skill to index else null
            }
        }

    /** Alternate subjects, starting near the chosen grade while keeping easier practice available. */
    fun recommended(profile: Profile): Skill {
        val first = if (profile.lastSubject == Subject.MATH) Subject.READING else Subject.MATH
        val second = if (first == Subject.MATH) Subject.READING else Subject.MATH
        return recommended(profile, first) ?: recommended(profile, second) ?: Curriculum.skills.first()
    }

    fun recommended(profile: Profile, subject: Subject): Skill? {
        val unlocked = unlockedSkills(profile, subject)
        val chapterIndex = Curriculum.chapters(subject).withIndex().associate { it.value.id to it.index }
        // Prefer the chosen starting grade, then earlier foundations, then later grades.
        fun distance(skill: Skill) = if (skill.grade <= profile.grade) profile.grade - skill.grade else 4 + skill.grade - profile.grade
        val fresh = unlocked.filter { profile.stars(it.first.id) == 0 }
            .minWithOrNull(compareBy({ distance(it.first) }, { it.second }, { chapterIndex[Curriculum.chapterOf(it.first).id] }))
        if (fresh != null) return fresh.first
        val improve = unlocked.filter { profile.stars(it.first.id) < 3 }
            .minWithOrNull(compareBy({ profile.stars(it.first.id) }, { it.first.grade }, { it.second }))
        if (improve != null) return improve.first
        return unlocked.minByOrNull { profile.skills[it.first.id]?.lastPlayed ?: 0L }?.first
    }

    /** The level after [skill] in its chapter, if it is open for [profile]. */
    fun nextInChapter(profile: Profile, skill: Skill): Skill? {
        val chapter = Curriculum.chapterOf(skill)
        val index = chapter.skills.indexOf(skill) + 1
        if (index >= chapter.skills.size) return null
        return chapter.skills[index].takeIf { isUnlocked(profile, chapter, index) }
    }

    fun earnedStars(profile: Profile, skills: List<Skill>): Int = skills.sumOf { profile.stars(it.id) }

    fun completed(profile: Profile, skills: List<Skill>): Int = skills.count { profile.stars(it.id) > 0 }

    /** Longest time one task may add to the day, so a tablet left on the table does not count as practice. */
    const val MAX_TASK_SECONDS = 180

    /**
     * Counts one answered task at once, so nothing is lost when a round is left early, and remembers
     * where the round stands so it can be picked up again. [done] and [roundFirstTry] include this task.
     */
    fun applyAnswer(
        profile: Profile,
        skill: Skill,
        rightFirstTime: Boolean,
        done: Int,
        roundFirstTry: Int,
        total: Int,
        seconds: Int,
        today: Long,
        now: Long,
        trackRound: Boolean = true,
        adventureId: String? = null,
    ): Profile {
        val first = if (rightFirstTime) 1 else 0
        val old = profile.skills[skill.id] ?: SkillStats()
        val stats = old.copy(answered = old.answered + 1, firstTry = old.firstTry + first, lastPlayed = now)
        val day = profile.today(today)
        val updatedDay = day.copy(
            answered = day.answered + 1,
            firstTry = day.firstTry + first,
            seconds = day.seconds + seconds.coerceIn(0, MAX_TASK_SECONDS),
        )
        return profile.copy(
            skills = profile.skills + (skill.id to stats),
            days = (profile.days + (today to updatedDay)).filterKeys { it > today - KEEP_DAYS },
            lastSubject = skill.subject,
            activeRound = when {
                // A review round mixes levels and cannot be picked up; it leaves any saved round alone.
                !trackRound -> profile.activeRound
                Adventures.validRound(adventureId, skill.id) -> ActiveRound(skill.id, done, roundFirstTry, total, now, adventureId)
                done < total -> ActiveRound(skill.id, done, roundFirstTry, total, now)
                else -> null
            },
        )
    }

    /** The saved round and its level, if there is one that can still be finished. */
    fun resumable(profile: Profile): Pair<Skill, ActiveRound>? {
        val active = profile.activeRound ?: return null
        val skill = Curriculum.skill(active.skillId) ?: return null
        val valid = if (Adventures.validRound(active.adventureId, skill.id)) active.done in 0..active.total
            else active.done in 1 until active.total
        return if (active.total > 0 && valid) skill to active else null
    }

    /**
     * Stars, level, day and goal for a finished round. When the answers were already saved one by one
     * with [applyAnswer], [answersCounted] keeps them from being counted twice.
     */
    fun applyRound(
        profile: Profile,
        skill: Skill,
        firstTry: Int,
        total: Int,
        seconds: Int,
        today: Long,
        dailyGoal: Int,
        now: Long,
        answersCounted: Boolean = false,
    ): RoundOutcome {
        val stars = stars(firstTry, total)
        val old = profile.skills[skill.id] ?: SkillStats()
        val updatedSkill = old.copy(
            bestStars = max(old.bestStars, stars),
            plays = old.plays + 1,
            answered = old.answered + if (answersCounted) 0 else total,
            firstTry = old.firstTry + if (answersCounted) 0 else firstTry,
            lastPlayed = now,
        )
        val base = profile.copy(
            skills = profile.skills + (skill.id to updatedSkill),
            lastSubject = skill.subject,
            activeRound = null,
        )
        return finish(profile, base, stars, firstTry, total, seconds, today, dailyGoal, countAnswers = !answersCounted)
    }

    /** Enough answers to trust the numbers, and a first-try rate that says «practise this». */
    const val REVIEW_MIN_ANSWERED = 6
    const val REVIEW_BELOW = 0.8f

    /** Levels in [subject] the child has practised but still often gets wrong, weakest first. */
    fun weakSkills(profile: Profile, subject: Subject, max: Int = 3): List<Skill> =
        Curriculum.skills(subject)
            .mapNotNull { skill ->
                val stats = profile.skills[skill.id] ?: return@mapNotNull null
                if (stats.answered < REVIEW_MIN_ANSWERED) return@mapNotNull null
                val rate = stats.firstTry.toFloat() / stats.answered
                if (rate >= REVIEW_BELOW) null else skill to rate
            }
            .sortedBy { it.second }
            .take(max)
            .map { it.first }

    /**
     * A finished review round: stars and a round for the day, while the answers were already counted on
     * their own levels. A round that was left elsewhere stays saved.
     */
    fun applyReview(profile: Profile, firstTry: Int, total: Int, today: Long, dailyGoal: Int): RoundOutcome =
        finish(profile, profile, stars(firstTry, total), firstTry, total, 0, today, dailyGoal, countAnswers = false)

    fun toggleFavorite(profile: Profile, skillId: String): Profile =
        profile.copy(favorites = if (skillId in profile.favorites) profile.favorites - skillId else profile.favorites + skillId)

    fun applyRace(
        profile: Profile,
        mode: RaceMode,
        score: Int,
        answered: Int,
        seconds: Int,
        today: Long,
        dailyGoal: Int,
    ): RoundOutcome {
        if (answered == 0) return RoundOutcome(profile, 0, 0, 0, emptyList(), null, false,
            previousBest = profile.raceBest[mode] ?: 0)
        val previous = profile.raceBest[mode] ?: 0
        val record = score > previous
        val stars = raceStars(score)
        val base = profile.copy(raceBest = if (record) profile.raceBest + (mode to score) else profile.raceBest)
        val outcome = finish(profile, base, stars, score, answered, seconds, today, dailyGoal)
        val newRecord = record && score > 0
        val bonus = if (newRecord) Wallet.RECORD_BONUS else 0
        return outcome.copy(
            profile = outcome.profile.copy(nuggets = outcome.profile.nuggets + bonus),
            newRecord = newRecord,
            previousBest = previous,
            nuggets = outcome.nuggets + bonus,
        )
    }

    private fun finish(
        before: Profile,
        base: Profile,
        stars: Int,
        firstTry: Int,
        total: Int,
        seconds: Int,
        today: Long,
        dailyGoal: Int,
        countAnswers: Boolean = true,
    ): RoundOutcome {
        val day = base.today(today)
        val updatedDay = if (countAnswers) {
            day.copy(
                rounds = day.rounds + 1,
                seconds = day.seconds + seconds.coerceIn(0, 60 * 30),
                answered = day.answered + total,
                firstTry = day.firstTry + firstTry,
            )
        } else {
            day.copy(rounds = day.rounds + 1)
        }
        val reachedNow = day.rounds < dailyGoal && updatedDay.rounds >= dailyGoal
        val streak = when {
            !reachedNow -> base.streak
            base.lastGoalDay == today - 1 -> base.streak + 1
            base.lastGoalDay == today -> base.streak
            else -> 1
        }
        val totalStars = base.totalStars + stars
        val days = (base.days + (today to updatedDay)).filterKeys { it > today - KEEP_DAYS }
        val earned = Wallet.roundReward(stars, reachedNow)
        val after = base.copy(
            totalStars = totalStars,
            days = days,
            streak = streak,
            lastGoalDay = if (reachedNow) today else base.lastGoalDay,
            nuggets = base.nuggets + earned,
        )
        val cardsBefore = SpaceCards.unlockedCount(before.totalStars)
        val cardsAfter = SpaceCards.unlockedCount(totalStars)
        val rankBefore = rank(before.totalStars)
        val rankAfter = rank(totalStars)
        return RoundOutcome(
            profile = after,
            stars = stars,
            firstTry = firstTry,
            total = total,
            newCards = SpaceCards.all.subList(cardsBefore, cardsAfter),
            newRank = rankAfter.takeIf { it != rankBefore },
            goalReachedNow = reachedNow,
            nuggets = earned,
        )
    }
}
