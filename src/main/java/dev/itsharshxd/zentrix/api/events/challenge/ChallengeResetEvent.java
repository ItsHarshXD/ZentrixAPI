package dev.itsharshxd.zentrix.api.events.challenge;

import dev.itsharshxd.zentrix.api.challenge.ChallengeDefinition;
import dev.itsharshxd.zentrix.api.events.ZentrixEvent;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Called before a player's progress is cleared: one challenge, or everything they have in the
 * challenge system. The player may be offline. Cancel it to keep the progress.
 *
 * <p>A set changing and progress within a match starting again with the next are part of how
 * challenges work and do not fire this event.
 *
 * @since 1.17.0
 */
public final class ChallengeResetEvent extends ZentrixEvent implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    /** Who asked for the reset. */
    public enum Cause {
        /** An administrator's command or menu. */
        ADMIN,
        /** An addon, through {@code ChallengeService#reset} or {@code #resetAll}. */
        API
    }

    private final UUID playerId;
    private final ChallengeDefinition challenge;
    private final Cause cause;
    private boolean cancelled;

    /** @param challenge the challenge reset, or null when everything is */
    public ChallengeResetEvent(@NotNull UUID playerId, @Nullable ChallengeDefinition challenge,
                               @NotNull Cause cause) {
        super(false);
        this.playerId = Objects.requireNonNull(playerId, "playerId");
        this.challenge = challenge;
        this.cause = Objects.requireNonNull(cause, "cause");
    }

    @NotNull
    public UUID getPlayerId() {
        return playerId;
    }

    /** The challenge reset, or empty when everything is. */
    @NotNull
    public Optional<ChallengeDefinition> getChallenge() {
        return Optional.ofNullable(challenge);
    }

    public boolean isEverything() {
        return challenge == null;
    }

    @NotNull
    public Cause getCause() {
        return cause;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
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
