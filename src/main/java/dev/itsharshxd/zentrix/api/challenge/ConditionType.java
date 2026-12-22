package dev.itsharshxd.zentrix.api.challenge;

import java.util.Objects;
import java.util.function.BiPredicate;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A condition with its own logic, for checks a plain attribute comparison cannot express.
 *
 * <p>Most conditions need no registration: a key naming an attribute is compared with it. Register
 * a condition type for anything else, such as a check against your own plugin's data:
 *
 * <pre>{@code
 * challenges.registerConditionType(this, ConditionType.of("myaddon:rank",
 *         (context, value) -> ranks.has(context.getPlayer(), String.valueOf(value))));
 * }</pre>
 *
 * <p>It is then written in a challenge like any condition: {@code myaddon:rank: gold}.
 * {@link #test} runs on the main thread for every trigger of the objectives it appears in, so keep
 * it cheap.
 *
 * @since 1.17.0
 */
public interface ConditionType {

    /** The key the condition is written as; {@code namespace:name} for an addon's. */
    @NotNull
    String key();

    /**
     * Checks a configured value when a challenge is loaded.
     *
     * @return why the value is wrong, shown to the server owner, or null when it is fine
     */
    @Nullable
    default String validate(@NotNull Object value) {
        return null;
    }

    /**
     * Whether the trigger meets the condition.
     *
     * @param value the value configured for it
     */
    boolean test(@NotNull TriggerContext context, @NotNull Object value);

    /** A condition type from a key and a test. */
    @NotNull
    static ConditionType of(@NotNull String key, @NotNull BiPredicate<TriggerContext, Object> test) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(test, "test");
        String normalized = key.trim().toLowerCase(java.util.Locale.ROOT);
        return new ConditionType() {
            @Override
            public @NotNull String key() {
                return normalized;
            }

            @Override
            public boolean test(@NotNull TriggerContext context, @NotNull Object value) {
                return test.test(context, value);
            }
        };
    }
}
