package dev.itsharshxd.zentrix.api.challenge;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.jetbrains.annotations.NotNull;

/**
 * Whether, and how, a challenge is drawn into the {@linkplain RotationType rotations}.
 *
 * <p>Each rotation has a weight: {@code 0} keeps the challenge out of it, a higher weight makes it
 * likelier to be drawn. A lifetime challenge in rotation counts only the progress made while it is
 * drawn, up to {@link #getAmount()}; a match challenge in rotation is complete once it is done in
 * one match during the period. Rewards left empty come from the rotation's defaults for the
 * challenge's difficulty.
 *
 * @since 1.17.0
 */
public final class ChallengeRotation {

    /** Never drawn into any rotation. */
    public static final ChallengeRotation NONE = builder().build();

    private final Map<RotationType, Integer> weights;
    private final double amount;
    private final List<ChallengeReward> rewards;

    private ChallengeRotation(Builder builder) {
        this.weights = java.util.Collections.unmodifiableMap(new LinkedHashMap<>(builder.weights));
        this.amount = builder.amount;
        this.rewards = List.copyOf(builder.rewards);
    }

    @NotNull
    public static Builder builder() {
        return new Builder();
    }

    /** The weight in a rotation; {@code 0} when the challenge is not drawn into it. */
    public int getWeight(@NotNull RotationType type) {
        return weights.getOrDefault(type, 0);
    }

    /** Every rotation the challenge has a weight in, custom ones included, by rotation. */
    @NotNull
    public Map<RotationType, Integer> getWeights() {
        return weights;
    }

    /** Whether the challenge can be drawn into any rotation. */
    public boolean isRotated() {
        return weights.values().stream().anyMatch(weight -> weight > 0);
    }

    /**
     * How much progress a lifetime challenge needs while drawn; {@code 0} to use its first tier's
     * amount, or its objective's.
     */
    public double getAmount() {
        return amount;
    }

    /** What completing the challenge in rotation grants; empty for the rotation's defaults. */
    @NotNull
    public List<ChallengeReward> getRewards() {
        return rewards;
    }

    @NotNull
    public Builder toBuilder() {
        Builder builder = new Builder();
        builder.weights.putAll(weights);
        builder.amount = amount;
        builder.rewards.addAll(rewards);
        return builder;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ChallengeRotation that)) return false;
        return Double.compare(amount, that.amount) == 0 && weights.equals(that.weights) && rewards.equals(that.rewards);
    }

    @Override
    public int hashCode() {
        return Objects.hash(weights, amount, rewards);
    }

    /** Builds rotation settings. */
    public static final class Builder {
        private final Map<RotationType, Integer> weights = new LinkedHashMap<>();
        private double amount;
        private final java.util.ArrayList<ChallengeReward> rewards = new java.util.ArrayList<>();

        private Builder() {
        }

        /** The weight in one rotation; {@code 0} keeps the challenge out of it. */
        @NotNull
        public Builder weight(@NotNull RotationType type, int weight) {
            if (weight < 0) {
                throw new IllegalArgumentException("A rotation weight cannot be negative: " + weight);
            }
            weights.put(Objects.requireNonNull(type, "type"), weight);
            return this;
        }

        /** How much progress a lifetime challenge needs while drawn; {@code 0} for its first tier's. */
        @NotNull
        public Builder amount(double amount) {
            if (amount < 0 || Double.isNaN(amount) || Double.isInfinite(amount)) {
                throw new IllegalArgumentException("A rotation amount cannot be negative: " + amount);
            }
            this.amount = amount;
            return this;
        }

        /** Rewards for completing it while drawn, in place of the rotation's defaults. */
        @NotNull
        public Builder rewards(@NotNull List<ChallengeReward> rewards) {
            this.rewards.clear();
            this.rewards.addAll(rewards);
            return this;
        }

        @NotNull
        public ChallengeRotation build() {
            return new ChallengeRotation(this);
        }
    }
}
