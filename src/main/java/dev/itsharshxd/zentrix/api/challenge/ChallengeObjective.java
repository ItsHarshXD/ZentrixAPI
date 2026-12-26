package dev.itsharshxd.zentrix.api.challenge;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * What a player has to do for a challenge.
 *
 * <p>A {@linkplain Kind#SINGLE single} objective names an {@linkplain ObjectiveType objective
 * type}, such as {@code player_kill}, and how much of it: every trigger of that type whose
 * conditions all hold adds to the progress, as its {@link ObjectiveMode} says, until the progress
 * reaches {@link #getAmount()}. Conditions are written as in YAML:
 *
 * <pre>{@code
 * ChallengeObjective longshot = ChallengeObjective.of("player_kill")
 *         .condition("weapon", List.of("BOW", "CROSSBOW"))
 *         .condition("distance-min", 40)
 *         .build();
 *
 * ChallengeObjective tripleThreat = ChallengeObjective.of("player_kill")
 *         .amount(3)
 *         .within(30)          // three kills inside any 30-second window
 *         .build();
 * }</pre>
 *
 * <p>A condition key names an attribute the trigger or its match supplies, compared with the
 * value: {@code weapon: BOW} (equal, ignoring case), {@code weapon: [BOW, CROSSBOW]} (any of
 * them), {@code distance-min: 40} and {@code distance-max: 80} (bounds), {@code first-blood: true}.
 * Some keys are conditions of their own, such as {@code has-item}; addons add more with
 * {@link ChallengeService#registerConditionType}.
 *
 * <p>Composite objectives combine others: {@linkplain Kind#ALL_OF all of} them, {@linkplain
 * Kind#ANY_OF any of} them, or a {@linkplain Kind#SEQUENCE sequence} done in order. Composites,
 * time windows and consecutive objectives work {@linkplain ChallengeScope#isWithinMatch() within
 * one match}, so not with scope {@link ChallengeScope#SET}.
 *
 * <p>Immutable; build one with {@link #of(String)} or the composite factories.
 *
 * @since 1.17.0
 */
public final class ChallengeObjective {

    /** How an objective is made up. */
    public enum Kind {
        /** One objective type with an amount and conditions. */
        SINGLE,
        /** Every child objective, in any order. */
        ALL_OF,
        /** Any one of the child objectives. */
        ANY_OF,
        /** Every child objective, one after another; each starts counting once the one before it is done. */
        SEQUENCE
    }

    /** Written as the amount, a distinct objective needs every value there is: every game type, class or scenario. */
    public static final double ALL = -1.0D;

    private final Kind kind;
    private final String type;
    private final double amount;
    private final ObjectiveMode mode;
    private final String distinctAttribute;
    private final Map<String, Object> conditions;
    private final long withinSeconds;
    private final boolean consecutive;
    private final List<ChallengeObjective> children;

    private ChallengeObjective(Builder builder) {
        this.kind = builder.kind;
        this.type = builder.type;
        this.amount = builder.amount;
        this.mode = builder.mode;
        this.distinctAttribute = builder.distinctAttribute;
        this.conditions = Collections.unmodifiableMap(new LinkedHashMap<>(builder.conditions));
        this.withinSeconds = builder.withinSeconds;
        this.consecutive = builder.consecutive;
        this.children = List.copyOf(builder.children);
    }

    /** Starts a single objective of a type, such as {@code player_kill} or {@code myaddon:zombie_kill}. */
    @NotNull
    public static Builder of(@NotNull String type) {
        Builder builder = new Builder(Kind.SINGLE);
        builder.type = normalize(Objects.requireNonNull(type, "type"));
        if (builder.type.isEmpty()) {
            throw new IllegalArgumentException("An objective needs a type");
        }
        return builder;
    }

    /** Every one of the objectives, in any order. */
    @NotNull
    public static ChallengeObjective allOf(@NotNull ChallengeObjective... children) {
        return composite(Kind.ALL_OF, List.of(children));
    }

    /** Any one of the objectives. */
    @NotNull
    public static ChallengeObjective anyOf(@NotNull ChallengeObjective... children) {
        return composite(Kind.ANY_OF, List.of(children));
    }

    /** The objectives one after another, in the order given. */
    @NotNull
    public static ChallengeObjective sequence(@NotNull ChallengeObjective... children) {
        return composite(Kind.SEQUENCE, List.of(children));
    }

    /** A composite objective of a kind other than {@link Kind#SINGLE}. */
    @NotNull
    public static ChallengeObjective composite(@NotNull Kind kind, @NotNull List<ChallengeObjective> children) {
        if (kind == Kind.SINGLE) {
            throw new IllegalArgumentException("A single objective has no children; use of(type)");
        }
        if (children.isEmpty()) {
            throw new IllegalArgumentException("A composite objective needs at least one child");
        }
        Builder builder = new Builder(kind);
        for (ChallengeObjective child : children) {
            builder.children.add(Objects.requireNonNull(child, "child"));
        }
        return builder.build();
    }

    @NotNull
    public Kind getKind() {
        return kind;
    }

    /** Whether this is a composite of other objectives. */
    public boolean isComposite() {
        return kind != Kind.SINGLE;
    }

    /** The objective type of a single objective; null for a composite. */
    @Nullable
    public String getType() {
        return type;
    }

    /** How much progress completes a single objective, or {@link #ALL}; {@code 1} for a composite. */
    public double getAmount() {
        return amount;
    }

    /** Whether the amount is {@link #ALL}: every value a distinct objective can take. */
    public boolean isAmountAll() {
        return amount == ALL;
    }

    @NotNull
    public ObjectiveMode getMode() {
        return mode;
    }

    /** The attribute a {@link ObjectiveMode#DISTINCT} objective counts the values of; null otherwise. */
    @Nullable
    public String getDistinctAttribute() {
        return distinctAttribute;
    }

    /** The conditions, keyed as in YAML; empty for a composite. */
    @NotNull
    public Map<String, Object> getConditions() {
        return conditions;
    }

    /**
     * The sliding window, in seconds, the whole amount has to be reached in; {@code 0} for none.
     * Three kills within 30 seconds is an amount of 3 with a window of 30.
     */
    public long getWithinSeconds() {
        return withinSeconds;
    }

    /**
     * Whether progress must be made without a break: a trigger of the same type that does not meet
     * the conditions starts the count again. Fifteen seconds alive at half a heart is
     * {@code survive_time} 15, consecutive, with {@code health-max: 1}.
     */
    public boolean isConsecutive() {
        return consecutive;
    }

    /** The child objectives of a composite; empty for a single objective. */
    @NotNull
    public List<ChallengeObjective> getChildren() {
        return children;
    }

    /** Whether this objective or any of its children uses a time window, a sequence or consecutive progress. */
    public boolean usesMatchOnlyFeatures() {
        if (kind != Kind.SINGLE) {
            return true;
        }
        return withinSeconds > 0 || consecutive;
    }

    /** Every objective type this objective and its children use. */
    @NotNull
    public List<String> types() {
        List<String> types = new ArrayList<>();
        collectTypes(this, types);
        return types;
    }

    private static void collectTypes(ChallengeObjective objective, List<String> into) {
        if (objective.kind == Kind.SINGLE) {
            if (!into.contains(objective.type)) {
                into.add(objective.type);
            }
            return;
        }
        for (ChallengeObjective child : objective.children) {
            collectTypes(child, into);
        }
    }

    /** A builder holding this objective's values, to derive a changed copy. */
    @NotNull
    public Builder toBuilder() {
        Builder builder = new Builder(kind);
        builder.type = type;
        builder.amount = amount;
        builder.mode = mode;
        builder.distinctAttribute = distinctAttribute;
        builder.conditions.putAll(conditions);
        builder.withinSeconds = withinSeconds;
        builder.consecutive = consecutive;
        builder.children.addAll(children);
        return builder;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ChallengeObjective that)) return false;
        return Double.compare(amount, that.amount) == 0 && withinSeconds == that.withinSeconds
                && consecutive == that.consecutive && kind == that.kind && Objects.equals(type, that.type)
                && mode == that.mode && Objects.equals(distinctAttribute, that.distinctAttribute)
                && conditions.equals(that.conditions) && children.equals(that.children);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kind, type, amount, mode, distinctAttribute, conditions, withinSeconds, consecutive,
                children);
    }

    @Override
    public String toString() {
        return kind == Kind.SINGLE
                ? "ChallengeObjective{" + type + " x" + (isAmountAll() ? "all" : amount) + ", " + mode
                        + (conditions.isEmpty() ? "" : ", " + conditions) + "}"
                : "ChallengeObjective{" + kind + " " + children + "}";
    }

    private static String normalize(String text) {
        return text.trim().toLowerCase(Locale.ROOT);
    }

    /** Builds a single objective. */
    public static final class Builder {
        private final Kind kind;
        private String type;
        private double amount = 1.0D;
        private ObjectiveMode mode = ObjectiveMode.SUM;
        private String distinctAttribute;
        private final Map<String, Object> conditions = new LinkedHashMap<>();
        private long withinSeconds;
        private boolean consecutive;
        private final List<ChallengeObjective> children = new ArrayList<>();

        private Builder(Kind kind) {
            this.kind = kind;
            if (kind != Kind.SINGLE) {
                amount = 1.0D;
            }
        }

        /** How much progress completes the objective; {@link #ALL} for every value of a distinct one. Default 1. */
        @NotNull
        public Builder amount(double amount) {
            if (amount != ALL && (!(amount > 0) || Double.isInfinite(amount))) {
                throw new IllegalArgumentException("An objective's amount must be positive: " + amount);
            }
            this.amount = amount;
            return this;
        }

        /** How matching triggers add up. Default {@link ObjectiveMode#SUM}. */
        @NotNull
        public Builder mode(@NotNull ObjectiveMode mode) {
            this.mode = Objects.requireNonNull(mode, "mode");
            return this;
        }

        /** Counts distinct values of an attribute, such as {@code class}; sets the mode to {@link ObjectiveMode#DISTINCT}. */
        @NotNull
        public Builder distinct(@NotNull String attribute) {
            this.distinctAttribute = normalize(Objects.requireNonNull(attribute, "attribute"));
            this.mode = ObjectiveMode.DISTINCT;
            return this;
        }

        /** Adds a condition, keyed and valued as in YAML. */
        @NotNull
        public Builder condition(@NotNull String key, @NotNull Object value) {
            conditions.put(normalize(Objects.requireNonNull(key, "key")), Objects.requireNonNull(value, "value"));
            return this;
        }

        /** Adds every condition of a map. */
        @NotNull
        public Builder conditions(@NotNull Map<String, ?> values) {
            values.forEach(this::condition);
            return this;
        }

        /** The sliding window, in seconds, the amount has to be reached in; 0 for none. */
        @NotNull
        public Builder within(long seconds) {
            if (seconds < 0) {
                throw new IllegalArgumentException("A window cannot be negative: " + seconds);
            }
            this.withinSeconds = seconds;
            return this;
        }

        /** Whether progress must be made without a break. */
        @NotNull
        public Builder consecutive(boolean consecutive) {
            this.consecutive = consecutive;
            return this;
        }

        @NotNull
        public ChallengeObjective build() {
            if (kind == Kind.SINGLE && mode == ObjectiveMode.DISTINCT && distinctAttribute == null) {
                throw new IllegalStateException("A distinct objective names the attribute it counts");
            }
            if (amount == ALL && mode != ObjectiveMode.DISTINCT) {
                throw new IllegalStateException("Only a distinct objective can need every value");
            }
            return new ChallengeObjective(this);
        }
    }
}
