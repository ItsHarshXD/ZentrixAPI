# Extending Zentrix: ownership, composition and coexistence

This guide explains how addon contributions are owned, ordered and cleaned up, so several addons
can customize the same Zentrix feature without depending on load order or on Zentrix internals.
It covers API 1.17.0. For threading and result semantics see [THREADING.md](THREADING.md).

## 1. Ways to customize a feature

Zentrix offers four kinds of extension point. Each service documents which one it uses.

| Kind | What it does | Examples |
|---|---|---|
| **Observe** | A notification after something happened. It cannot be cancelled. | `SpectatorStartEvent`, `CosmeticOwnershipChangeEvent`, `LootRefillEvent`, `CustomGameStateChangeEvent`, `SettingChangeEvent`, `IdentityUnmaskEvent` |
| **Intercept** | A Bukkit event fired *before* Zentrix applies a decision. Cancelling it or changing its documented mutable fields changes the outcome. | `ChatMessageEvent`, `ClassAbilityProcEvent`, `ClassKitGrantEvent`, `LootContainerFillEvent`, `RevivalItemConsumeEvent`, `GliderDeployEvent`, `VictoryEffectEvent` (`VictoryCelebrationEvent` before 1.17.0, which still works), `IdentityMaskEvent`, `CosmeticSelectEvent`, `CosmeticEquipEvent`, `CosmeticUnlockEvent`, `CosmeticPreviewEvent`, `CosmeticTriggerEvent`, `SpectatorCameraEvent` |
| **Contribute** | An owned registration that Zentrix consults every time a decision is made. | `GameplayHookService`, `ScoreboardService` sidebar contributors, `ItemService#registerItemProvider`, `PlaceholderService`, `LocaleService#registerMessages`, `CompassTrackerService#registerTargetFilter`, `CosmeticsService#registerType`, `GuiLayoutService#registerBackgroundCondition`, `GuiLayoutService#registerBackgroundResolver`, `ChallengeService#register`, `#registerObjectiveType`, `#registerConditionType`, `#registerRewardType` |
| **Operate** | A service method that performs the same operation a command or menu performs, with a result. | `CustomGameService#join`, `PhaseService#advancePhase`, `SettingsService#set`, `GameLootService#refill`, `RevivalService#checkRevival`, `CosmeticsService#grant`, `CosmeticsService#equip`, `CosmeticsService#purchase` |

Prefer the narrowest kind that does the job: observe when you only react, intercept when you need
to change one occurrence, contribute when you supply behavior for every occurrence.

## 2. Ownership and automatic release

Contribution registrations take the owning `Plugin` and return a
`dev.itsharshxd.zentrix.api.addon.Registration`:

- `owner()` is the plugin the registration belongs to. It must be enabled when registering.
- `isActive()` reports whether it is still in effect.
- `unregister()` ends it. Calling it twice is harmless.
- A registration ends on its own when its owner disables, even if the addon never unregisters, so
  no code of a disabled plugin is called afterwards and no stale class loader is kept.

Scenario registrations (`ScenarioService#register`) and identity masks (`IdentityHandle`) follow the
same rule with their own handle types.

Older registrations identified by an addon ID string - dynamic items, phases, game types,
broadcasts and recipes registered through their builders - are not owner-scoped. Remove them in
your `onDisable` if they must not outlive your addon.

### Namespaces

Identifiers you contribute live in your own namespace:

| Registry | Form | Reserved |
|---|---|---|
| Placeholders | `%zentrix_<namespace>:<key>%` | `zentrix` |
| Cosmetic types | `<plugin namespace>:<key>`, from `CosmeticTypeKey.of(plugin, key)` | `zentrix` |
| Challenges, objective, condition and reward types | `<namespace>:<name>` | `zentrix` |
| Menu background conditions and values | `<plugin namespace>:<name>`, from `MenuBackgroundCondition.nameOf(plugin, name)` | - |
| Item providers | `<namespace>:<id>` | `custom`, `itemsadder`, `nexo`, `minecraft`, `zentrix` |
| Locale messages | keys you register under your plugin | built-in keys can only be overridden through `registerOverrides` |

A namespace belongs to one active registration at a time; registering a taken namespace throws
`IllegalArgumentException` naming the current owner. Pick a namespace derived from your plugin name.

## 3. Ordering and conflicts

Every contribution point declares how several contributions combine.

