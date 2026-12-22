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
 * @param source     what it is for: {@code challenge:<id>}, {@code daily:<id>}, {@code weekly:<id>},
 *                   {@code featured:<id>}, {@code <custom rotation>:<id>}, {@code track:<level>},
 *                   {@code premium-track:<level>}, {@code mastery:<category>}, {@code streak:<days>}
 *                   or {@code completionist}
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

    /** The challenge ID the reward is for, or null for a milestone, mastery or completionist reward. */
    @Nullable
    public String challengeId() {
        int separator = source.indexOf(':');
        if (separator < 0) {
            return null;
        }
        String kind = source.substring(0, separator);
        return switch (kind) {
            case "track", "premium-track", "mastery", "streak" -> null;
            default -> source.substring(separator + 1);
        };
    }
}
