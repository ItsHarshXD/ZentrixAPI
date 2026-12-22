package dev.itsharshxd.zentrix.api.cosmetics;

import java.util.Objects;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

/**
 * One rarity the server owner set up in {@code content/cosmetics/rarities.yml}, such as
 * {@code legendary}. A snapshot: a reload of the file does not change it.
 *
 * <p>Cosmetics of every type may be tagged with a rarity: Zentrix's own by the owner, an addon's
 * by the rarity label of its {@link CosmeticDefinition}, which names a rarity by its ID or name.
 * Menus show it, sort by it and filter by it.
 *
 * @param id   the ID cosmetics are tagged with: lower case, words joined by {@code -}
 * @param name how it reads in menus, in Zentrix's colour format, such as {@code &#FFAA00Legendary}
 * @param icon the item menus show for it, such as the cosmetics menu's rarity filter
 * @param rank its place among the rarities, from {@code 0} for the most common; higher is rarer
 * @since 1.17.0
 */
public record CosmeticRarity(@NotNull String id, @NotNull String name, @NotNull Material icon, int rank)
        implements Comparable<CosmeticRarity> {

    public CosmeticRarity {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(icon, "icon");
        if (rank < 0) {
            throw new IllegalArgumentException("A rarity's rank cannot be negative: " + rank);
        }
    }

    /** Whether this rarity is rarer than another. */
    public boolean isRarerThan(@NotNull CosmeticRarity other) {
        return rank > other.rank;
    }

    /** Orders from the most common to the rarest. */
    @Override
    public int compareTo(@NotNull CosmeticRarity other) {
        return Integer.compare(rank, other.rank);
    }
}
