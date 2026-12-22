package dev.itsharshxd.zentrix.api.events.cosmetics;

import dev.itsharshxd.zentrix.api.cosmetics.CosmeticDisplaySettings;
import dev.itsharshxd.zentrix.api.cosmetics.CosmeticView;
import dev.itsharshxd.zentrix.api.events.ZentrixEvent;
import java.util.Objects;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * Called after what an online player sees of cosmetics changed: they changed their display
 * settings, through {@code /cosmetics} or {@code CosmeticsService#setDisplay}, or their stored
 * settings were read as they joined and differ from the server's defaults they saw until then.
 *
 * <p>An addon that shows cosmetics to other players - worn models, trails, auras - should apply
 * the new settings to what is already showing, such as hiding its entities from a player who now
 * hides other players' cosmetics:
 *
 * <pre>{@code
 * @EventHandler
 * public void onDisplayChange(CosmeticDisplayChangeEvent event) {
 *     Player viewer = event.getPlayer();
 *     for (Hat hat : hats.worn()) {
 *         if (event.getCurrent().viewOf(hat.wearer().equals(viewer)) == CosmeticView.HIDDEN) {
 *             viewer.hideEntity(plugin, hat.entity());
 *         } else {
 *             viewer.showEntity(plugin, hat.entity());
 *         }
 *     }
 * }
 * }</pre>
 *
 * <p>Main thread; only fired while a listener is registered.
 *
 * @since 1.17.0
 */
public final class CosmeticDisplayChangeEvent extends ZentrixEvent {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Player player;
    private final CosmeticDisplaySettings previous;
    private final CosmeticDisplaySettings current;

    public CosmeticDisplayChangeEvent(@NotNull Player player, @NotNull CosmeticDisplaySettings previous,
                                      @NotNull CosmeticDisplaySettings current) {
        super(false);
        this.player = Objects.requireNonNull(player, "player");
        this.previous = Objects.requireNonNull(previous, "previous");
        this.current = Objects.requireNonNull(current, "current");
    }

    /** The player whose display settings changed: the viewer. */
    @NotNull
    public Player getPlayer() {
        return player;
    }

    /** What they saw until now. */
    @NotNull
    public CosmeticDisplaySettings getPrevious() {
        return previous;
    }

    /** What they see from now on. */
    @NotNull
    public CosmeticDisplaySettings getCurrent() {
        return current;
    }

    /** Whether hiding other players' cosmetics changed. */
    public boolean isHideOthersChanged() {
        return previous.hideOthers() != current.hideOthers();
    }

    /** Whether reduced effects changed. */
    public boolean isReducedEffectsChanged() {
        return previous.reducedEffects() != current.reducedEffects();
    }

    /** How the player now sees a cosmetic: their own, or another player's. */
    @NotNull
    public CosmeticView viewOf(boolean own) {
        return current.viewOf(own);
    }

    @NotNull
    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
