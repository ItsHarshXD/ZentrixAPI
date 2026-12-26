package dev.itsharshxd.zentrix.api.challenge;

import java.util.concurrent.CompletableFuture;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Something a challenge can grant. Zentrix's own are listed on {@link ChallengeReward}; an addon
 * adds its own with {@link ChallengeService#registerRewardType}, which challenges, tiers,
 * milestones and sets then name like a built-in one:
 *
 * <pre>{@code
 * challenges.registerRewardType(this, new RewardType() {
 *     public String key() { return "myaddon:gems"; }
 *     public String describe(Object value) { return "&d" + value + " Gems"; }
 *     public CompletableFuture<Boolean> grant(RewardContext context) {
 *         int gems = (int) Math.round(Double.parseDouble(String.valueOf(context.value())) * context.multiplier());
 *         return gemStore.add(context.playerId(), gems);   // offline players too
 *     }
 * });
 * }</pre>
 *
 * <pre>{@code
 * rewards:
 *   points: 20
 *   myaddon:gems: 5
 * }</pre>
 *
 * @since 1.17.0
 */
public interface RewardType {

    /** The key the reward is written as; {@code namespace:name} for an addon's. */
    @NotNull
    String key();

    /**
     * Checks a configured value when it is loaded.
     *
     * @return why the value is wrong, shown to the server owner, or null when it is fine
     */
    @Nullable
    default String validate(@NotNull Object value) {
        return null;
    }

    /**
     * How the reward reads in menus and messages, such as {@code &d5 Gems}. Colour codes work.
     */
    @NotNull
    String describe(@NotNull Object value);

    /**
     * Whether the reward scales with multipliers: streaks, boosters, and those of permissions, game
     * types, arenas and events. Points and currency do; a cosmetic or a command does not. A
     * challenge that comes back in a later set grants its scalable rewards every time and any
     * other only once. Default {@code false}.
     */
    default boolean scalable() {
        return false;
    }

    /**
     * Grants the reward, on the main thread. The player may be offline.
     *
     * @return completes with whether it was granted
     */
    @NotNull
    CompletableFuture<Boolean> grant(@NotNull RewardContext context);
}
