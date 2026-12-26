package dev.itsharshxd.zentrix.api.challenge;

import java.util.Objects;
import org.jetbrains.annotations.NotNull;

/**
 * Where one player stands on one challenge of the current sets.
 *
 * <p>What {@link #value()} counts depends on the {@linkplain ChallengeScope scope}: for a
 * {@link ChallengeScope#SET} challenge the total since the set began; for a
 * {@link ChallengeScope#MATCH} one the progress in the match the player is in now, or {@code 0}
 * outside one; for the others how many matches or days the objective was reached in, with the
 * progress of the match the player is in now apart in {@link #matchValue()}.
 *
 * @param challengeId    the challenge
 * @param value          the progress towards the next tier
 * @param target         the progress the next tier completes at; the last tier's once all are done
 * @param tiersCompleted tiers completed so far
 * @param tiersClaimed   tiers whose rewards were granted; less than completed while some wait to be claimed
 * @param tierCount      tiers the challenge has, {@code 1} when untiered
 * @param failed         whether a fail rule ended the challenge for the current match
 * @param completedAt    when the last tier was completed, in epoch milliseconds; {@code 0} when never
 * @param matchValue     the progress towards the objective in the current match; {@code 0} outside one
 *                       and for a {@link ChallengeScope#SET} challenge
 * @param matchTarget    what the objective needs within one match; {@code 0} for a
 *                       {@link ChallengeScope#SET} challenge
 * @since 1.17.0
 */
public record ChallengeProgress(@NotNull String challengeId, double value, double target, int tiersCompleted,
                                int tiersClaimed, int tierCount, boolean failed, long completedAt, double matchValue,
                                double matchTarget) {

    public ChallengeProgress {
        Objects.requireNonNull(challengeId, "challengeId");
    }

    /** Whether every tier is completed. */
    public boolean isCompleted() {
        return tiersCompleted >= tierCount;
    }

    /** Whether some completed tier's rewards wait to be claimed. */
    public boolean isClaimable() {
        return tiersClaimed < tiersCompleted;
    }

    /** Whether any progress was made, in the current match included, or any tier completed. */
    public boolean isStarted() {
        return value > 0 || matchValue > 0 || tiersCompleted > 0;
    }

    /** The progress towards the next tier as a fraction from 0 to 1; 1 once completed. */
    public double fraction() {
        if (isCompleted()) {
            return 1.0D;
        }
        return target <= 0 ? 0.0D : Math.max(0.0D, Math.min(1.0D, value / target));
    }
}
