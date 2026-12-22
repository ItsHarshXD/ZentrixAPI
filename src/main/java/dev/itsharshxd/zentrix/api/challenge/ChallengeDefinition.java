package dev.itsharshxd.zentrix.api.challenge;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * One challenge: what it is called, what a player has to do, what it grants, and where it counts.
 *
 * <p>Challenges come from {@code content/challenges.yml}, where server owners write them, or from
 * addons through {@link ChallengeService#register}. Either way they are built from four pieces:
 * an {@linkplain ChallengeObjective objective} (with its conditions), optional fail rules that end
 * a match challenge for that match, {@linkplain ChallengeReward rewards} - or {@linkplain
 * ChallengeTier tiers} of rewards for a lifetime challenge - and {@linkplain ChallengeFilters
 * filters} on the matches it counts in.
 *
 * <pre>{@code
 * ChallengeDefinition zombies = ChallengeDefinition.builder("myaddon:zombie_hunter")
 *         .name("&aZombie Hunter")
 *         .description(List.of("Kill 50 zombies during matches."))
 *         .category("combat")
 *         .difficulty("medium")
 *         .icon("ZOMBIE_HEAD")
 *         .scope(ChallengeScope.LIFETIME)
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
    private final String category;
    private final String difficulty;
    private final String icon;
    private final ChallengeScope scope;
    private final boolean secret;
    private final String hint;
    private final boolean teamShared;
    private final boolean enabled;
    private final ChallengeObjective objective;
    private final List<ChallengeObjective> failOn;
    private final List<ChallengeReward> rewards;
    private final List<ChallengeTier> tiers;
    private final ChallengeFilters filters;
    private final ChallengeRotation rotation;
    private final ChallengeRequirements requirements;
    private final ChallengeAvailability availability;
    private final ChallengeRepeat repeat;
    private final ChallengeOptions options;

    private ChallengeDefinition(Builder builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.description = List.copyOf(builder.description);
        this.category = builder.category;
        this.difficulty = builder.difficulty;
        this.icon = builder.icon;
        this.scope = builder.scope;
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
        this.rotation = builder.rotation;
        this.requirements = builder.requirements;
        this.availability = builder.availability;
        this.repeat = builder.repeat;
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

    /** The category ID, such as {@code combat}. */
    @NotNull
    public String getCategory() {
        return category;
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

    /** Whether the challenge is in play. A disabled challenge keeps everyone's progress. */
    public boolean isEnabled() {
        return enabled;
    }

    @NotNull
    public ChallengeObjective getObjective() {
        return objective;
    }

    /**
     * Single objectives that fail a match challenge for the rest of the match when any of their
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

    /** The tiers of a lifetime challenge, lowest amount first; empty for one completion. */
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
     * The progress a tier completes at, counting from 0. An untiered challenge's only tier is
     * its objective's amount, or {@code 1} for a composite objective.
     */
    public double getTarget(int tier) {
        if (tiers.isEmpty()) {
            return objective.isComposite() ? 1.0D : objective.getAmount();
        }
        return tiers.get(Math.max(0, Math.min(tier, tiers.size() - 1))).amount();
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

    @NotNull
    public ChallengeRotation getRotation() {
        return rotation;
    }

    /** What a player needs before the challenge unlocks. */
    @NotNull
    public ChallengeRequirements getRequirements() {
        return requirements;
    }

    /** When the challenge is in play. */
    @NotNull
    public ChallengeAvailability getAvailability() {
        return availability;
    }

    /** Whether, and how often, the challenge can be completed again. */
    @NotNull
    public ChallengeRepeat getRepeat() {
        return repeat;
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
        Builder builder = new Builder(id);
        builder.name = name;
        builder.description.addAll(description);
        builder.category = category;
        builder.difficulty = difficulty;
        builder.icon = icon;
        builder.scope = scope;
        builder.secret = secret;
        builder.hint = hint;
        builder.teamShared = teamShared;
        builder.enabled = enabled;
        builder.objective = objective;
        builder.failOn.addAll(failOn);
        builder.rewards.addAll(rewards);
        builder.tiers.addAll(tiers);
        builder.filters = filters;
        builder.rotation = rotation;
        builder.requirements = requirements;
        builder.availability = availability;
        builder.repeat = repeat;
        builder.options = options;
        return builder;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ChallengeDefinition that)) return false;
        return secret == that.secret && teamShared == that.teamShared && enabled == that.enabled
                && id.equals(that.id) && name.equals(that.name) && description.equals(that.description)
                && category.equals(that.category) && difficulty.equals(that.difficulty) && icon.equals(that.icon)
                && scope == that.scope && hint.equals(that.hint) && objective.equals(that.objective)
                && failOn.equals(that.failOn) && rewards.equals(that.rewards) && tiers.equals(that.tiers)
                && filters.equals(that.filters) && rotation.equals(that.rotation)
                && requirements.equals(that.requirements) && availability.equals(that.availability)
                && repeat.equals(that.repeat) && options.equals(that.options);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, category, difficulty, scope, objective, tiers, rewards);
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
        private String category = "general";
        private String difficulty = "medium";
        private String icon = "PAPER";
        private ChallengeScope scope = ChallengeScope.MATCH;
        private boolean secret;
        private String hint = "";
        private boolean teamShared;
        private boolean enabled = true;
        private ChallengeObjective objective;
        private final List<ChallengeObjective> failOn = new ArrayList<>();
        private final List<ChallengeReward> rewards = new ArrayList<>();
        private final List<ChallengeTier> tiers = new ArrayList<>();
        private ChallengeFilters filters = ChallengeFilters.NONE;
        private ChallengeRotation rotation = ChallengeRotation.NONE;
        private ChallengeRequirements requirements = ChallengeRequirements.NONE;
        private ChallengeAvailability availability = ChallengeAvailability.ALWAYS;
        private ChallengeRepeat repeat = ChallengeRepeat.NEVER;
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

        @NotNull
        public Builder category(@NotNull String category) {
            this.category = Objects.requireNonNull(category, "category").trim().toLowerCase(Locale.ROOT);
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

        /** The fail rules: single objectives whose triggers fail a match challenge for the match. */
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
        public Builder rotation(@NotNull ChallengeRotation rotation) {
            this.rotation = Objects.requireNonNull(rotation, "rotation");
            return this;
        }

        @NotNull
        public Builder requirements(@NotNull ChallengeRequirements requirements) {
            this.requirements = Objects.requireNonNull(requirements, "requirements");
            return this;
        }

        @NotNull
        public Builder availability(@NotNull ChallengeAvailability availability) {
            this.availability = Objects.requireNonNull(availability, "availability");
            return this;
        }

        @NotNull
        public Builder repeat(@NotNull ChallengeRepeat repeat) {
            this.repeat = Objects.requireNonNull(repeat, "repeat");
            return this;
        }

        @NotNull
        public Builder options(@NotNull ChallengeOptions options) {
            this.options = Objects.requireNonNull(options, "options");
            return this;
        }

        /**
         * @throws IllegalStateException when the objective is missing, a fail rule is a composite,
         *                               or a lifetime challenge uses match-only objective features
         *                               or fail rules, or a match challenge has tiers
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
            if (scope == ChallengeScope.LIFETIME) {
                if (objective.usesMatchOnlyFeatures()) {
                    throw new IllegalStateException("Challenge " + id + ": time windows, sequences, composites"
                            + " and consecutive objectives need scope MATCH");
                }
                if (!failOn.isEmpty()) {
                    throw new IllegalStateException("Challenge " + id + ": fail rules need scope MATCH");
                }
            } else if (!tiers.isEmpty()) {
                throw new IllegalStateException("Challenge " + id + ": only lifetime challenges have tiers");
            }
            if (repeat.isEnabled() && !tiers.isEmpty()) {
                throw new IllegalStateException("Challenge " + id + ": a tiered challenge repeats through its tiers;"
                        + " remove repeat or the tiers");
            }
            if (requirements.getChallenges().contains(id)) {
                throw new IllegalStateException("Challenge " + id + ": a challenge cannot require itself");
            }
            return new ChallengeDefinition(this);
        }
    }
}
