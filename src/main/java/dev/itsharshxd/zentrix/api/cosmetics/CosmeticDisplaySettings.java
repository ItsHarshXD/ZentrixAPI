package dev.itsharshxd.zentrix.api.cosmetics;

import org.jetbrains.annotations.NotNull;

/**
 * What a player chose to see of cosmetics in {@code /cosmetics -> Display Settings}, with the
 * server's defaults from {@code settings.yml} applied where they chose nothing. A snapshot.
 *
 * <p>Zentrix applies it to its own cosmetics: hidden victory effects, gliders and cage effects of
 * other players, and fewer particles and no fireworks when reduced. Addons that draw cosmetics of
 * their own should honour it too, viewer by viewer, through
 * {@link CosmeticsService#getView(org.bukkit.entity.Player, java.util.UUID)}.
 *
 * @param hideOthers     whether other players' cosmetics are hidden from the player, for slower
 *                       computers; their own always show
 * @param reducedEffects whether effects show far fewer particles and no fireworks, for slower
 *                       computers and players sensitive to flashing; their own included
 * @param chosen         whether the player chose either setting themselves, rather than both
 *                       coming from the server's defaults
 * @since 1.17.0
 */
public record CosmeticDisplaySettings(boolean hideOthers, boolean reducedEffects, boolean chosen) {

    /** Everything shown in full, as for a player who chose nothing on a server with the shipped defaults. */
    public static final CosmeticDisplaySettings FULL = new CosmeticDisplaySettings(false, false, false);

    /**
     * How a viewer with these settings sees a cosmetic.
     *
     * @param own whether the cosmetic is the viewer's own
     */
    @NotNull
    public CosmeticView viewOf(boolean own) {
        if (!own && hideOthers) {
            return CosmeticView.HIDDEN;
        }
        return reducedEffects ? CosmeticView.REDUCED : CosmeticView.FULL;
    }
}
