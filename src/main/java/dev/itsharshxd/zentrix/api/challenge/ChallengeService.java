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

/**
 * Challenges: goals players complete in matches for Challenge Points, levels and rewards.
 *
 * <p>Players see and progress the challenges in the current {@linkplain ChallengeSet sets}, such
 * as a daily and a weekly one; each set is replaced by a fresh one after its period, for everyone
 * alike. The catalog the sets are drawn from comes from {@code content/challenges/}; addons add to
 * it, and to the objective, condition and reward types challenges are built from. Players'
 * progress and the current sets are stored with the rest of the data, so servers sharing a
 * database share them too.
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
 *         .sets(List.of("weekly")).difficulty("medium").icon("ZOMBIE_HEAD")
 *         .scope(ChallengeScope.SET)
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
 * {@link dev.itsharshxd.zentrix.api.events.challenge.ChallengeSetDrawEvent} (selection mutable),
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

    /**
     * Every challenge, in a current set or not: the server's own first in file order, then
     * addons' in registration order.
     */
    @NotNull
    List<ChallengeDefinition> getChallenges();

    @NotNull
    Optional<ChallengeDefinition> getChallenge(@NotNull String id);

    /** The difficulties, easiest first. */
    @NotNull
    List<ChallengeDifficulty> getDifficulties();

    /**
     * Adds a challenge to the catalog, to be drawn into the sets it names from their next draw on.
     * Its difficulty must exist, its objective and fail rules must use registered types, and its
     * rewards registered reward types.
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
     * server challenge for good, edit its file in {@code content/challenges/} or use
     * {@code /zx challenges}.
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
     * every challenge of the current sets that uses the type and whose conditions and filters
     * hold. Spectators never progress, and a type counted only in matches counts only while the
     * player plays one.
     *
     * @return how many challenges progressed
     */
    int trigger(@NotNull ObjectiveTrigger trigger);

    // ------------------------------------------------------------------
    // Sets
    // ------------------------------------------------------------------

    /** Every set, shortest period first, one outside its dates included. */
    @NotNull
    List<ChallengeSet> getSets();

    @NotNull
    Optional<ChallengeSet> getSet(@NotNull String setId);

    /**
     * The challenges a set holds now, by ID, in its order. Empty for a set that does not exist or
     * is outside its dates, and until the sets are read as the server starts.
     *
     * <p>A match keeps the sets it started with, so a player in one may still progress the
     * challenges of the set before; {@link #getSetProgress} reads what they progress.
     */
    @NotNull
    List<String> getCurrentChallenges(@NotNull String setId);

    /** The set a challenge is in now, or empty when it is in none. */
    @NotNull
    Optional<ChallengeSet> getCurrentSet(@NotNull String challengeId);

    /** How long until a set changes; empty when it is not in play or never does. */
    @NotNull
    Optional<Duration> getTimeUntilChange(@NotNull String setId);

    /**
     * Draws a set again now, for every server sharing the database, as
     * {@code /zx challenges redraw} does. Everyone starts over on its challenges, and what they
     * have not claimed is paid out to them.
     *
     * @return completes with whether it was drawn: false for a set that does not exist or is
     * outside its dates
     */
    @NotNull
    CompletableFuture<Boolean> redraw(@NotNull String setId);

    /** Where a player stands on a set; empty when it is not in play or not theirs to play. */
    @NotNull
    CompletableFuture<Optional<ChallengeSetProgress>> getSetProgress(@NotNull UUID playerId, @NotNull String setId);

    // ------------------------------------------------------------------
    // Progress
    // ------------------------------------------------------------------

    /** Where a player stands on one challenge, as stored; nothing for one in no current set. */
    @NotNull
    CompletableFuture<ChallengeProgress> getProgress(@NotNull UUID playerId, @NotNull String challengeId);

    /** Where a player stands on every challenge of the current sets, by ID. */
    @NotNull
    CompletableFuture<Map<String, ChallengeProgress>> getAllProgress(@NotNull UUID playerId);

    /** An online player's standing on one challenge, from memory, without waiting. */
    @NotNull
    Optional<ChallengeProgress> getLoadedProgress(@NotNull Player player, @NotNull String challengeId);

    /**
     * Adds progress to a challenge of the current sets: to its total for a
     * {@link ChallengeScope#SET} one, completing tiers it reaches; to the matches or days counted
     * for a {@linkplain ChallengeScope#isRepeated() repeated} one; to the player's current match
     * for a {@link ChallengeScope#MATCH} one. Fires
     * {@link dev.itsharshxd.zentrix.api.events.challenge.ChallengeProgressEvent}. Changes nothing
     * for a challenge in no current set.
     */
    @NotNull
    CompletableFuture<ChallengeProgress> addProgress(@NotNull UUID playerId, @NotNull String challengeId,
                                                     double amount);

    /**
     * Sets what {@link #addProgress} adds to outright. Completing a tier this way grants it;
     * lowering it below a completed tier does not take the tier away.
     */
    @NotNull
    CompletableFuture<ChallengeProgress> setProgress(@NotNull UUID playerId, @NotNull String challengeId,
                                                     double value);

    /** Completes every remaining tier of a challenge of the current sets, as if the player had done it. */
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

    /** Clears everything a player has in the challenge system: progress, points, levels, claims and streaks. */
    @NotNull
    CompletableFuture<Boolean> resetAll(@NotNull UUID playerId);

    /**
     * Grants the rewards of a challenge's completed tiers that wait to be claimed, as the menu's
     * claim does. A player in a game gets {@link ClaimResult#IN_GAME}: rewards are claimed in the
     * lobby only. Rewards left unclaimed as a set changes are granted on their own.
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
    // Tracking
    // ------------------------------------------------------------------

    /**
     * How many challenges a player may track in their action bar during a match:
     * {@code notifications.max-tracked-challenges} in {@code gameplay/challenges.yml}, 0 while
     * tracking is off.
     */
    int getTrackedLimit();

    /**
     * The challenges an online player tracks, in the order their action bar shows them, at most
     * {@link #getTrackedLimit()}. Ones completed, or no longer in a current set, are left out.
     *
     * @return empty while tracking is off or the player's data is not loaded
     */
    @NotNull
    List<TrackedChallenge> getTracked(@NotNull Player player);

    /**
     * Starts tracking a challenge of the current sets for an online player, after those already
     * tracked. While they track as many as they may, it takes the place of their last auto-tracked
     * one. Fires {@link dev.itsharshxd.zentrix.api.events.challenge.ChallengeTrackEvent}.
     *
     * @return false, changing nothing, while tracking is off or the player's data is not loaded,
     * when the challenge cannot be tracked (completed, turned off, a secret, or in no set of
     * theirs), when it is tracked already, or when the player tracks as many as they may by their
     * own choice
     */
    boolean track(@NotNull Player player, @NotNull String challengeId);

    /**
     * Stops tracking a challenge for an online player. Fires
     * {@link dev.itsharshxd.zentrix.api.events.challenge.ChallengeTrackEvent}.
     *
     * @return false when the player was not tracking it
     */
    boolean untrack(@NotNull Player player, @NotNull String challengeId);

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
