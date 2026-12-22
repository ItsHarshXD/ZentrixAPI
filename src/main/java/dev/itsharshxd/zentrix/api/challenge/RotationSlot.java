package dev.itsharshxd.zentrix.api.challenge;

import java.util.Objects;
import org.jetbrains.annotations.NotNull;

/**
 * One challenge of a player's current daily, weekly or featured set.
 *
 * @param type        the rotation
 * @param index       the slot's position in the set, from 0
 * @param challengeId the catalog challenge drawn into the slot
 * @param value       the progress made in the slot this period
 * @param target      the progress that completes the slot
 * @param completed   whether the slot is completed
 * @param claimed     whether its rewards were granted
 * @since 1.17.0
 */
public record RotationSlot(@NotNull RotationType type, int index, @NotNull String challengeId, double value,
                           double target, boolean completed, boolean claimed) {

    public RotationSlot {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(challengeId, "challengeId");
    }

    /** Whether the slot is completed and its rewards wait to be claimed. */
    public boolean isClaimable() {
        return completed && !claimed;
    }
}
