package dev.itsharshxd.zentrix.api.challenge;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Where and for whom a challenge counts. An empty set allows everything; a value left unset takes
 * the server's default from the {@code anti-abuse} section of {@code gameplay/challenges.yml}.
 *
 * <p>Game types are a block list, as they are for scenarios and recipes: a challenge counts in
 * every game type but the blocked ones. The game types, scenarios, classes, arenas, player counts
 * and team sizes describe the match, so they apply to challenges counted in matches. The
 * permission applies everywhere.
 *
 * @since 1.17.0
 */
public final class ChallengeFilters {

    /** No restriction beyond the server's defaults. */
    public static final ChallengeFilters NONE = builder().build();

    private final Set<String> blockedGameTypes;
    private final Set<String> scenarios;
    private final Set<String> classes;
    private final Set<String> arenas;
    private final Set<Integer> teamSizes;
    private final String permission;
    private final int minPlayers;
    private final int maxPlayers;
    private final Boolean customGames;

    private ChallengeFilters(Builder builder) {
        this.blockedGameTypes = Set.copyOf(builder.blockedGameTypes);
        this.scenarios = Set.copyOf(builder.scenarios);
        this.classes = Set.copyOf(builder.classes);
        this.arenas = Set.copyOf(builder.arenas);
        this.teamSizes = Set.copyOf(builder.teamSizes);
        this.permission = builder.permission;
        this.minPlayers = builder.minPlayers;
        this.maxPlayers = builder.maxPlayers;
        this.customGames = builder.customGames;
    }

    @NotNull
    public static Builder builder() {
        return new Builder();
    }

    /** The game types, by name, the challenge does not count in; empty to count in every one. */
    @NotNull
    public Set<String> getBlockedGameTypes() {
        return blockedGameTypes;
    }

    /** Whether the challenge counts in a match of this game type. */
    public boolean allowsGameType(@Nullable String gameType) {
        return gameType == null || !blockedGameTypes.contains(gameType.trim().toLowerCase(Locale.ROOT));
    }

    /** Scenarios of which at least one must be active; empty for any match. */
    @NotNull
    public Set<String> getScenarios() {
        return scenarios;
    }

    /** The classes the player must play; empty for any class or none. */
    @NotNull
    public Set<String> getClasses() {
        return classes;
    }

    /**
     * The arenas, by the name of the arena a match was made from, the challenge counts in; empty
     * for every one.
     *
     * @since 1.17.0
     */
    @NotNull
    public Set<String> getArenas() {
        return arenas;
    }

    /** The team sizes the challenge counts at, such as {@code 1} for solo; empty for every one. */
    @NotNull
    public Set<Integer> getTeamSizes() {
        return teamSizes;
    }

    /** A permission the player needs for the challenge to count and show, or null for none. */
    @Nullable
    public String getPermission() {
        return permission;
    }

    /** The fewest players a match must start with, or {@code -1} for the server's default. */
    public int getMinPlayers() {
        return minPlayers;
    }

    /** The most players a match may start with, or {@code -1} for no limit. */
    public int getMaxPlayers() {
        return maxPlayers;
    }

    /** Whether player-hosted custom games count, or null for the server's default. */
    @Nullable
    public Boolean getCustomGames() {
        return customGames;
    }

    @NotNull
    public Builder toBuilder() {
        Builder builder = new Builder();
        builder.blockedGameTypes.addAll(blockedGameTypes);
        builder.scenarios.addAll(scenarios);
        builder.classes.addAll(classes);
        builder.arenas.addAll(arenas);
        builder.teamSizes.addAll(teamSizes);
        builder.permission = permission;
        builder.minPlayers = minPlayers;
        builder.maxPlayers = maxPlayers;
        builder.customGames = customGames;
        return builder;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ChallengeFilters that)) return false;
        return minPlayers == that.minPlayers && maxPlayers == that.maxPlayers
                && blockedGameTypes.equals(that.blockedGameTypes)
                && scenarios.equals(that.scenarios) && classes.equals(that.classes) && arenas.equals(that.arenas)
                && teamSizes.equals(that.teamSizes) && Objects.equals(permission, that.permission) && Objects.equals(customGames, that.customGames);
    }

    @Override
    public int hashCode() {
        return Objects.hash(blockedGameTypes, scenarios, classes, arenas, teamSizes, permission, minPlayers, maxPlayers,
                customGames);
    }

    /** Builds filters. */
    public static final class Builder {
        private final Set<String> blockedGameTypes = new LinkedHashSet<>();
        private final Set<String> scenarios = new LinkedHashSet<>();
        private final Set<String> classes = new LinkedHashSet<>();
        private final Set<String> arenas = new LinkedHashSet<>();
        private final Set<Integer> teamSizes = new LinkedHashSet<>();
        private String permission;
        private int minPlayers = -1;
        private int maxPlayers = -1;
        private Boolean customGames;

        private Builder() {
        }

        /** The game types the challenge does not count in, by name. */
        @NotNull
        public Builder blockedGameTypes(@NotNull Collection<String> names) {
            names.forEach(name -> blockedGameTypes.add(name.trim().toLowerCase(Locale.ROOT)));
            return this;
        }

        @NotNull
        public Builder scenarios(@NotNull Collection<String> ids) {
            ids.forEach(id -> scenarios.add(id.trim().toLowerCase(Locale.ROOT)));
            return this;
        }

        @NotNull
        public Builder classes(@NotNull Collection<String> ids) {
            ids.forEach(id -> classes.add(id.trim().toLowerCase(Locale.ROOT)));
            return this;
        }

        /** The arenas the challenge counts in, by name. */
        @NotNull
        public Builder arenas(@NotNull Collection<String> names) {
            names.forEach(name -> arenas.add(name.trim().toLowerCase(Locale.ROOT)));
            return this;
        }

        /** The team sizes the challenge counts at; each 1 or more. */
        @NotNull
        public Builder teamSizes(@NotNull Collection<Integer> sizes) {
            for (Integer size : sizes) {
                if (size == null || size < 1) {
                    throw new IllegalArgumentException("A team size is 1 or more: " + size);
                }
                teamSizes.add(size);
            }
            return this;
        }

        /** A permission the player needs; null or blank for none. */
        @NotNull
        public Builder permission(@Nullable String permission) {
            this.permission = permission == null || permission.isBlank() ? null : permission.trim();
            return this;
        }

        /** The fewest players a match must start with; {@code -1} for the server's default. */
        @NotNull
        public Builder minPlayers(int minPlayers) {
            if (minPlayers < -1) {
                throw new IllegalArgumentException("minPlayers must be -1 or more: " + minPlayers);
            }
            this.minPlayers = minPlayers;
            return this;
        }

        /** The most players a match may start with; {@code -1} for no limit. */
        @NotNull
        public Builder maxPlayers(int maxPlayers) {
            if (maxPlayers < -1 || maxPlayers == 0) {
                throw new IllegalArgumentException("maxPlayers must be -1 or 1 or more: " + maxPlayers);
            }
            this.maxPlayers = maxPlayers;
            return this;
        }

        /** Whether custom games count; null for the server's default. */
        @NotNull
        public Builder customGames(@Nullable Boolean customGames) {
            this.customGames = customGames;
            return this;
        }

        /**
         * @throws IllegalStateException when the most players allowed is below the fewest needed
         */
        @NotNull
        public ChallengeFilters build() {
            if (maxPlayers > 0 && minPlayers > maxPlayers) {
                throw new IllegalStateException("min-players (" + minPlayers + ") is above max-players ("
                        + maxPlayers + ")");
            }
            return new ChallengeFilters(this);
        }
    }
}
