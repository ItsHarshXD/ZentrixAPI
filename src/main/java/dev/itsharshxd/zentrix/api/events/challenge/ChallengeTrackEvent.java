package dev.itsharshxd.zentrix.api.events.challenge;

import dev.itsharshxd.zentrix.api.challenge.ChallengeDefinition;
import dev.itsharshxd.zentrix.api.challenge.RotationType;
import java.util.Objects;
import java.util.UUID;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Called after a player starts or stops tracking a challenge in their action bar: by their own
 * click, by auto-track, or through {@code ChallengeService#track} and {@code #untrack}. Observe only.
 *
 * <p>A challenge completed for good, or gone from where it was tracked - a slot whose set moved
 * on, a deleted challenge - stops being tracked without this event.
 *
 * @since 1.17.0
 */
public final class ChallengeTrackEvent extends ChallengeEvent {

    private static final HandlerList HANDLERS = new HandlerList();

    /** What started or stopped the tracking. */
    public enum Cause {
        /** The player, in {@code /challenges}. */
        PLAYER,
        /** Auto-track, filling empty slots as a match starts or letting go of what will not move in it. */
        AUTO,
        /** An addon, through {@code ChallengeService#track} or {@code #untrack}. */
        API
    }

    private final boolean tracking;
    private final boolean auto;
    private final Cause cause;

    /**
     * @param tracking true when the player started tracking it, false when they stopped
     * @param auto     whether the tracking was auto-track's rather than the player's own
     */
    public ChallengeTrackEvent(@NotNull UUID playerId, @NotNull ChallengeDefinition challenge,
                               @Nullable RotationType rotation, boolean tracking, boolean auto,
                               @NotNull Cause cause) {
        super(playerId, challenge, rotation);
        this.tracking = tracking;
        this.auto = auto;
        this.cause = Objects.requireNonNull(cause, "cause");
    }

    /** True when the player started tracking the challenge, false when they stopped. */
    public boolean isTracking() {
        return tracking;
    }

    /** Whether the tracking started or stopped was auto-track's rather than the player's own. */
    public boolean isAuto() {
        return auto;
    }

    @NotNull
    public Cause getCause() {
        return cause;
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
