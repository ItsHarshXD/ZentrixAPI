package dev.itsharshxd.zentrix.api.challenge;

import dev.itsharshxd.zentrix.api.addon.Registration;
import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Challenges: goals players complete in matches for Challenge Points, levels and rewards.
 *
 * <p>The catalog comes from {@code content/challenges.yml}; addons add to it, and to the objective,
 * condition and reward types challenges are built from. Players' progress is stored with the rest
 * of their data, so a database shared by several servers shares it too.
 *
 * <h2>Threading</h2>
 * <p>Call every method on the main thread. Futures complete on the main thread. Methods taking a
 * {@link UUID} work for offline players, reading and writing their stored data; they complete
 * exceptionally while storage is unavailable.
 *
 * <h2>Extending</h2>
 * <pre>{@code
 * ChallengeService challenges = ZentrixAPI.get().getChallengeService();
 *
 * // A new kind of thing to count, then a challenge that counts it.
 * challenges.registerObjectiveType(this, ObjectiveType.of("myaddon:zombie_kill", "Zombie Kills", "weapon"));
 * ChallengeRegistration hunter = challenges.register(this, ChallengeDefinition.builder("myaddon:zombie_hunter")
 *         .name("&aZombie Hunter")
 *         .category("combat").difficulty("medium").icon("ZOMBIE_HEAD")
 *         .scope(ChallengeScope.LIFETIME)
 *         .objective(ChallengeObjective.of("myaddon:zombie_kill").amount(50).build())
 *         .rewards(List.of(ChallengeReward.points(25)))
 *         .build());
 *
 * // Whenever a player kills a zombie in a match:
 * challenges.trigger(ObjectiveTrigger.of(player, "myaddon:zombie_kill").attribute("weapon", "IRON_SWORD").build());
 * }</pre>
 *
 * <p>Every registration ends on its own when its owner disables.
 *
 * <h2>Lifecycle events</h2>
 * <p>{@link dev.itsharshxd.zentrix.api.events.challenge.ChallengeStartEvent},
 * {@link dev.itsharshxd.zentrix.api.events.challenge.ChallengeProgressEvent} (cancellable, amount
 * mutable), {@link dev.itsharshxd.zentrix.api.events.challenge.ChallengeCompleteEvent},
 * {@link dev.itsharshxd.zentrix.api.events.challenge.ChallengeFailEvent},
 * {@link dev.itsharshxd.zentrix.api.events.challenge.ChallengeClaimEvent} (cancellable, rewards
 * mutable), {@link dev.itsharshxd.zentrix.api.events.challenge.ChallengeResetEvent} (cancellable),
 * {@link dev.itsharshxd.zentrix.api.events.challenge.ChallengeRotationEvent} (selection mutable),
 * {@link dev.itsharshxd.zentrix.api.events.challenge.ChallengeLevelUpEvent} and
 * {@link dev.itsharshxd.zentrix.api.events.challenge.ChallengeTrackEvent}.
 *
 * @since 1.17.0
 */
public interface ChallengeService {

    /**
     * Whether challenges are in play: {@code enabled} in {@code gameplay/challenges.yml}. While
     * they are not, nothing counts and every operation completes as unavailable.
     */
    boolean isEnabled();

    // ------------------------------------------------------------------
    // The catalog
    // ------------------------------------------------------------------

    /** Every challenge, the server's own first in file order, then addons' in registration order. */
    @NotNull
    List<ChallengeDefinition> getChallenges();

    @NotNull
    Optional<ChallengeDefinition> getChallenge(@NotNull String id);

    /** The categories, in their configured order. */
    @NotNull
    List<ChallengeCategory> getCategories();

    /** The difficulties, easiest first. */
    @NotNull
    List<ChallengeDifficulty> getDifficulties();

    /**
     * Adds a challenge to the catalog. Its category and difficulty must exist, its objective and
     * fail rules must use registered types, and its rewards registered reward types.
     *
     * @param definition a challenge whose ID is in the owner's namespace, such as
     *                   {@code myaddon:zombie_hunter}
     * @throws IllegalArgumentException when the ID is taken, not namespaced, or the definition
     *                                  does not validate; the message says why
     */
    @NotNull
    ChallengeRegistration register(@NotNull Plugin owner, @NotNull ChallengeDefinition definition);

