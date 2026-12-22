package dev.itsharshxd.zentrix.api.celebration;

import java.util.List;
import java.util.Optional;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * The former name of {@link dev.itsharshxd.zentrix.api.victory.VictoryEffectService}. It still
 * works and reads the same victory effects.
 *
 * @since 1.8.0
 * @deprecated since 1.17.0, use {@link dev.itsharshxd.zentrix.api.victory.VictoryEffectService}
 */
@Deprecated(since = "1.17.0")
public interface CelebrationService {

    /** Whether victory effects exist on this server. */
    boolean isAvailable();

    /** Every victory effect, in the server's order. */
    @NotNull
    List<CelebrationDefinition> getCelebrations();

    /** The victory effect with this ID. */
    @NotNull
    Optional<CelebrationDefinition> getCelebration(@NotNull String id);

    /** The victory effect winners play when they chose none. */
    @NotNull
    Optional<CelebrationDefinition> getDefaultCelebration();

    /**
     * Plays a victory effect for one player only, wherever they are, as the cosmetics menu previews
     * it; nobody else sees or hears it. Refused while the player is in a game (its waiting lobby
     * included), spectating, dead, riding or gliding.
     *
     * @return whether anything plays
     */
    boolean preview(@NotNull Player player, @NotNull String celebrationId);

    /** Ends the player's preview, if one plays. */
    void stopPreview(@NotNull Player player);
}
