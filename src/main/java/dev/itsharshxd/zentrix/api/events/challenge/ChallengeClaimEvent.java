package dev.itsharshxd.zentrix.api.events.challenge;

import dev.itsharshxd.zentrix.api.challenge.ChallengeDefinition;
import dev.itsharshxd.zentrix.api.challenge.ChallengeReward;
import dev.itsharshxd.zentrix.api.events.ZentrixEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Called before rewards are granted: for a challenge's tier, a finished set, a Rewards Track
 * milestone or a streak. It fires once the claim is known to be owed, before it is recorded;
 * recording it is what keeps anything from being granted twice. Rewards left unclaimed as a set
 * changes are granted on their own, with this event as any other claim.
 *
 * <p>Change {@link #getRewards()} to grant something else, or the multiplier to scale points,
 * currency and other scalable rewards. Cancelling grants nothing and leaves the claim
 * unrecorded, so it can be claimed again later.
 *
 * @since 1.17.0
 */
public final class ChallengeClaimEvent extends ZentrixEvent implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    /** What the rewards are for. */
    public enum Kind {
        /** A challenge's tiers. */
        CHALLENGE,
        /** Finishing every challenge of a set. */
        SET,
        /** A Rewards Track milestone. */
        MILESTONE,
        /** Reaching a daily streak milestone. */
        STREAK
    }

    private final UUID playerId;
    private final Kind kind;
    private final ChallengeDefinition challenge;
    private final String source;
    private final List<ChallengeReward> rewards;
    private double multiplier;
    private boolean cancelled;

    /**
     * @param challenge the challenge, for {@link Kind#CHALLENGE}
     * @param source    what it is for, as {@link dev.itsharshxd.zentrix.api.challenge.RewardContext#source()} names it
     */
    public ChallengeClaimEvent(@NotNull UUID playerId, @NotNull Kind kind, @Nullable ChallengeDefinition challenge,
                               @NotNull String source, @NotNull List<ChallengeReward> rewards, double multiplier) {
        super(false);
        this.playerId = Objects.requireNonNull(playerId, "playerId");
        this.kind = Objects.requireNonNull(kind, "kind");
        this.challenge = challenge;
        this.source = Objects.requireNonNull(source, "source");
        this.rewards = new ArrayList<>(rewards);
        this.multiplier = multiplier;
    }

    @NotNull
    public UUID getPlayerId() {
        return playerId;
    }

    @NotNull
    public Optional<Player> getPlayer() {
        return Optional.ofNullable(Bukkit.getPlayer(playerId));
    }

    @NotNull
    public Kind getKind() {
        return kind;
    }

    /** The challenge, for a challenge's claim. */
    @NotNull
    public Optional<ChallengeDefinition> getChallenge() {
        return Optional.ofNullable(challenge);
    }

    /** What the rewards are for, such as {@code challenge:longshot} or {@code track:10}. */
    @NotNull
    public String getSource() {
        return source;
    }

    /** The rewards about to be granted; change this list to grant something else. */
    @NotNull
    public List<ChallengeReward> getRewards() {
        return rewards;
    }

    /** What scalable rewards are multiplied by: featured, streak, game-type and event bonuses. */
    public double getMultiplier() {
        return multiplier;
    }

    public void setMultiplier(double multiplier) {
        if (!(multiplier >= 0) || Double.isInfinite(multiplier)) {
            throw new IllegalArgumentException("The multiplier must be zero or more: " + multiplier);
        }
        this.multiplier = multiplier;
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
