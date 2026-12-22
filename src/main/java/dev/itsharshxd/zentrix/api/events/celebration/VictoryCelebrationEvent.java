package dev.itsharshxd.zentrix.api.events.celebration;

import dev.itsharshxd.zentrix.api.events.victory.VictoryEffectEvent;
import dev.itsharshxd.zentrix.api.game.ZentrixGame;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * The former name of {@link VictoryEffectEvent}. Listeners of it are still called, for the same
 * event object as listeners of the new one, and may change it the same way.
 *
 * @since 1.8.0
 * @deprecated since 1.17.0, listen to {@link VictoryEffectEvent}
 */
@Deprecated(since = "1.17.0")
public final class VictoryCelebrationEvent extends VictoryEffectEvent {

    public VictoryCelebrationEvent(
            @NotNull ZentrixGame game,
            @NotNull Map<UUID, String> celebrations,
            @NotNull Set<UUID> winningTeam,
            @NotNull Predicate<String> exists) {
        super(game, celebrations, winningTeam, exists);
    }

    /**
     * The victory effect each winner will play, by winner; a read-only view.
     *
     * @deprecated since 1.17.0, use {@link #getVictoryEffects()}
     */
    @Deprecated(since = "1.17.0")
    @NotNull
    public Map<UUID, String> getCelebrations() {
        return getVictoryEffects();
    }

    /**
     * Gives a winner another victory effect.
     *
     * @throws IllegalArgumentException when the player plays none in this match, or no victory
     *                                  effect with that ID exists
     * @deprecated since 1.17.0, use {@link #setVictoryEffect(UUID, String)}
     */
    @Deprecated(since = "1.17.0")
    public void setCelebration(@NotNull UUID winnerId, @NotNull String celebrationId) {
        setVictoryEffect(winnerId, celebrationId);
    }

    /** The handlers of {@link VictoryEffectEvent}, which this event shares. */
    @NotNull
    public static HandlerList getHandlerList() {
        return VictoryEffectEvent.getHandlerList();
    }
}
