package dev.itsharshxd.zentrix.api.challenge;

import java.util.Objects;
import java.util.UUID;
import org.jetbrains.annotations.NotNull;

/**
 * A player's standing in the challenge system.
 *
 * @param playerId           the player
 * @param points             Challenge Points earned
 * @param level              the Challenge Level those points reach, from 1; it never resets
 * @param pointsIntoLevel    points earned since reaching the current level
 * @param pointsForNextLevel points the next level needs on top of the current one's; 0 at the highest level
 * @param completed          challenges completed in all, over every set the player has played
 * @param currentCompleted   challenges completed in the current sets
 * @param currentTotal       challenges in the current sets the player gets
 * @param streak             days in a row the player completed a challenge, still running
 * @param bestStreak         the longest such streak
 * @param streakFreezes      streak freezes held, each covering one missed day
 * @since 1.17.0
 */
public record ChallengeProfile(@NotNull UUID playerId, int points, int level, int pointsIntoLevel,
                               int pointsForNextLevel, int completed, int currentCompleted, int currentTotal,
                               int streak, int bestStreak, int streakFreezes) {

    public ChallengeProfile {
        Objects.requireNonNull(playerId, "playerId");
    }
}
