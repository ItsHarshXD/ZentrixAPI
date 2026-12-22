package dev.itsharshxd.zentrix.api.cosmetics;

/**
 * How one viewer should see one cosmetic, by their {@link CosmeticDisplaySettings}. Zentrix draws
 * its own cosmetics this way; an addon drawing its own asks
 * {@link CosmeticsService#getView(org.bukkit.entity.Player, java.util.UUID)} per viewer:
 *
 * <pre>{@code
 * for (Player viewer : wearer.getWorld().getPlayers()) {
 *     switch (cosmetics.getView(viewer, wearer.getUniqueId())) {
 *         case FULL -> viewer.spawnParticle(Particle.FLAME, at, 40, 0.3, 0.3, 0.3, 0.01);
 *         case REDUCED -> viewer.spawnParticle(Particle.FLAME, at, 8, 0.3, 0.3, 0.3, 0.01);
 *         case HIDDEN -> { }
 *     }
 * }
 * }</pre>
 *
 * @since 1.17.0
 */
public enum CosmeticView {
    /** Everything, as designed. */
    FULL,
    /**
     * Toned down for slower computers and players sensitive to flashing: far fewer particles -
     * Zentrix sends about a sixth of them - and no fireworks, lightning or other flashes. Models
     * and worn items still show.
     */
    REDUCED,
    /** Nothing of it: the viewer hides other players' cosmetics. */
    HIDDEN
}
