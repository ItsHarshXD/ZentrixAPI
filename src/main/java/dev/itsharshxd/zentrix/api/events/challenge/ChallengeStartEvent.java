package dev.itsharshxd.zentrix.api.events.challenge;

import dev.itsharshxd.zentrix.api.challenge.ChallengeDefinition;
import dev.itsharshxd.zentrix.api.challenge.RotationType;
import java.util.UUID;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Called after a player's first progress on a challenge: the first ever for a lifetime challenge
 * or a rotation slot, the first in this match for a match challenge. Observe only.
 *
 * @since 1.17.0
 */
public final class ChallengeStartEvent extends ChallengeEvent {

    private static final HandlerList HANDLERS = new HandlerList();

    public ChallengeStartEvent(@NotNull UUID playerId, @NotNull ChallengeDefinition challenge,
                               @Nullable RotationType rotation) {
        super(playerId, challenge, rotation);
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