    /**
     * Turns any challenge on or off until the next reload, keeping everyone's progress. To change a
     * server challenge for good, edit {@code content/challenges.yml} or use {@code /zx challenges}.
     *
     * @return false when there is no such challenge
     */
    boolean setEnabled(@NotNull String id, boolean enabled);

    // ------------------------------------------------------------------
    // Building blocks
    // ------------------------------------------------------------------

    /**
     * Adds an objective type challenges can count.
     *
     * @throws IllegalArgumentException when the key is not in a namespace, or is taken
     */
    @NotNull
    Registration registerObjectiveType(@NotNull Plugin owner, @NotNull ObjectiveType type);

    /**
     * Adds a condition with its own logic.
     *
     * @throws IllegalArgumentException when the key is not in a namespace, or is taken
     */
    @NotNull
    Registration registerConditionType(@NotNull Plugin owner, @NotNull ConditionType type);

    /**
     * Adds a reward type challenges can grant.
     *
     * @throws IllegalArgumentException when the key is not in a namespace, or is taken
     */
    @NotNull
    Registration registerRewardType(@NotNull Plugin owner, @NotNull RewardType type);

    /** Every objective type, built-in and registered. */
    @NotNull
    Collection<ObjectiveType> getObjectiveTypes();

    /** The keys of every condition with logic of its own, built-in and registered. */
    @NotNull
    Collection<String> getConditionTypes();

    /** The keys of every reward type, built-in and registered. */
    @NotNull
    Collection<String> getRewardTypes();

    /**
     * Counts one occurrence of an objective type for its player, as Zentrix counts its own: in
     * every challenge and rotation slot that uses the type and whose conditions and filters hold.
     * Spectators never progress, and a type counted only in matches counts only while the player
     * plays one.
     *
     * @return how many challenges and slots progressed
     */
    int trigger(@NotNull ObjectiveTrigger trigger);

    // ------------------------------------------------------------------
    // Progress
    // ------------------------------------------------------------------

    /** Where a player stands on one challenge, as stored. */
    @NotNull
    CompletableFuture<ChallengeProgress> getProgress(@NotNull UUID playerId, @NotNull String challengeId);

    /** Where a player stands on every challenge, by ID. */
    @NotNull
    CompletableFuture<Map<String, ChallengeProgress>> getAllProgress(@NotNull UUID playerId);

    /** An online player's standing on one challenge, from memory, without waiting. */
    @NotNull
    Optional<ChallengeProgress> getLoadedProgress(@NotNull Player player, @NotNull String challengeId);

    /**
     * Adds progress to a lifetime challenge, completing tiers it reaches, or, for a match
     * challenge, to the player's progress in their current match. Fires
     * {@link dev.itsharshxd.zentrix.api.events.challenge.ChallengeProgressEvent}.
     */
    @NotNull
    CompletableFuture<ChallengeProgress> addProgress(@NotNull UUID playerId, @NotNull String challengeId,
                                                     double amount);

    /**
     * Sets a lifetime challenge's stored progress outright. Completing a tier this way grants it;
     * lowering it below a completed tier does not take the tier away.
     */
    @NotNull
    CompletableFuture<ChallengeProgress> setProgress(@NotNull UUID playerId, @NotNull String challengeId,
                                                     double value);

    /** Completes every remaining tier of a challenge for a player, as if they had done it. */
    @NotNull
    CompletableFuture<ChallengeProgress> complete(@NotNull UUID playerId, @NotNull String challengeId);

    /**
     * Clears a player's progress, completion and claims on a challenge. Fires
     * {@link dev.itsharshxd.zentrix.api.events.challenge.ChallengeResetEvent}.
     *
     * @return whether anything was reset
     */
    @NotNull
    CompletableFuture<Boolean> reset(@NotNull UUID playerId, @NotNull String challengeId);

    /**
     * Clears everything a player has in the challenge system: progress, points, levels, claims,
     * streaks and rotation slots.
     */
    @NotNull
    CompletableFuture<Boolean> resetAll(@NotNull UUID playerId);

