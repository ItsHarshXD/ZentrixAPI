package dev.itsharshxd.zentrix.api.challenge;

import java.util.Objects;
import org.jetbrains.annotations.NotNull;

/**
 * How hard a challenge is, from the {@code difficulties} section of {@code gameplay/challenges.yml}.
 *
 * @param id        the ID challenges name it by
 * @param name      the name players see, with colour codes
 * @param color     the colour code its challenges' names and stars are drawn in, such as {@code &#55FF55}
 * @param stars     how many stars it shows
 * @param rank      its order, easiest first
 * @since 1.17.0
 */
public record ChallengeDifficulty(@NotNull String id, @NotNull String name, @NotNull String color, int stars,
                                  int rank) {

    public ChallengeDifficulty {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(color, "color");
    }
}
