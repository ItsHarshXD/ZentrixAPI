package dev.itsharshxd.zentrix.api.challenge;

import java.util.Objects;
import java.util.UUID;
import org.jetbrains.annotations.NotNull;

/**
 * A player's standing in the challenge system.
 *
 * @param playerId           the player
 * @param points             Challenge Points earned
 * @param level              the Challenge Level those points reach, from 1
 * @param pointsIntoLevel    points earned since reaching the current level
 * @param pointsForNextLevel points the next level needs on top of the current one's; 0 at the highest level
 * @param completed          catalog challenges completed in full
 * @param total              enabled catalog challenges
 * @param streak             days in a row every daily challenge was completed, still running
 * @param bestStreak         the longest such streak
 * @param streakFreezes      streak freezes held, each covering one missed day
 * @since 1.17.0
 */
public record ChallengeProfile(@NotNull UUID playerId, int points, int level, int pointsIntoLevel,
                               int pointsForNextLevel, int completed, int total, int streak, int bestStreak,
                               int streakFreezes) {

    public ChallengeProfile {
        Objects.requireNonNull(playerId, "playerId");
    }
}
