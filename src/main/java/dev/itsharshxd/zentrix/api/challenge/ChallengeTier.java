package dev.itsharshxd.zentrix.api.challenge;

import java.util.List;
import org.jetbrains.annotations.NotNull;

/**
 * One tier of a {@link ChallengeScope#SET} challenge: the total the objective must reach before
 * the set changes, and what reaching it grants. Tiers are ordered by amount, lowest first, and
 * complete one after another as the same progress grows.
 *
 * @param amount  the progress this tier completes at; higher than the tier before it
 * @param rewards what completing the tier grants
 * @since 1.17.0
 */
public record ChallengeTier(double amount, @NotNull List<ChallengeReward> rewards) {

    public ChallengeTier {
        if (!(amount > 0) || Double.isInfinite(amount)) {
            throw new IllegalArgumentException("A tier's amount must be positive: " + amount);
        }
        rewards = rewards == null ? List.of() : List.copyOf(rewards);
    }

    /** A tier at an amount with rewards. */
    @NotNull
    public static ChallengeTier of(double amount, @NotNull ChallengeReward... rewards) {
        return new ChallengeTier(amount, List.of(rewards));
    }
}
