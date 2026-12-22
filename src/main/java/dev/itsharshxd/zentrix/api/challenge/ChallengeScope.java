package dev.itsharshxd.zentrix.api.challenge;

/**
 * Where a challenge's progress lives.
 *
 * @since 1.17.0
 */
public enum ChallengeScope {

    /**
     * The objective must be met within one match. Progress is kept in memory for that match and
     * starts again from zero in the next one; only the completion is stored. Match challenges can
     * use time windows, sequences, consecutive objectives and fail rules.
     */
    MATCH,

    /**
     * Progress adds up across matches and is stored with the player's data. Lifetime challenges
     * can have tiers. Their objective is a single objective without a time window, sequence or
     * fail rule, since those only make sense inside one match.
     */
    LIFETIME
}
