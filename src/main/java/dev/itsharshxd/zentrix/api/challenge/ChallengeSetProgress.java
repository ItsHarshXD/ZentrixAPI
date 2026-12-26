package dev.itsharshxd.zentrix.api.challenge;

import java.util.List;
import java.util.Objects;
import org.jetbrains.annotations.NotNull;

/**
 * Where one player stands on the current challenges of a set.
 *
 * @param setId      the set
 * @param challenges their progress on each of its challenges, in the set's order
 * @param completed  how many of them they completed
 * @param rewarded   whether they earned the set's completion rewards
 * @since 1.17.0
 */
public record ChallengeSetProgress(@NotNull String setId, @NotNull List<ChallengeProgress> challenges, int completed,
                                   boolean rewarded) {

    public ChallengeSetProgress {
        Objects.requireNonNull(setId, "setId");
        challenges = List.copyOf(challenges);
    }

    /** Whether every challenge in the set is completed; false for a set holding none. */
    public boolean isCompleted() {
        return !challenges.isEmpty() && completed >= challenges.size();
    }
}
