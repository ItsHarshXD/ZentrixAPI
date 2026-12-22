package dev.itsharshxd.zentrix.api.challenge;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;
import org.jetbrains.annotations.NotNull;

/**
 * A rotating set drawn from the challenge catalog: one of the three built in, or one a server
 * owner adds under {@code rotation.custom} in {@code gameplay/challenges.yml}, such as a monthly
 * or a weekend set.
 *
 * <p>A rotation slot is its own instance of a catalog challenge: doing the challenge while it is
 * in rotation progresses both the slot and the permanent challenge. Every server with the same
 * {@code rotation.seed} draws the same challenges for a period.
 *
 * <p>Two rotation types are equal when their IDs are. {@link ChallengeService#getRotationTypes()}
 * lists those in force now.
 *
 * @since 1.17.0
 */
public final class RotationType {

    /** A rotation ID: lowercase letters, digits, {@code _} and {@code -}. */
    public static final Pattern ID = Pattern.compile("[a-z0-9_-]{1,32}");

    /** A few challenges that change every day at the configured reset time. */
    public static final RotationType DAILY = new RotationType("daily");

    /** Harder challenges that change once a week. */
    public static final RotationType WEEKLY = new RotationType("weekly");

    /** One challenge a week with boosted rewards, announced in the lobby. */
    public static final RotationType FEATURED = new RotationType("featured");

    private static final List<RotationType> BUILT_IN = List.of(DAILY, WEEKLY, FEATURED);

    private final String id;

    private RotationType(String id) {
        this.id = id;
    }

    /**
     * The rotation with an ID: a built-in one for {@code daily}, {@code weekly} and
     * {@code featured}, a custom one otherwise. Whether a custom one is configured is up to
     * {@link ChallengeService#getRotationTypes()}.
     *
     * @throws IllegalArgumentException when the ID does not match {@link #ID}
     */
    @NotNull
    public static RotationType of(@NotNull String id) {
        String normalized = Objects.requireNonNull(id, "id").trim().toLowerCase(Locale.ROOT);
        for (RotationType builtIn : BUILT_IN) {
            if (builtIn.id.equals(normalized)) {
                return builtIn;
            }
        }
        if (!ID.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Rotation IDs use a-z, 0-9, _ and -: " + id);
        }
        return new RotationType(normalized);
    }

    /** The daily, weekly and featured rotations, in that order. */
    @NotNull
    public static List<RotationType> builtIn() {
        return BUILT_IN;
    }

    /** The lowercase ID used in configuration and commands, such as {@code daily}. */
    @NotNull
    public String id() {
        return id;
    }

    /** Whether this is the daily, weekly or featured rotation. */
    public boolean isBuiltIn() {
        return this == DAILY || this == WEEKLY || this == FEATURED || BUILT_IN.contains(this);
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof RotationType that && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    /** The ID in upper case, as the enum this class replaced printed it. */
    @Override
    public String toString() {
        return id.toUpperCase(Locale.ROOT);
    }
}
