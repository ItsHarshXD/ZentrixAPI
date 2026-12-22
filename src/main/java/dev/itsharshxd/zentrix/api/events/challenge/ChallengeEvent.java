package dev.itsharshxd.zentrix.api.events.challenge;

import dev.itsharshxd.zentrix.api.challenge.ChallengeDefinition;
import dev.itsharshxd.zentrix.api.challenge.RotationType;
import dev.itsharshxd.zentrix.api.events.ZentrixEvent;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Something that happened to one player's progress on one challenge, in the catalog or in a
 * rotation slot. Every challenge event fires on the main thread, and only while a listener of it is
 * registered.
 *
 * @since 1.17.0
 */
public abstract class ChallengeEvent extends ZentrixEvent {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID playerId;
    private final ChallengeDefinition challenge;
    private final RotationType rotation;

    protected ChallengeEvent(@NotNull UUID playerId, @NotNull ChallengeDefinition challenge,
                             @Nullable RotationType rotation) {
        super(false);
        this.playerId = Objects.requireNonNull(playerId, "playerId");
        this.challenge = Objects.requireNonNull(challenge, "challenge");
        this.rotation = rotation;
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

    /**
     * The rotation whose slot this is about, or empty for the catalog challenge itself. One
     * trigger can progress both, each with its own event.
     */
    @NotNull
    public Optional<RotationType> getRotation() {
        return Optional.ofNullable(rotation);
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
