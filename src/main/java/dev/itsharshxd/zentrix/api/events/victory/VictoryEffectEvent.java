package dev.itsharshxd.zentrix.api.events.victory;

import dev.itsharshxd.zentrix.api.events.ZentrixGameEvent;
import dev.itsharshxd.zentrix.api.game.ZentrixGame;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a won match is about to play its victory effects, with the one each winner will play.
 *
 * <p>{@link #getVictoryEffects()} maps every winner still in the match to the ID of the victory
 * effect they will play - their own choice or the server's default. Listeners may give a winner
 * another existing one through {@link #setVictoryEffect(UUID, String)} or leave a winner without
 * one through {@link #removeWinner(UUID)}; winners cannot be added. Cancelling plays none at all.
 * The win announcement and the match's restart are not affected either way.
 *
 * <p>Main thread; only fired while a listener is registered.
 *
 * <p>Replaces {@code VictoryCelebrationEvent}. Listeners of either are called for the same event
 * object, in the order of their priorities, so each sees what the others changed. Not meant to be
 * extended by addons.
 *
 * @since 1.17.0
 */
public class VictoryEffectEvent extends ZentrixGameEvent implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Set<UUID> winningTeam;
    private final Map<UUID, String> victoryEffects;
    private final Predicate<String> exists;
    private boolean cancelled;

    public VictoryEffectEvent(
            @NotNull ZentrixGame game,
            @NotNull Map<UUID, String> victoryEffects,
            @NotNull Set<UUID> winningTeam,
            @NotNull Predicate<String> exists) {
        super(game);
        this.victoryEffects = new LinkedHashMap<>(victoryEffects);
        this.winningTeam = Set.copyOf(winningTeam);
        this.exists = Objects.requireNonNull(exists, "exists");
    }

    /** The victory effect each winner will play, by winner; a read-only view. */
    @NotNull
    public Map<UUID, String> getVictoryEffects() {
        return Collections.unmodifiableMap(victoryEffects);
    }

    /**
     * Gives a winner another victory effect.
     *
     * @throws IllegalArgumentException when the player plays none in this match, or no victory
     *                                  effect with that ID exists
     */
    public void setVictoryEffect(@NotNull UUID winnerId, @NotNull String victoryEffectId) {
        if (!victoryEffects.containsKey(winnerId)) {
            throw new IllegalArgumentException(winnerId + " plays no victory effect in this match");
        }
        if (!exists.test(victoryEffectId)) {
            throw new IllegalArgumentException("Unknown victory effect: " + victoryEffectId);
        }
        victoryEffects.put(winnerId, victoryEffectId);
    }

    /**
     * Leaves a winner without a victory effect.
     *
     * @return whether they would have played one
     */
    public boolean removeWinner(@NotNull UUID winnerId) {
        return victoryEffects.remove(winnerId) != null;
    }

    /** The winning team, including members who fell before the win. */
    @NotNull
    public Set<UUID> getWinningTeam() {
        return winningTeam;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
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
