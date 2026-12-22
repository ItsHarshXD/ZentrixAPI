package dev.itsharshxd.zentrix.api.challenge;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import org.jetbrains.annotations.NotNull;

/**
 * A kind of thing players do that challenges count, such as {@code player_kill} or
 * {@code chest_open}.
 *
 * <p>Zentrix's own types have plain keys. An addon registers its own under its namespace with
 * {@link ChallengeService#registerObjectiveType}, then fires {@link ObjectiveTrigger}s of it;
 * challenges in {@code content/challenges.yml} can use it like any built-in type:
 *
 * <pre>{@code
 * challenges.registerObjectiveType(this, ObjectiveType.of("myaddon:zombie_kill", "Zombie Kills",
 *         "weapon", "baby"));
 * }</pre>
 *
 * @param key         {@code namespace:name} for an addon's type
 * @param displayName how the type reads in menus
 * @param attributes  the attributes its triggers carry, offered as conditions in the editor and
 *                    used to warn about misspelled condition keys
 * @param match       whether its triggers only count inside a match, as nearly every type does;
 *                    {@code false} for one that can happen anywhere
 * @since 1.17.0
 */
public record ObjectiveType(@NotNull String key, @NotNull String displayName, @NotNull Set<String> attributes,
                            boolean match) {

    public ObjectiveType {
        key = Objects.requireNonNull(key, "key").trim().toLowerCase(Locale.ROOT);
        Objects.requireNonNull(displayName, "displayName");
        attributes = Set.copyOf(attributes);
    }

    /** A type counted inside matches, carrying the attributes named. */
    @NotNull
    public static ObjectiveType of(@NotNull String key, @NotNull String displayName, @NotNull String... attributes) {
        return new ObjectiveType(key, displayName, new LinkedHashSet<>(List.of(attributes)), true);
    }

    /** A type whose triggers count anywhere, not only in a match. */
    @NotNull
    public static ObjectiveType anywhere(@NotNull String key, @NotNull String displayName,
                                         @NotNull String... attributes) {
        return new ObjectiveType(key, displayName, new LinkedHashSet<>(List.of(attributes)), false);
    }
}
