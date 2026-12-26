package dev.itsharshxd.zentrix.api.challenge;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * One reward being granted.
 *
 * @param playerId   who receives it
 * @param value      the value configured for it
 * @param multiplier what a {@linkplain RewardType#scalable() scalable} reward is multiplied by; 1 otherwise
 * @param source     what it is for: {@code challenge:<id>}, {@code set:<id>}, {@code track:<level>},
 *                   {@code premium-track:<level>} or {@code streak:<days>}
 * @since 1.17.0
 */
public record RewardContext(@NotNull UUID playerId, @NotNull Object value, double multiplier,
                            @NotNull String source) {

    public RewardContext {
        Objects.requireNonNull(playerId, "playerId");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(source, "source");
    }

    /** The player, while online. */
    @NotNull
    public Optional<Player> player() {
        return Optional.ofNullable(Bukkit.getPlayer(playerId));
    }

    /** The value as text. */
    @NotNull
    public String text() {
        return String.valueOf(value);
    }

    /** The value as a number, or {@code fallback} when it is not one. */
    public double number(double fallback) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        try {
            return Double.parseDouble(String.valueOf(value).trim());
        } catch (NumberFormatException notNumber) {
            return fallback;
        }
    }

    /** The challenge ID the reward is for, or null for a finished set, a milestone or a streak. */
    @Nullable
    public String challengeId() {
        return source.startsWith("challenge:") ? source.substring("challenge:".length()) : null;
    }
}
