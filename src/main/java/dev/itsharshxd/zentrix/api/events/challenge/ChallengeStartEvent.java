package dev.itsharshxd.zentrix.api.events.challenge;

import dev.itsharshxd.zentrix.api.challenge.ChallengeDefinition;
import java.util.UUID;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * Called after a player's first progress on a challenge: the first since its set began for a
 * {@link dev.itsharshxd.zentrix.api.challenge.ChallengeScope#SET} challenge, the first in this
 * match for any other. Observe only.
 *
 * @since 1.17.0
 */
public final class ChallengeStartEvent extends ChallengeEvent {

    private static final HandlerList HANDLERS = new HandlerList();

    public ChallengeStartEvent(@NotNull UUID playerId, @NotNull ChallengeDefinition challenge) {
        super(playerId, challenge);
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
