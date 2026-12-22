package dev.itsharshxd.zentrix.api.events.challenge;

import dev.itsharshxd.zentrix.api.challenge.ChallengeDefinition;
import java.util.Objects;
import java.util.UUID;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * Called after a fail rule ended a match challenge for a player for the rest of their match, such
 * as eating a golden apple during "No Gapples". The challenge can be tried again next match.
 * Observe only.
 *
 * @since 1.17.0
 */
public final class ChallengeFailEvent extends ChallengeEvent {

    private static final HandlerList HANDLERS = new HandlerList();

    private final String ruleType;

    /** @param ruleType the objective type of the fail rule that matched */
    public ChallengeFailEvent(@NotNull UUID playerId, @NotNull ChallengeDefinition challenge,
                              @NotNull String ruleType) {
        super(playerId, challenge, null);
        this.ruleType = Objects.requireNonNull(ruleType, "ruleType");
    }

    /** The objective type of the fail rule that matched, such as {@code item_consume}. */
    @NotNull
    public String getRuleType() {
        return ruleType;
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