| Extension point | Composition |
|---|---|
| Bukkit events | Bukkit priorities. Zentrix reads cancellation and mutable fields after every listener ran, so a `MONITOR` listener sees the final values and must not change them. |
| `GameplayHookService` | Active **scenarios of the match first**, in their usual descending-priority-then-ID order. Then addon handlers, higher `priority` first, equal priorities in registration order. The first answer that does not pass decides; later handlers are not asked. |
| `ScoreboardService` contributors | Higher `priority` first, equal priorities in registration order. Each contributor sees the previous one's result (a pipeline). |
| Item providers | Built-in prefixes (`custom:`, `itemsadder:`, `nexo:`) always win; then the provider owning the namespace; then vanilla materials. |
| Compass target filters | All filters must accept a target. |
| Locale overrides | Layered over the active locale file by `priority`; removing a layer restores the next value without rewriting the file. |
| Cosmetic types | One registration per key. Types list in `/cosmetics` after the built-in categories, in registration order. |
| Challenge registrations | One registration per key. Addon challenges list after the server's own, in registration order; `ChallengeProgressEvent` and `ChallengeClaimEvent` listeners see every change and run by Bukkit priority. |
| Menu background conditions and values | One registration per name. Server owners combine them with built-in conditions in `guis.yml`. |
| Menu background resolvers | Resolvers for the menu first, then those for every menu, each in registration order. The first one that does not `keep()` decides. |

Rules of thumb:

- Never rely on plugin load order. Use priorities where a point offers them.
- Return `HookOutcome.pass()` when you have no opinion, so other addons still get asked.
- A contributor that throws is logged under its owner and treated as having passed or changed
  nothing; the sidebar pipeline discards a failed contributor's partial changes.

## 4. Built-in defaults stay authoritative

Every extension point is opt-in. With no listener and no registration, Zentrix behaves exactly as it
does without addons, and most points cost a single check - events are only built while a listener
is registered. Defaults you change through an event apply to that one occurrence only; nothing
is persisted unless the operation says so (`SettingsService#set` and `CosmeticsService` changes are
persistent; events and contributions are not).

Some things stay with Zentrix whatever an addon does:

- Spectators stay isolated from gameplay. Chat recipients and broadcast audiences can be narrowed,
  never widened; spectator cameras only view living players of the watched match.
- Forced cleanup cannot be vetoed: leaving spectator mode, unmasking at match end, world cleanup
  and shutdown are notifications.
- Accounting stays single-sourced. Reward and statistic events change amounts or withhold them;
  they never let an addon credit the same outcome twice.
- Edition limits and licensing are not policy hooks. Check `PlatformService#getCapability` before
  relying on a Premium feature; Free-edition services report themselves unavailable.

## 5. Scenario versus ordinary addon

Write a **scenario** (`ScenarioService`) when the mechanic is something players vote on or a match
selects: it gets per-match settings, a store, owned tasks/listeners and failure isolation that
disables it for one match after repeated errors.

Write an **ordinary addon** with `GameplayHookService` and events when the mechanic applies to every
match, such as server-wide rules or integrations. It runs after the match's scenarios, so selected
scenarios keep deciding first.

## 6. Cosmetics: your own menu, your own types

`CosmeticsService` exposes the data and operations behind `/cosmetics` without any GUI helpers, so
an addon can draw its own menu, mixing in other plugins' cosmetics as it likes:

```java
CosmeticsService cosmetics = ZentrixAPI.get().getCosmeticsService();
for (CosmeticType type : cosmetics.getTypes()) {
    if (!type.available()) continue;                       // e.g. gliders in the Free edition
    for (CosmeticState state : cosmetics.getStates(player, type.key())) {
        Cosmetic cosmetic = state.cosmetic();              // name, icon, lore, rarity, price, source
        // state.owned(), state.unlocked(), state.selected(), state.equipped(), state.purchasable()
    }
}
cosmetics.equip(player, key, id);      // the player's own choice, with CosmeticSelect/EquipEvent
cosmetics.purchase(player, key, id);   // pays with Zentrix's currency, then unlocks
cosmetics.startPreview(player, key, id);
```

**Selected** is the stored choice; **equipped** is what is in effect - the choice while the player
can still use it, otherwise the type's default.

To add a type of your own, register a `CosmeticTypeDefinition` with a `CosmeticHandler`:

