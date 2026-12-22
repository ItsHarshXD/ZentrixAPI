package dev.itsharshxd.zentrix.api.scenario;

/**
 * The value kinds a scenario setting can declare.
 *
 * <p>The type decides how a value is validated, how the management GUI edits it, and how it is
 * written back to {@code scenarios.yml}.
 *
 * @since 1.6.0
 */
public enum ScenarioSettingType {

    /** A toggle, edited by clicking. */
    BOOLEAN,

    /** A whole number bounded by the setting's minimum and maximum. */
    INTEGER,

    /** A fractional number bounded by the setting's minimum and maximum. */
    DECIMAL,

    /** Free text, captured from chat. */
    STRING,

    /** One of the setting's allowed values, cycled by clicking. */
    ENUM,

    /** A list of free-text values, edited through chat. */
    STRING_LIST,

    /** A single Bukkit {@code Material} name. */
    MATERIAL,

    /** A list of Bukkit {@code Material} names. */
    MATERIAL_LIST,

    /**
     * A list of entries whose fields the scenario declares itself, through a
     * {@link ScenarioEntrySchema}.
     *
     * <p>One field makes a plain list, two make a list of pairs, more make whatever the scenario
     * needs. Zentrix validates every field against its declaration, edits entries in a dedicated
     * management screen, writes them to {@code scenarios.yml} as a list of maps, and freezes them
     * into a match's settings snapshot like any other value.
     *
     * @since 1.6.0
     */
    STRUCTURED_LIST,

    /**
     * A sound, stored as its key: a registry key such as {@code entity.player.levelup}, or a
     * resource-pack sound. An empty value means silence.
     *
     * <p>The management GUI chooses it from the server's sounds, with silence and manual entry for
     * resource-pack sounds; a legacy Bukkit constant such as {@code ENTITY_PLAYER_LEVELUP} is read
     * as the key it names.
     *
     * @since 1.17.0
     */
    SOUND,

    /**
     * The ID of a phase from {@code gameplay/phases.yml}. An empty value means no phase.
     *
     * <p>The management GUI steps through the server's phases in order, with typing as the fallback
     * for a phase that does not exist yet.
     *
     * @since 1.17.0
     */
    PHASE
}
