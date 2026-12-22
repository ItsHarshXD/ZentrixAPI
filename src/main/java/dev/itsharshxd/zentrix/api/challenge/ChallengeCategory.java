package dev.itsharshxd.zentrix.api.challenge;

import java.util.List;
import java.util.Objects;
import org.jetbrains.annotations.NotNull;

/**
 * A group challenges are listed under, such as Combat or Survival, from the {@code categories}
 * section of {@code gameplay/challenges.yml}. Completing every enabled challenge of a category is
 * its mastery, which grants {@link #masteryRewards()}.
 *
 * @param id             the ID challenges name it by
 * @param name           the name players see, with colour codes
 * @param icon           the icon: a material or any item Zentrix can resolve
 * @param masteryRewards what completing every challenge in it grants
 * @since 1.17.0
 */
public record ChallengeCategory(@NotNull String id, @NotNull String name, @NotNull String icon,
                                @NotNull List<ChallengeReward> masteryRewards) {

    public ChallengeCategory {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(icon, "icon");
        masteryRewards = masteryRewards == null ? List.of() : List.copyOf(masteryRewards);
    }
}
