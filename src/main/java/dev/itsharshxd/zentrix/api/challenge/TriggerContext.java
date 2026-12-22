package dev.itsharshxd.zentrix.api.challenge;

import dev.itsharshxd.zentrix.api.game.ZentrixGame;
import java.util.Optional;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * A trigger as conditions see it: the trigger's own attributes, then those of the match the
 * player is in, read only when a condition asks.
 *
 * <p>Match attributes every trigger in a match has:
 * <ul>
 *   <li>{@code game-type}, {@code class}, {@code scenario} (every active scenario), {@code dimension}
 *       ({@code overworld}, {@code nether}, {@code end} or {@code deathmatch}), {@code phase} and
 *       {@code phase-number};</li>
 *   <li>{@code match-time} (seconds since the match started), {@code deathmatch} (whether it has
 *       begun), {@code team-mode}, {@code team-size}, {@code teammates} (other members of the
 *       player's team), {@code alive-teammates}, {@code players} (how many the match started with),
 *       {@code alive-players} and {@code kills} (the player's in this match);</li>
 *   <li>{@code health} (in health points, 20 is full), {@code armor} and {@code armor-best}
 *       (the lowest and highest tier the player wears: {@code none}, {@code leather}, {@code golden},
 *       {@code chainmail}, {@code iron}, {@code diamond}, {@code netherite}), {@code in-party},
 *       {@code outside-border} and {@code cornucopia-distance}.</li>
 * </ul>
 *
 * @since 1.17.0
 */
public interface TriggerContext {

    @NotNull
    Player getPlayer();

    /** The objective type the trigger is of. */
    @NotNull
    String getType();

    /** What the trigger is worth. */
    double getAmount();

    /** The match the player is in, if any. */
    @NotNull
    Optional<ZentrixGame> getGame();

    /**
     * An attribute: the trigger's own when it has one by that name, otherwise the match's.
     *
     * @param name lowercase, words joined by {@code -}
     */
    @NotNull
    Optional<Object> getAttribute(@NotNull String name);
}