    /**
     * Grants the rewards of a challenge's completed tiers that wait to be claimed, as the menu's
     * claim does. A player in a game gets {@link ClaimResult#IN_GAME}: rewards are claimed in the
     * lobby only.
     */
    @NotNull
    CompletableFuture<ClaimResult> claim(@NotNull Player player, @NotNull String challengeId);

    /** A player's points, level and streak. */
    @NotNull
    CompletableFuture<ChallengeProfile> getProfile(@NotNull UUID playerId);

    /**
     * Gives or takes Challenge Points, levelling the player up as they reach new levels.
     *
     * @return completes with the new total
     */
    @NotNull
    CompletableFuture<Integer> addPoints(@NotNull UUID playerId, int points);

    // ------------------------------------------------------------------
    // Rotation
    // ------------------------------------------------------------------

    /**
     * Every rotation in force: the built-in ones that are enabled, then the custom ones under
     * {@code rotation.custom}, in their configured order.
     */
    @NotNull
    List<RotationType> getRotationTypes();

    /** The challenges drawn for the current period, before any player's rerolls. */
    @NotNull
    List<String> getRotation(@NotNull RotationType type);

    /**
     * The challenges a rotation would draw for the period a day falls in, without drawing it:
     * no event fires and nothing changes. Forced redraws of the current period are not included.
     *
     * @return empty when the rotation is off, or not active on that day
     */
    @NotNull
    List<String> previewRotation(@NotNull RotationType type, @NotNull java.time.LocalDate day);

    /** A player's current slots in a rotation, their rerolls applied. */
    @NotNull
    CompletableFuture<List<RotationSlot>> getRotation(@NotNull UUID playerId, @NotNull RotationType type);

    /** How long until a rotation draws its next set. */
    @NotNull
    Duration getTimeUntilReset(@NotNull RotationType type);

    /**
     * Draws a new set for a rotation now, on this server, as {@code /zx challenges rotate} does.
     * Players' progress in the old slots is dropped.
     */
    void rotate(@NotNull RotationType type);

    // ------------------------------------------------------------------
    // Tracking
    // ------------------------------------------------------------------

    /**
     * How many challenges a player may track in their action bar during a match:
     * {@code notifications.tracked-challenges} in {@code gameplay/challenges.yml}, 0 while tracking
     * is off.
     */
    int getTrackedLimit();

    /**
     * The challenges an online player tracks, in the order their action bar shows them, at most
     * {@link #getTrackedLimit()}. Ones completed for good, or gone from where they were tracked,
     * are left out; a repeatable one completed for now stays.
     *
     * @return empty while tracking is off or the player's data is not loaded
     */
    @NotNull
    List<TrackedChallenge> getTracked(@NotNull Player player);

    /**
     * Starts tracking a challenge for an online player, after those already tracked: in Browse,
     * or in one of their current rotation slots. While they track as many as they may, it takes
     * the place of their last auto-tracked one. Fires
     * {@link dev.itsharshxd.zentrix.api.events.challenge.ChallengeTrackEvent}.
     *
     * @param rotation the rotation whose slot to track, or null for the challenge in Browse
     * @return false, changing nothing, while tracking is off or the player's data is not loaded,
     * when the challenge cannot be tracked (completed, turned off, locked, a secret, outside its
     * dates, or not in the player's slots), when it is tracked already, or when the player tracks
     * as many as they may by their own choice
     */
    boolean track(@NotNull Player player, @Nullable RotationType rotation, @NotNull String challengeId);

    /**
     * Stops tracking a challenge for an online player. Fires
     * {@link dev.itsharshxd.zentrix.api.events.challenge.ChallengeTrackEvent}.
     *
     * @param rotation the rotation whose slot is tracked, or null for the challenge in Browse
     * @return false when the player was not tracking it
     */
    boolean untrack(@NotNull Player player, @Nullable RotationType rotation, @NotNull String challengeId);

    // ------------------------------------------------------------------
    // Menus
    // ------------------------------------------------------------------

    /**
     * Opens the {@code /challenges} menu for a player, as the command does; for an NPC or a menu
     * of your own.
     *
     * @return false when challenges are disabled or the player lacks {@code zentrix.challenges}
     */
    boolean openMenu(@NotNull Player player);
}
