package dev.itsharshxd.zentrix.api.events.challenge;

import dev.itsharshxd.zentrix.api.events.ZentrixEvent;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * Called after Challenge Points took a player to a higher Challenge Level. Observe only; the
 * Rewards Track's milestones are claimed separately.
 *
 * @since 1.17.0
 */
public final class ChallengeLevelUpEvent extends ZentrixEvent {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID playerId;
    private final int oldLevel;
    private final int newLevel;

    public ChallengeLevelUpEvent(@NotNull UUID playerId, int oldLevel, int newLevel) {
        super(false);
        this.playerId = Objects.requireNonNull(playerId, "playerId");
        this.oldLevel = oldLevel;
        this.newLevel = newLevel;
    }

    @NotNull
    public UUID getPlayerId() {
        return playerId;
    }

    @NotNull
    public Optional<Player> getPlayer() {
        return Optional.ofNullable(Bukkit.getPlayer(playerId));
    }

    public int getOldLevel() {
        return oldLevel;
    }

    public int getNewLevel() {
        return newLevel;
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
