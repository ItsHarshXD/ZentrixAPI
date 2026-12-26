package dev.itsharshxd.zentrix.api.challenge;

import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A set of challenges, from the {@code sets} section of {@code gameplay/challenges.yml}: a few
 * challenges everyone gets alike, replaced by fresh ones after each period. Players progress the
 * challenges in the current sets and no others.
 *
 * <p>Which challenges a set holds now is {@link ChallengeService#getCurrentChallenges(String)}.
 *
 * @param id                the ID challenges name it by, such as {@code daily}
 * @param name              the name players see, with colour codes
 * @param icon              the icon: a material or any item Zentrix can resolve
 * @param periodDays        how many days it lasts; 0 for one counted in months or that never changes
 * @param periodMonths      how many months it lasts; 0 for one counted in days or that never changes
 * @param count             how many challenges are drawn into it
 * @param chosen            the challenges the owner picked for it, by ID; empty when they are drawn
 * @param permission        what a player needs to see and progress it, or null for everyone
 * @param dates             the dates it is offered on as configured, such as {@code 10-25..11-02};
 *                          empty for always
 * @param completionRewards what finishing every challenge in it grants
 * @since 1.17.0
 */
public record ChallengeSet(@NotNull String id, @NotNull String name, @NotNull String icon, int periodDays,
                           int periodMonths, int count, @NotNull List<String> chosen, @Nullable String permission,
                           @NotNull String dates, @NotNull List<ChallengeReward> completionRewards) {

    /** A set ID: lowercase letters, digits, {@code _} and {@code -}. */
    public static final Pattern ID = Pattern.compile("[a-z0-9_-]{1,32}");

    public ChallengeSet {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(icon, "icon");
        Objects.requireNonNull(dates, "dates");
        chosen = List.copyOf(chosen);
        completionRewards = List.copyOf(completionRewards);
    }

    /** Whether the set keeps its challenges for good, so they are permanent goals. */
    public boolean isPermanent() {
        return periodDays == 0 && periodMonths == 0;
    }

    /** Whether the owner picked its challenges rather than having them drawn. */
    public boolean isChosen() {
        return !chosen.isEmpty();
    }
}
