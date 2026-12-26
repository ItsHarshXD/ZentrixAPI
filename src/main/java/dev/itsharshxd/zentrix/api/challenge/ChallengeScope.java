package dev.itsharshxd.zentrix.api.challenge;

/**
 * How a challenge's progress is counted while its set lasts. Every scope but {@link #SET} asks for
 * the objective to be reached within one match, so its challenges can use time windows, sequences,
 * consecutive objectives and fail rules. Whatever the scope, progress starts from nothing once the
 * set changes.
 *
 * @since 1.17.0
 */
public enum ChallengeScope {

    /** The objective is reached within one match, once. */
    MATCH,

    /**
     * Progress adds up over every match until the set changes. These challenges can have tiers.
     * Their objective is a single one without a time window or fail rules, which only make sense
     * within one match.
     */
    SET,

    /**
     * The objective is reached in several matches, at most once in each:
     * {@link ChallengeDefinition#getTimes()} says in how many.
     */
    MATCHES,

    /**
     * The objective is reached in several matches in a row, {@link ChallengeDefinition#getTimes()}
     * of them. A match the challenge counts in that ends without it starts the row over, leaving
     * early included; one it does not count in changes nothing.
     */
    MATCH_STREAK,

    /**
     * The objective is reached on several different days, within one match on each:
     * {@link ChallengeDefinition#getTimes()} says on how many. A day starts at the server's
     * {@code reset-time}.
     */
    DAYS;

    /** Whether the objective is to be reached within one match: every scope but {@link #SET}. */
    public boolean isWithinMatch() {
        return this != SET;
    }

    /** Whether the objective is to be reached more than once, as {@link ChallengeDefinition#getTimes()} says. */
    public boolean isRepeated() {
        return this == MATCHES || this == MATCH_STREAK || this == DAYS;
    }
}
