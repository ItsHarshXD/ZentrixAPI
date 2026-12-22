package dev.itsharshxd.zentrix.api.events.challenge;

import dev.itsharshxd.zentrix.api.challenge.ChallengeDefinition;
import dev.itsharshxd.zentrix.api.challenge.ObjectiveTrigger;
import dev.itsharshxd.zentrix.api.challenge.RotationType;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Called before progress is added to a challenge or a rotation slot. Cancel it to count nothing;
 * change the amount to count more or less. Progress that reaches the target completes it.
 *
 * <p>For objectives that keep the best single value, the amount is how much the best grew; for
 * distinct objectives it is {@code 1} per new value. In a combined or sequenced match challenge
 * each step reports its own progress, against its own target.
 *
 * @since 1.17.0
 */
public final class ChallengeProgressEvent extends ChallengeEvent implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    /** Why progress is added. */
    public enum Cause {
        /** A trigger met the objective: something the player did, or an addon's trigger. */
        TRIGGER,
        /** An addon called {@code ChallengeService#addProgress} or {@code #setProgress}. */
        API,
        /** An administrator's command or menu. */
        ADMIN
    }

    private final Cause cause;
    private final ObjectiveTrigger trigger;
    private final double current;
    private final double target;
    private double amount;
    private boolean cancelled;

    public ChallengeProgressEvent(@NotNull UUID playerId, @NotNull ChallengeDefinition challenge,
                                  @Nullable RotationType rotation, @NotNull Cause cause,
                                  @Nullable ObjectiveTrigger trigger, double current, double target,
                                  double amount) {
        super(playerId, challenge, rotation);
        this.cause = Objects.requireNonNull(cause, "cause");
        this.trigger = trigger;
        this.current = current;
        this.target = target;
        this.amount = amount;
    }

    @NotNull
    public Cause getCause() {
        return cause;
    }

    /** The trigger behind it, for an addon's own triggers; empty for Zentrix's and for other causes. */
    @NotNull
    public Optional<ObjectiveTrigger> getTrigger() {
        return Optional.ofNullable(trigger);
    }

    /** The progress before this change. */
    public double getCurrent() {
        return current;
    }

    /** The progress that completes the challenge's next tier, or the slot. */
    public double getTarget() {
        return target;
    }

    /** The progress about to be added. */
    public double getAmount() {
        return amount;
    }

    /** Changes the progress about to be added; zero or more. */
    public void setAmount(double amount) {
        if (!(amount >= 0) || Double.isInfinite(amount)) {
            throw new IllegalArgumentException("The amount must be zero or more: " + amount);
        }
        this.amount = amount;
    }

    /** Whether this progress reaches the target. */
    public boolean completes() {
        return current + amount >= target;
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
