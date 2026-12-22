package dev.itsharshxd.zentrix.api.challenge;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * Something a player did that challenges may count: one occurrence of an {@linkplain ObjectiveType
 * objective type}, with how much it was worth and what it was like.
 *
 * <p>Zentrix fires its own triggers. An addon that registered an objective type fires its
 * triggers with {@link ChallengeService#trigger(ObjectiveTrigger)}:
 *
 * <pre>{@code
 * challenges.trigger(ObjectiveTrigger.of(player, "myaddon:zombie_kill")
 *         .attribute("weapon", killer.getInventory().getItemInMainHand().getType().name())
 *         .attribute("baby", zombie.isAdult() ? false : true)
 *         .build());
 * }</pre>
 *
 * <p>Attributes are what conditions compare: {@code weapon: [DIAMOND_SWORD]},
 * {@code baby: true}. Use strings, numbers, booleans, or collections of strings. Names are
 * lowercase, words joined by {@code -}. The match the player is in supplies more of its own,
 * such as {@code game-type}, {@code class}, {@code health} and {@code match-time}; see
 * {@link TriggerContext#getAttribute(String)}.
 *
 * @since 1.17.0
 */
public final class ObjectiveTrigger {

    private final Player player;
    private final String type;
    private final double amount;
    private final Map<String, Object> attributes;

    private ObjectiveTrigger(Builder builder) {
        this.player = builder.player;
        this.type = builder.type;
        this.amount = builder.amount;
        this.attributes = Collections.unmodifiableMap(new LinkedHashMap<>(builder.attributes));
    }

    /** Starts a trigger of an objective type for a player. */
    @NotNull
    public static Builder of(@NotNull Player player, @NotNull String type) {
        return new Builder(player, type);
    }

    @NotNull
    public Player getPlayer() {
        return player;
    }

    @NotNull
    public String getType() {
        return type;
    }

    /** What the occurrence is worth: blocks glided, hearts of damage; {@code 1} for a kill. */
    public double getAmount() {
        return amount;
    }

    /** The attributes the trigger itself carries, without the match's. */
    @NotNull
    public Map<String, Object> getAttributes() {
        return attributes;
    }

    @NotNull
    public Optional<Object> getAttribute(@NotNull String name) {
        return Optional.ofNullable(attributes.get(name.toLowerCase(Locale.ROOT)));
    }

    /** Builds a trigger. */
    public static final class Builder {
        private final Player player;
        private final String type;
        private double amount = 1.0D;
        private final Map<String, Object> attributes = new LinkedHashMap<>();

        private Builder(Player player, String type) {
            this.player = Objects.requireNonNull(player, "player");
            this.type = Objects.requireNonNull(type, "type").trim().toLowerCase(Locale.ROOT);
        }

        /** What the occurrence is worth; default 1. Must be zero or more. */
        @NotNull
        public Builder amount(double amount) {
            if (!(amount >= 0) || Double.isInfinite(amount)) {
                throw new IllegalArgumentException("A trigger's amount must be zero or more: " + amount);
            }
            this.amount = amount;
            return this;
        }

        @NotNull
        public Builder attribute(@NotNull String name, @NotNull Object value) {
            attributes.put(Objects.requireNonNull(name, "name").trim().toLowerCase(Locale.ROOT),
                    Objects.requireNonNull(value, "value"));
            return this;
        }

        @NotNull
        public ObjectiveTrigger build() {
            return new ObjectiveTrigger(this);
        }
    }
}