```java
Registration hats = cosmetics.registerType(this,
    CosmeticTypeDefinition.builder("hats")
        .name("&eHats")
        .icon(new ItemStack(Material.LEATHER_HELMET))
        .triggers(CosmeticMoment.GAME_START, CosmeticMoment.GAME_LEAVE)
        .previews(true)
        .build(),
    new HatHandler());   // lists CosmeticDefinitions, reacts to triggers, shows previews
```

It then shows in `/cosmetics`, is stored in every storage backend under
`cosmetics.addon.<namespace>.<key>`, honours each cosmetic's permission and price, and its handler
hears each player's equipped cosmetic at the listed `CosmeticMoment`s. Ownership survives the type
being unregistered and counts again once it returns. Custom types are Premium only.

When the server previews in the showcase, a type's `CosmeticHandler` is told to show at the
model's location: override
`startPreview(Player, CosmeticDefinition, CosmeticPreview, Runnable)` and use
`preview.location()`. The older `startPreview(Player, CosmeticDefinition, Runnable)` still runs,
on the player, for handlers that do not.

### Random, rarities and display settings (1.17.0)

```java
// Random: every match picks one of the cosmetics the player can use in the type.
cosmetics.equipRandom(player, key);               // as the menu's Random entry, with events
cosmetics.isRandom(player.getUniqueId(), key);
cosmetics.getRandomCandidates(player, key);       // what it picks among now
cosmetics.getEquipped(player, key);               // the pick for this match

// Rarities from content/cosmetics/rarities.yml, most common first.
for (CosmeticRarity rarity : cosmetics.getRarities()) { /* id, name, icon, rank */ }
cosmetics.getRarity(key, id);                     // the rarity one cosmetic is tagged with
CosmeticDefinition.builder("crown").rarity("legendary");   // an ID uses the server's rarity

// Display settings: show what you draw to each viewer as they chose.
switch (cosmetics.getView(viewer, wearer.getUniqueId())) {
    case FULL -> drawFull(viewer);
    case REDUCED -> drawFewParticles(viewer);     // no fireworks or flashes
    case HIDDEN -> { }                            // they hide other players' cosmetics
}
```

Zentrix applies display settings to its own cosmetics only; a type that shows things to other
players should check `getView` per viewer, react to `CosmeticDisplayChangeEvent` for what is
already showing, and tone previews down when `CosmeticPreview#reducedEffects()`.

## 7. Menu backgrounds

Server owners give menus resource-pack textures with `background` blocks in `guis.yml`. Zentrix
decides a menu's texture after the menu placed its buttons and before it opens, and again when it
redraws, from what it shows. `GuiLayoutService` lets an addon take part (all on the main thread):

```java
GuiLayoutService layouts = ZentrixAPI.get().getGuiLayoutService();

// A condition owners write as myranks:rank, e.g.  when: { myranks:rank: gold }
//                                         or      when: "myranks:rank(gold) and page > 1"
layouts.registerBackgroundCondition(this, "rank",
    (context, argument) -> ranks.has(context.getPlayer(), argument));

// A value owners compare, e.g.  when: "myranks:level >= 10"
layouts.registerBackgroundValue(this, "level", context -> ranks.level(context.getPlayer()));

// Choose the texture yourself: here, every menu for players with a theme selected.
layouts.registerBackgroundResolver(this, MenuBackgroundResolver.ALL_MENUS, (context, configured) ->
    themes.of(context.getPlayer())
        .map(theme -> MenuBackgroundChoice.glyphs(theme.glyphs(context.getMenuId())))
        .orElse(MenuBackgroundChoice.keep()));

// What a menu shows: elements and their states, list sizes, page, view and the texture chosen.
layouts.getOpenMenu(player).ifPresent(menu -> menu.isShown("disband"));

// Your condition's answer changed while the menu is open: decide it again now.
layouts.refreshBackground(player);
```

Conditions see the same `MenuView` the built-in `shown`, `state`, `entries`, `page` and `view`
conditions use. `guis.yml` is read again when a condition or value registers or ends, so rules
using it start working at once, and conditions registered while the server starts are in place
before any rule is checked. Glyphs a resolver returns are written as in `guis.yml` (a palette
name or the characters) and get the owner's shared colour and reset. Resolvers rest while the owner
has `backgrounds.enabled: false`, and are refused in the Free edition.

## 8. Supported surface

Only `dev.itsharshxd.zentrix.api` is supported. Classes under `dev.itsharshxd.plugin.zentrix`, and
relocated libraries shaded into the Zentrix jar, are internal: they change without notice, may be
obfuscated in releases, and bypass the validation, ownership and cleanup described here.
