package dev.itsharshxd.zentrix.api.loot;

/**
 * Origin metadata retained for a serialized loot item.
 *
 * <p>More origins may be added as Zentrix supports more item plugins, so a {@code switch} over
 * this type should keep a default branch.
 */
public enum LootItemSourceType {
    COPIED,
    ITEMSADDER,
    NEXO,
    /**
     * A CraftEngine item, identified as {@code namespace:id}.
     *
     * @since 1.17.0
     */
    CRAFTENGINE,
    /**
     * An MMOItems item, identified as {@code TYPE:ID}. The stored stack keeps the stats MMOItems
     * generated for it when it was added.
     *
     * @since 1.17.0
     */
    MMOITEMS,
    /**
     * An item linked by its full identifier, such as {@code custom:key} or
     * {@code itemsadder:namespace:id}: chosen from the item list or typed, as challenge rewards,
     * phases and scenarios name items. Spawned loot follows later changes to the item's
     * definition; the serialized stack is the fallback while the identifier does not resolve.
     *
     * @since 1.17.0
     */
    LINKED
}
