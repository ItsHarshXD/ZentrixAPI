package dev.itsharshxd.zentrix.api.victory;

import java.util.List;
import java.util.Optional;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * Victory effects: the catalog winners choose from and the previews of the cosmetics menu.
 *
 * <p>When a match is won, each winner still in it plays the victory effect they chose and own -
 * see {@link dev.itsharshxd.zentrix.api.cosmetics.CosmeticsService} - or the server's default.
 * {@link dev.itsharshxd.zentrix.api.events.victory.VictoryEffectEvent} lets an addon change or
 * suppress those choices before playback starts. A victory effect that fails never delays the
 * match's restart.
 *
 * <p>Victory effects are part of every edition, Free included. Methods that change something must
 * be called on the main thread.
 *
 * <p>Replaces {@code CelebrationService}, which still works.
 *
 * @since 1.17.0
 */
public interface VictoryEffectService {

    /** Whether victory effects exist on this server. */
    boolean isAvailable();

    /** Every victory effect, in the server's order. */
    @NotNull
    List<VictoryEffectDefinition> getVictoryEffects();

    /** The victory effect with this ID. */
    @NotNull
    Optional<VictoryEffectDefinition> getVictoryEffect(@NotNull String id);

    /** The victory effect winners play when they chose none. */
    @NotNull
    Optional<VictoryEffectDefinition> getDefaultVictoryEffect();

    /**
     * Plays a victory effect for one player only, wherever they are, as the cosmetics menu previews
     * it; nobody else sees or hears it. Refused while the player is in a game (its waiting lobby
     * included), spectating, dead, riding or gliding.
     *
     * @return whether anything plays
     */
    boolean preview(@NotNull Player player, @NotNull String victoryEffectId);

    /** Ends the player's preview, if one plays. */
    void stopPreview(@NotNull Player player);
}
