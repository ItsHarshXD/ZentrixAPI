package dev.itsharshxd.zentrix.api.events.challenge;

import dev.itsharshxd.zentrix.api.challenge.ChallengeDefinition;
import dev.itsharshxd.zentrix.api.challenge.RotationType;
import java.util.UUID;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Called after a player completed a challenge's tier, or a rotation slot, and the completion was
 * stored. Observe only: to change what it grants, listen to {@link ChallengeClaimEvent}, which
 * follows at once when rewards are claimed automatically, or when the player claims them.
 *
 * @since 1.17.0
 */
public final class ChallengeCompleteEvent extends ChallengeEvent {

    private static final HandlerList HANDLERS = new HandlerList();

    private final int tier;
    private final boolean finalTier;
    private final boolean autoClaim;

    /**
     * @param tier      the tier completed, from 1; 1 for an untiered challenge or a slot
     * @param finalTier whether it was the challenge's last tier
     * @param autoClaim whether its rewards are granted at once rather than waiting to be claimed
     */
    public ChallengeCompleteEvent(@NotNull UUID playerId, @NotNull ChallengeDefinition challenge,
                                  @Nullable RotationType rotation, int tier, boolean finalTier, boolean autoClaim) {
        super(playerId, challenge, rotation);
        this.tier = tier;
        this.finalTier = finalTier;
        this.autoClaim = autoClaim;
    }

    /** The tier completed, from 1. */
    public int getTier() {
        return tier;
    }

    /** Whether the challenge is now completed in full. */
    public boolean isFinalTier() {
        return finalTier;
    }

    /** Whether its rewards are granted at once. */
    public boolean isAutoClaim() {
        return autoClaim;
    }

    @NotNull
    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
