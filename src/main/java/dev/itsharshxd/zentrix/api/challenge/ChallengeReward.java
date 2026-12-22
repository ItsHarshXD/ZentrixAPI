package dev.itsharshxd.zentrix.api.challenge;

import java.util.Locale;
import java.util.Objects;
import org.jetbrains.annotations.NotNull;

/**
 * One reward a challenge, tier, milestone or rotation slot grants: a {@linkplain RewardType reward
 * type} and the value configured for it.
 *
 * <p>Built-in types and the values they take, as written in YAML:
 * <ul>
 *   <li>{@code points}: Challenge Points, a whole number;</li>
 *   <li>{@code currency}: Zentrix currency, a number;</li>
 *   <li>{@code cosmetic}: {@code <type>:<id>} or {@code <type>:<id>:<duration>}, such as
 *       {@code gliders:phoenix} or {@code victory-effects:fireworks:7d};</li>
 *   <li>{@code perk-boost}: {@code <perk>:<amount>:<duration>}, such as
 *       {@code party.max-size:2:1d};</li>
 *   <li>{@code item}: {@code <item>} or {@code <item>:<amount>}, any item Zentrix can resolve;</li>
 *   <li>{@code command}: a console command, {@code {player}} replaced by the player's name;</li>
 *   <li>{@code player-command}: a command the player runs;</li>
 *   <li>{@code permission}: a permission node, granted through the server's permission command;</li>
 *   <li>{@code message}: a chat line for the player.</li>
 * </ul>
 *
 * @param type  the reward type's key, such as {@code currency} or {@code myaddon:gems}
 * @param value the configured value: a string, number, boolean, list or map
 * @since 1.17.0
 */
public record ChallengeReward(@NotNull String type, @NotNull Object value) {

    public ChallengeReward {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(value, "value");
        type = type.trim().toLowerCase(Locale.ROOT);
        if (type.isEmpty()) {
            throw new IllegalArgumentException("A reward needs a type");
        }
    }

    /** A reward of a type with a value, such as {@code ChallengeReward.of("currency", 150)}. */
    @NotNull
    public static ChallengeReward of(@NotNull String type, @NotNull Object value) {
        return new ChallengeReward(type, value);
    }

    /** Challenge Points. */
    @NotNull
    public static ChallengeReward points(int points) {
        return new ChallengeReward("points", points);
    }

    /** Zentrix currency. */
    @NotNull
    public static ChallengeReward currency(double amount) {
        return new ChallengeReward("currency", amount);
    }

    /** A console command; {@code {player}} is replaced by the player's name. */
    @NotNull
    public static ChallengeReward command(@NotNull String command) {
        return new ChallengeReward("command", command);
    }
}
