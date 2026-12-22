package dev.itsharshxd.zentrix.api.cosmetics;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * One cosmetic as menus show it, of a built-in category or an addon's type. A snapshot: later
 * edits do not change it.
 *
 * <p>Zentrix's own cosmetics have no price: they are granted, or unlocked by their permission.
 * Since 1.17.0 they carry the rarity the server owner tagged them with, if any. An addon's carry
 * whatever its {@link CosmeticDefinition} sets.
 *
 * @param type       the type it belongs to
 * @param id         the stable ID ownership is stored under
 * @param name       the display name, in Zentrix's colour format
 * @param icon       the icon menus show it with; a copy
 * @param lore       the description lines, in Zentrix's colour format
 * @param rarity     the rarity label, in Zentrix's colour format, or null for none: for
 *                   Zentrix's own cosmetics the name of their {@link CosmeticRarity}, for an
 *                   addon's the label as its {@link CosmeticDefinition} wrote it; use
 *                   {@code rarityId} to tell which of the server's rarities either is
 * @param permission the permission that unlocks it without owning it, or null for none
 * @param price      what it costs in Zentrix's currency, or null when it is not for sale
 * @param source     the name of the plugin that provides it, {@code Zentrix} for built-in ones
 * @param rarityId   the ID of its {@link CosmeticRarity} in {@code content/cosmetics/rarities.yml},
 *                   or null when it has none or its label names none there (since 1.17.0)
 * @since 1.11.0
 */
public record Cosmetic(
        @NotNull CosmeticTypeKey type,
        @NotNull String id,
        @NotNull String name,
        @NotNull ItemStack icon,
        @NotNull List<String> lore,
        @Nullable String rarity,
        @Nullable String permission,
        @Nullable Double price,
        @NotNull String source,
        @Nullable String rarityId) {

    public Cosmetic {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        icon = Objects.requireNonNull(icon, "icon").clone();
        lore = List.copyOf(lore);
        Objects.requireNonNull(source, "source");
        rarityId = rarityId == null || rarityId.isBlank() ? null : rarityId;
    }

    /** A cosmetic without a rarity of the server's, as API 1.11.0 described it. */
    public Cosmetic(
            @NotNull CosmeticTypeKey type,
            @NotNull String id,
            @NotNull String name,
            @NotNull ItemStack icon,
            @NotNull List<String> lore,
            @Nullable String rarity,
            @Nullable String permission,
            @Nullable Double price,
            @NotNull String source) {
        this(type, id, name, icon, lore, rarity, permission, price, source, null);
    }

    /**
     * The ID of its rarity in {@code content/cosmetics/rarities.yml}, when it has one; look the
     * rarity up with {@link CosmeticsService#getRarity(String)}.
     *
     * @since 1.17.0
     */
    @NotNull
    public Optional<String> getRarityId() {
        return Optional.ofNullable(rarityId);
    }

    /** A copy of the icon. */
    @Override
    @NotNull
    public ItemStack icon() {
        return icon.clone();
    }

    /** The rarity label, when there is one. */
    @NotNull
    public Optional<String> getRarity() {
        return Optional.ofNullable(rarity);
    }

    /** The permission that unlocks it, when there is one. */
    @NotNull
    public Optional<String> getPermission() {
        return Optional.ofNullable(permission);
    }

    /** What it costs; empty when it is not for sale. */
    @NotNull
    public OptionalDouble getPrice() {
        return price == null ? OptionalDouble.empty() : OptionalDouble.of(price);
    }

    /** Whether it can be bought with Zentrix's currency. */
    public boolean isForSale() {
        return price != null;
    }

    /** Whether Zentrix itself provides it. */
    public boolean isBuiltIn() {
        return type.isBuiltIn();
    }
}
