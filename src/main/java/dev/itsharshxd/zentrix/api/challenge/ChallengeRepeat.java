package dev.itsharshxd.zentrix.api.challenge;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.jetbrains.annotations.NotNull;

/**
 * Whether an untiered challenge can be completed again, as a repeatable bounty. Once a completion
 * is claimed and the cooldown has passed, the challenge starts over; each completion after the
 * first grants {@link #getRewards()}, or the challenge's own rewards when that is empty.
 *
 * <pre>{@code
 * repeat:
 *   cooldown: 1d
 *   max: 5          # completions after the first; -1 for no limit
 *   rewards: { currency: 50 }
 * }</pre>
 *
 * @since 1.17.0
 */
public final class ChallengeRepeat {

    /** Completed once, never again. */
    public static final ChallengeRepeat NEVER = new ChallengeRepeat(false, Duration.ZERO, 0, List.of());

    private final boolean enabled;
    private final Duration cooldown;
    private final int max;
    private final List<ChallengeReward> rewards;

    private ChallengeRepeat(boolean enabled, Duration cooldown, int max, List<ChallengeReward> rewards) {
        this.enabled = enabled;
        this.cooldown = cooldown;
        this.max = max;
        this.rewards = List.copyOf(rewards);
    }

    /**
     * A repeatable challenge.
     *
     * @param cooldown how long after a completion it starts over; zero for at once
     * @param max      completions after the first, or {@code -1} for no limit
     * @param rewards  what each repeat grants; empty for the challenge's own rewards
     */
    @NotNull
    public static ChallengeRepeat of(@NotNull Duration cooldown, int max, @NotNull List<ChallengeReward> rewards) {
        Objects.requireNonNull(cooldown, "cooldown");
        if (cooldown.isNegative()) {
            throw new IllegalArgumentException("A repeat cooldown cannot be negative: " + cooldown);
        }
        if (max < -1 || max == 0) {
            throw new IllegalArgumentException("A repeat max is -1 or 1 or more: " + max);
        }
        return new ChallengeRepeat(true, cooldown, max, new ArrayList<>(rewards));
    }

    public boolean isEnabled() {
        return enabled;
    }

    @NotNull
    public Duration getCooldown() {
        return cooldown;
    }

    /** Completions allowed after the first, or {@code -1} for no limit. */
    public int getMax() {
        return max;
    }

    /** What each repeat grants; empty for the challenge's own rewards. */
    @NotNull
    public List<ChallengeReward> getRewards() {
        return rewards;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ChallengeRepeat that)) return false;
        return enabled == that.enabled && max == that.max && cooldown.equals(that.cooldown)
                && rewards.equals(that.rewards);
    }

    @Override
    public int hashCode() {
        return Objects.hash(enabled, cooldown, max, rewards);
    }
}
