package dev.itsharshxd.zentrix.api.challenge;

/**
 * How a claim went.
 *
 * @since 1.17.0
 */
public enum ClaimResult {
    /** Rewards were granted. */
    CLAIMED,
    /** Nothing was waiting to be claimed. */
    NOTHING_TO_CLAIM,
    /** A {@link dev.itsharshxd.zentrix.api.events.challenge.ChallengeClaimEvent} listener cancelled it. */
    CANCELLED,
    /**
     * The player is in a game - waiting, playing or spectating - where rewards are an advantage.
     * Nothing was granted or recorded; the rewards wait to be claimed in the lobby.
     */
    IN_GAME,
    /** The player's data is not loaded, or storage is not running. */
    UNAVAILABLE,
    /** Storage refused the change; nothing was granted. */
    FAILED;

    public boolean isSuccess() {
        return this == CLAIMED;
    }
}
