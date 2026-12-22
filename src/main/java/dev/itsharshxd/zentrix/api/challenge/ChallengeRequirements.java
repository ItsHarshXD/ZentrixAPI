package dev.itsharshxd.zentrix.api.challenge;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * What a player needs before a challenge unlocks: other challenges completed, a Challenge Level,
 * a permission. A locked challenge does not count; rotation slots, which are their own instances,
 * still do.
 *
 * <pre>{@code
 * requires:
 *   challenges: [first_blood, longshot]
 *   level: 10
 *   permission: "zentrix.challenge.vip"
 * locked-display: hint
 * }</pre>
 *
 * @since 1.17.0
 */
public final class ChallengeRequirements {

    /** How a locked challenge shows in menus. */
    public enum LockedDisplay {
        /** Not listed until it unlocks. */
        HIDDEN,
        /** Listed as locked, with what unlocks it. */
        HINT,
        /** Listed as usual, with a line saying what unlocks it. */
        SHOWN
    }

    /** Nothing needed: always unlocked. */
    public static final ChallengeRequirements NONE = builder().build();

    private final Set<String> challenges;
    private final int level;
    private final String permission;
    private final LockedDisplay display;

    private ChallengeRequirements(Builder builder) {
        this.challenges = Set.copyOf(builder.challenges);
        this.level = builder.level;
        this.permission = builder.permission;
        this.display = builder.display;
    }

    @NotNull
    public static Builder builder() {
        return new Builder();
    }

    /** Challenges that must be completed first, by ID. */
    @NotNull
    public Set<String> getChallenges() {
        return challenges;
    }

    /** The Challenge Level needed; {@code 0} for none. */
    public int getLevel() {
        return level;
    }

    /** A permission needed, or null for none. */
    @Nullable
    public String getPermission() {
        return permission;
    }

    @NotNull
    public LockedDisplay getDisplay() {
        return display;
    }

    /** Whether anything is needed at all. */
    public boolean isEmpty() {
        return challenges.isEmpty() && level <= 0 && permission == null;
    }

    @NotNull
    public Builder toBuilder() {
        Builder builder = new Builder();
        builder.challenges.addAll(challenges);
        builder.level = level;
        builder.permission = permission;
        builder.display = display;
        return builder;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ChallengeRequirements that)) return false;
        return level == that.level && challenges.equals(that.challenges)
                && Objects.equals(permission, that.permission) && display == that.display;
    }

    @Override
    public int hashCode() {
        return Objects.hash(challenges, level, permission, display);
    }

    /** Builds requirements. */
    public static final class Builder {
        private final Set<String> challenges = new LinkedHashSet<>();
        private int level;
        private String permission;
        private LockedDisplay display = LockedDisplay.HINT;

        private Builder() {
        }

        @NotNull
        public Builder challenges(@NotNull Collection<String> ids) {
            ids.forEach(id -> challenges.add(id.trim().toLowerCase(Locale.ROOT)));
            return this;
        }

        /** The Challenge Level needed; {@code 0} for none. */
        @NotNull
        public Builder level(int level) {
            if (level < 0) {
                throw new IllegalArgumentException("A required level cannot be negative: " + level);
            }
            this.level = level;
            return this;
        }

        @NotNull
        public Builder permission(@Nullable String permission) {
            this.permission = permission == null || permission.isBlank() ? null : permission.trim();
            return this;
        }

        @NotNull
        public Builder display(@NotNull LockedDisplay display) {
            this.display = Objects.requireNonNull(display, "display");
            return this;
        }

        @NotNull
        public ChallengeRequirements build() {
            return new ChallengeRequirements(this);
        }
    }
}
