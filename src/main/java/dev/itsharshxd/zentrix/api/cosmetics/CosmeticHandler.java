package dev.itsharshxd.zentrix.api.cosmetics;

import java.util.List;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * What an addon implements for a cosmetic type it registers with
 * {@link CosmeticsService#registerType}: the cosmetics there are, and what they do.
 *
 * <p>Zentrix does the rest as it does for its own categories: it stores who owns and chose what,
 * lists the type in {@code /cosmetics}, checks permissions, sells cosmetics that have a price, and
 * calls this handler when one of them should show.
 *
 * <p>Every method is called on the main thread. One that throws is logged and skipped, so a
 * failing handler cannot break a match or a menu.
 *
 * <p>Players choose in {@code /cosmetics} what they see of cosmetics: other players' hidden, and
 * effects reduced. Since 1.17.0, show what a handler draws to each viewer as
 * {@link CosmeticsService#getView(Player, java.util.UUID)} says, apply a change through
 * {@link dev.itsharshxd.zentrix.api.events.cosmetics.CosmeticDisplayChangeEvent}, and tone a
 * preview down when {@link CosmeticPreview#reducedEffects()}. A player who chose Random is
 * triggered with that match's pick.
 *
 * <pre>{@code
 * public final class HatHandler implements CosmeticHandler {
 *     public List<CosmeticDefinition> getCosmetics() {
 *         return hats.values().stream().map(Hat::definition).toList();
 *     }
 *
 *     public void onTrigger(CosmeticTrigger trigger) {
 *         switch (trigger.moment()) {
 *             case GAME_START -> wear(trigger.player(), trigger.cosmetic().getId());
 *             case GAME_LEAVE -> takeOff(trigger.player());
 *             default -> { }
 *         }
 *     }
 *
 *     public boolean startPreview(Player player, CosmeticDefinition cosmetic, Runnable onFinish) {
 *         wear(player, cosmetic.getId());
 *         Bukkit.getScheduler().runTaskLater(plugin, () -> {
 *             takeOff(player);
 *             onFinish.run();
 *         }, 100L);
 *         return true;
 *     }
 * }
 * }</pre>
 *
 * @since 1.11.0
 */
public interface CosmeticHandler {

    /**
     * Every cosmetic of the type, in the order menus list them. Asked whenever Zentrix needs them,
     * so a reload of the addon's own configuration shows at once; keep it quick.
     *
     * <p>A cosmetic removed from the list stays owned by those who own it, and counts again once
     * it is listed again. IDs must be unique; a repeated one is ignored.
     */
    @NotNull
    List<CosmeticDefinition> getCosmetics();

    /**
     * A player's equipped cosmetic of this type, triggered at one of the moments the type's
     * definition lists. A {@link dev.itsharshxd.zentrix.api.events.cosmetics.CosmeticTriggerEvent}
     * listener may have skipped it.
     */
    default void onTrigger(@NotNull CosmeticTrigger trigger) {
    }

    /**
     * What an online player has equipped of this type changed: they chose another, it was taken
     * away or expired, or their cosmetics were read as they joined. For a cosmetic that shows
     * outside matches, such as in the lobby. Not called as players leave the server.
     *
     * @param equipped the cosmetic now in effect, or null when there is none
     */
    default void onEquippedChange(@NotNull Player player, @Nullable CosmeticDefinition equipped) {
    }

    /**
     * Shows a cosmetic to a player for a while, as the cosmetics menu's right-click does, where
     * and how the server chose.
     *
     * <p>In the showcase, the player is taken to a viewing spot and watches a still model of
     * themselves: show the cosmetic at {@link CosmeticPreview#location()}, not on the player.
     * This default calls {@link #startPreview(Player, CosmeticDefinition, Runnable)}, which shows
     * on the player, so a handler that can only do that still works there.
     *
     * <p>Zentrix closes the menu first and opens it again once {@code onFinish} runs.
     *
     * @param preview  where the preview shows, and whether it is in the showcase
     * @param onFinish to run once the preview has finished on its own; not after
     *                 {@link #stopPreview}
     * @return whether it shows; false, the default, when this type has no previews
     * @since 1.13.0
     */
    default boolean startPreview(@NotNull Player player, @NotNull CosmeticDefinition cosmetic,
                                 @NotNull CosmeticPreview preview, @NotNull Runnable onFinish) {
        return startPreview(player, cosmetic, onFinish);
    }

    /**
     * Shows a cosmetic to a player for a while, on the player, as the cosmetics menu's
     * right-click does in place.
     *
     * <p>Called by the default
     * {@link #startPreview(Player, CosmeticDefinition, CosmeticPreview, Runnable)} for a handler
     * that does not override the location-aware form. Zentrix closes the menu first and opens it
     * again once {@code onFinish} runs.
     *
     * @param onFinish to run once the preview has finished on its own; not after
     *                 {@link #stopPreview}
     * @return whether it shows; false, the default, when this type has no previews
     */
    default boolean startPreview(@NotNull Player player, @NotNull CosmeticDefinition cosmetic,
                                 @NotNull Runnable onFinish) {
        return false;
    }

    /**
     * Ends a player's preview early: they started another, left, or an addon asked. Called only
     * while a preview this handler started has not finished.
     */
    default void stopPreview(@NotNull Player player) {
    }

    /**
     * The type was unregistered, by its owner or because the owning plugin is disabling. Previews
     * still showing have been stopped; anything else the type keeps up, such as worn items,
     * should be undone here.
     */
    default void onUnregister() {
    }
}
