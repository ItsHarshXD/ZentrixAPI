package dev.itsharshxd.zentrix.api.challenge;

/**
 * How the triggers that match an objective add up to its progress.
 *
 * @since 1.17.0
 */
public enum ObjectiveMode {

    /** Adds each trigger's amount: damage dealt in hearts, blocks travelled, kills. The default. */
    SUM,

    /** Adds one per matching trigger, whatever its amount. */
    COUNT,

    /** Keeps the best single trigger: the longest glide, the farthest shot. */
    MAX,

    /**
     * Counts distinct values of one attribute, such as the classes a player won with. The
     * attribute is named by {@link ChallengeObjective#getDistinctAttribute()}; a trigger whose
     * attribute holds several values (the scenarios of a match) adds each of them.
     */
    DISTINCT
}
