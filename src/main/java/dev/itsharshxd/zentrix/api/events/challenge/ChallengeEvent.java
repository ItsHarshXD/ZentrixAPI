package dev.itsharshxd.zentrix.api.events.challenge;

import dev.itsharshxd.zentrix.api.challenge.ChallengeDefinition;
import dev.itsharshxd.zentrix.api.events.ZentrixEvent;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * Something that happened to one player's progress on one challenge of the current sets. Every
 * challenge event fires on the main thread, and only while a listener of it is registered.
 *
 * @since 1.17.0
 */
public abstract class ChallengeEvent extends ZentrixEvent {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID playerId;
    private final ChallengeDefinition challenge;

    protected ChallengeEvent(@NotNull UUID playerId, @NotNull ChallengeDefinition challenge) {
        super(false);
        this.playerId = Objects.requireNonNull(playerId, "playerId");
        this.challenge = Objects.requireNonNull(challenge, "challenge");
    }

    @NotNull
    public UUID getPlayerId() {
        return playerId;
    }

    /** The player, while online. */
    @NotNull
    public Optional<Player> getPlayer() {
        return Optional.ofNullable(Bukkit.getPlayer(playerId));
    }

    @NotNull
    public ChallengeDefinition getChallenge() {
        return challenge;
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
