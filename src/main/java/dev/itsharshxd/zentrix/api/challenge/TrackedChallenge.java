package dev.itsharshxd.zentrix.api.challenge;

import java.util.Objects;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A challenge a player tracks in their action bar during a match: in Browse, or in one of their
 * rotation slots, which keeps its own progress apart from Browse.
 *
 * @param rotation    the rotation whose slot is tracked, or null for the challenge in Browse
 * @param challengeId the catalog challenge
 * @param auto        whether auto-track chose it rather than the player; the player's own choices
 *                    always take its place
 * @since 1.17.0
 */
public record TrackedChallenge(@Nullable RotationType rotation, @NotNull String challengeId, boolean auto) {

    public TrackedChallenge {
        Objects.requireNonNull(challengeId, "challengeId");
    }
}
