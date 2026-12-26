package dev.itsharshxd.zentrix.api.challenge;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * One challenge: what it is called, the sets it can be drawn into, what a player has to do, what
 * it grants, and where it counts.
 *
 * <p>Challenges come from {@code content/challenges/}, where server owners write them, or from
 * addons through {@link ChallengeService#register}. Either way they are built from four pieces:
 * an {@linkplain ChallengeObjective objective} (with its conditions), optional fail rules that end
 * the challenge for a match, {@linkplain ChallengeReward rewards} - or {@linkplain ChallengeTier
 * tiers} of rewards for a {@link ChallengeScope#SET} challenge - and {@linkplain ChallengeFilters
 * filters} on the matches it counts in.
 *
 * <pre>{@code
 * ChallengeDefinition zombies = ChallengeDefinition.builder("myaddon:zombie_hunter")
 *         .name("&aZombie Hunter")
 *         .description(List.of("Kill 50 zombies this week."))
 *         .sets(List.of("weekly"))
 *         .difficulty("medium")
 *         .icon("ZOMBIE_HEAD")
 *         .scope(ChallengeScope.SET)
 *         .objective(ChallengeObjective.of("myaddon:zombie_kill").amount(50).build())
 *         .rewards(List.of(ChallengeReward.points(25), ChallengeReward.currency(100)))
 *         .build();
 * }</pre>
 *
 * <p>Immutable. Derive a changed copy with {@link #toBuilder()}.
 *
 * @since 1.17.0
 */
public final class ChallengeDefinition {

    /**
     * A challenge ID: lowercase letters, digits, {@code _} and {@code -}, optionally after an
     * addon namespace and a colon, such as {@code longshot} or {@code myaddon:zombie_hunter}.
     */
    public static final Pattern ID = Pattern.compile("(?:[a-z0-9_-]{1,32}:)?[a-z0-9_-]{1,48}");

    private final String id;
    private final String name;
    private final List<String> description;
    private final List<String> sets;
    private final String difficulty;
    private final String icon;
    private final ChallengeScope scope;
    private final int times;
    private final boolean secret;
    private final String hint;
    private final boolean teamShared;
    private final boolean enabled;
    private final ChallengeObjective objective;
    private final List<ChallengeObjective> failOn;
    private final List<ChallengeReward> rewards;
    private final List<ChallengeTier> tiers;
    private final ChallengeFilters filters;
    private final ChallengeOptions options;

    private ChallengeDefinition(Builder builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.description = List.copyOf(builder.description);
        this.sets = List.copyOf(builder.sets);
        this.difficulty = builder.difficulty;
        this.icon = builder.icon;
        this.scope = builder.scope;
        this.times = builder.scope.isRepeated() ? builder.times : 1;
        this.secret = builder.secret;
        this.hint = builder.hint;
        this.teamShared = builder.teamShared;
        this.enabled = builder.enabled;
        this.objective = builder.objective;
        this.failOn = List.copyOf(builder.failOn);
        this.rewards = List.copyOf(builder.rewards);
        List<ChallengeTier> sorted = new ArrayList<>(builder.tiers);
        sorted.sort(Comparator.comparingDouble(ChallengeTier::amount));
        this.tiers = List.copyOf(sorted);
        this.filters = builder.filters;
        this.options = builder.options;
    }

    /** Starts a challenge with an ID; see {@link #ID}. */
    @NotNull
    public static Builder builder(@NotNull String id) {
        return new Builder(id);
    }

    @NotNull
    public String getId() {
        return id;
    }

    /** The name players see, with colour codes. */
    @NotNull
    public String getName() {
        return name;
    }

    /** The description players see, one line per entry, with colour codes. */
    @NotNull
    public List<String> getDescription() {
        return description;
    }

    /**
     * The sets the challenge can be drawn into, by ID. Empty for none, when it is only in play in
     * a set whose owner picked it.
     */
    @NotNull
    public List<String> getSets() {
        return sets;
    }

    /** The difficulty ID, such as {@code hard}. */
    @NotNull
    public String getDifficulty() {
        return difficulty;
    }

    /** The icon: a material, or any item Zentrix can resolve, such as {@code nexo:trophy}. */
    @NotNull
    public String getIcon() {
        return icon;
    }

    @NotNull
    public ChallengeScope getScope() {
        return scope;
    }

    /**
     * In how many matches or on how many days the objective must be reached, for a
     * {@linkplain ChallengeScope#isRepeated() repeated} scope; {@code 1} for any other.
     */
    public int getTimes() {
        return times;
    }

    /** Whether the challenge is hidden as {@code ???} with only its hint until completed. */
    public boolean isSecret() {
        return secret;
    }

    /** The vague hint a secret challenge shows instead of its description; may be empty. */
    @NotNull
    public String getHint() {
        return hint;
    }

    /** Whether progress made by one team member counts for the whole team. */
    public boolean isTeamShared() {
        return teamShared;
    }

    /** Whether the challenge is in play: one that is not is never drawn. */
    public boolean isEnabled() {
        return enabled;
    }

    @NotNull
    public ChallengeObjective getObjective() {
        return objective;
    }

    /**
     * Single objectives that fail the challenge for the rest of the match when any of their
     * triggers meets its conditions, such as eating a golden apple for "No Gapples".
     */
    @NotNull
    public List<ChallengeObjective> getFailOn() {
        return failOn;
    }

    /** What completing an untiered challenge grants; tiers carry their own rewards. */
    @NotNull
    public List<ChallengeReward> getRewards() {
        return rewards;
    }

    /** The tiers of a {@link ChallengeScope#SET} challenge, lowest amount first; empty for one completion. */
    @NotNull
    public List<ChallengeTier> getTiers() {
        return tiers;
    }

    public boolean isTiered() {
        return !tiers.isEmpty();
    }

    /** How many completions the challenge has: its tiers, or one. */
    public int getTierCount() {
        return tiers.isEmpty() ? 1 : tiers.size();
    }

    /**
     * The progress a tier completes at, counting from 0. An untiered challenge's only tier is how
     * many {@linkplain #getTimes() times} the objective must be reached for a repeated scope, its
     * objective's amount otherwise, or {@code 1} for a composite objective.
     */
    public double getTarget(int tier) {
        if (!tiers.isEmpty()) {
            return tiers.get(Math.max(0, Math.min(tier, tiers.size() - 1))).amount();
        }
        if (scope.isRepeated()) {
            return times;
        }
        return objective.isComposite() ? 1.0D : objective.getAmount();
    }

    /** The rewards of a tier, counting from 0. */
    @NotNull
    public List<ChallengeReward> getRewards(int tier) {
        if (tiers.isEmpty()) {
            return rewards;
        }
        return tiers.get(Math.max(0, Math.min(tier, tiers.size() - 1))).rewards();
    }

    @NotNull
    public ChallengeFilters getFilters() {
        return filters;
    }

    /** The challenge's own settings in place of the server's. */
    @NotNull
    public ChallengeOptions getOptions() {
        return options;
    }

    /** The namespace of an addon challenge's ID, or null for one of the server's own. */
    @Nullable
    public String getNamespace() {
        int separator = id.indexOf(':');
        return separator < 0 ? null : id.substring(0, separator);
    }

    @NotNull
    public Builder toBuilder() {
        return toBuilder(id);
    }

    /** A copy of the challenge under another ID, to change and build. */
    @NotNull
    public Builder toBuilder(@NotNull String copyId) {
        Builder builder = new Builder(copyId);
        builder.name = name;
        builder.description.addAll(description);
        builder.sets.addAll(sets);
        builder.difficulty = difficulty;
        builder.icon = icon;
        builder.scope = scope;
        builder.times = times;
        builder.secret = secret;
        builder.hint = hint;
        builder.teamShared = teamShared;
        builder.enabled = enabled;
        builder.objective = objective;
        builder.failOn.addAll(failOn);
        builder.rewards.addAll(rewards);
        builder.tiers.addAll(tiers);
        builder.filters = filters;
        builder.options = options;
        return builder;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ChallengeDefinition that)) return false;
        return times == that.times && secret == that.secret && teamShared == that.teamShared && enabled == that.enabled
                && id.equals(that.id) && name.equals(that.name) && description.equals(that.description)
                && sets.equals(that.sets) && difficulty.equals(that.difficulty) && icon.equals(that.icon)
                && scope == that.scope && hint.equals(that.hint) && objective.equals(that.objective)
                && failOn.equals(that.failOn) && rewards.equals(that.rewards) && tiers.equals(that.tiers)
                && filters.equals(that.filters) && options.equals(that.options);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, sets, difficulty, scope, times, objective, tiers, rewards);
    }

    @Override
    public String toString() {
        return "ChallengeDefinition{" + id + ", " + scope + ", " + objective + "}";
    }

    /** Builds a challenge. */
    public static final class Builder {
        private final String id;
        private String name;
        private final List<String> description = new ArrayList<>();
        private final LinkedHashSet<String> sets = new LinkedHashSet<>();
        private String difficulty = "medium";
        private String icon = "PAPER";
        private ChallengeScope scope = ChallengeScope.MATCH;
        private int times = 1;
        private boolean secret;
        private String hint = "";
        private boolean teamShared;
        private boolean enabled = true;
        private ChallengeObjective objective;
        private final List<ChallengeObjective> failOn = new ArrayList<>();
        private final List<ChallengeReward> rewards = new ArrayList<>();
        private final List<ChallengeTier> tiers = new ArrayList<>();
        private ChallengeFilters filters = ChallengeFilters.NONE;
        private ChallengeOptions options = ChallengeOptions.DEFAULT;

        private Builder(String id) {
            String normalized = Objects.requireNonNull(id, "id").trim().toLowerCase(Locale.ROOT);
            if (!ID.matcher(normalized).matches()) {
                throw new IllegalArgumentException("Challenge IDs use a-z, 0-9, _ and -, optionally after"
                        + " a namespace and a colon: " + id);
            }
            this.id = normalized;
            this.name = normalized;
        }

        @NotNull
        public Builder name(@NotNull String name) {
            this.name = Objects.requireNonNull(name, "name");
            return this;
        }

        @NotNull
        public Builder description(@NotNull List<String> lines) {
            description.clear();
            description.addAll(lines);
            return this;
        }

        /** The sets the challenge can be drawn into, by ID, such as {@code weekly}. */
        @NotNull
        public Builder sets(@NotNull Collection<String> ids) {
            sets.clear();
            ids.forEach(set -> sets.add(set.trim().toLowerCase(Locale.ROOT)));
            return this;
        }

        @NotNull
        public Builder difficulty(@NotNull String difficulty) {
            this.difficulty = Objects.requireNonNull(difficulty, "difficulty").trim().toLowerCase(Locale.ROOT);
            return this;
        }

        @NotNull
        public Builder icon(@NotNull String icon) {
            this.icon = Objects.requireNonNull(icon, "icon").trim();
            return this;
        }

        @NotNull
        public Builder scope(@NotNull ChallengeScope scope) {
            this.scope = Objects.requireNonNull(scope, "scope");
            return this;
        }

        /**
         * In how many matches, for {@link ChallengeScope#MATCHES} and
         * {@link ChallengeScope#MATCH_STREAK}, or on how many days, for {@link ChallengeScope#DAYS},
         * the objective must be reached; 1 or more. Any other scope ignores it.
         */
        @NotNull
        public Builder times(int times) {
            if (times < 1) {
                throw new IllegalArgumentException("A challenge is reached 1 time or more: " + times);
            }
            this.times = times;
            return this;
        }

        @NotNull
        public Builder secret(boolean secret) {
            this.secret = secret;
            return this;
        }

        @NotNull
        public Builder hint(@NotNull String hint) {
            this.hint = Objects.requireNonNull(hint, "hint");
            return this;
        }

        @NotNull
        public Builder teamShared(boolean teamShared) {
            this.teamShared = teamShared;
            return this;
        }

        @NotNull
        public Builder enabled(boolean enabled) {
            this.enabled = enabled;
            return this;
        }

        @NotNull
        public Builder objective(@NotNull ChallengeObjective objective) {
            this.objective = Objects.requireNonNull(objective, "objective");
            return this;
        }

        /** The fail rules: single objectives whose triggers fail the challenge for the match. */
        @NotNull
        public Builder failOn(@NotNull List<ChallengeObjective> rules) {
            failOn.clear();
            failOn.addAll(rules);
            return this;
        }

        @NotNull
        public Builder rewards(@NotNull List<ChallengeReward> rewards) {
            this.rewards.clear();
            this.rewards.addAll(rewards);
            return this;
        }

        @NotNull
        public Builder tiers(@NotNull List<ChallengeTier> tiers) {
            this.tiers.clear();
            this.tiers.addAll(tiers);
            return this;
        }

        @NotNull
        public Builder filters(@NotNull ChallengeFilters filters) {
            this.filters = Objects.requireNonNull(filters, "filters");
            return this;
        }

        @NotNull
        public Builder options(@NotNull ChallengeOptions options) {
            this.options = Objects.requireNonNull(options, "options");
            return this;
        }

        /**
         * @throws IllegalStateException when the objective is missing, a fail rule is a composite,
         *                               or a {@link ChallengeScope#SET} challenge uses fail rules or
         *                               objective features that only work within one match, or a
         *                               challenge of any other scope has tiers
         */
        @NotNull
        public ChallengeDefinition build() {
            if (objective == null) {
                throw new IllegalStateException("Challenge " + id + " needs an objective");
            }
            for (ChallengeObjective rule : failOn) {
                if (rule.isComposite()) {
                    throw new IllegalStateException("Challenge " + id + ": a fail rule is a single objective");
                }
            }
            if (scope == ChallengeScope.SET) {
                if (objective.usesMatchOnlyFeatures()) {
                    throw new IllegalStateException("Challenge " + id + ": time windows, sequences, composites"
                            + " and consecutive objectives work within one match, so not with scope SET");
                }
                if (!failOn.isEmpty()) {
                    throw new IllegalStateException("Challenge " + id + ": fail rules work within one match, so not"
                            + " with scope SET");
                }
            } else if (!tiers.isEmpty()) {
                throw new IllegalStateException("Challenge " + id + ": only challenges with scope SET have tiers");
            }
            return new ChallengeDefinition(this);
        }
    }
}
