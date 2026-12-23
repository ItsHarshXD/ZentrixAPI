# ZentrixAPI

[![](https://jitpack.io/v/ItsHarshXD/ZentrixAPI.svg)](https://jitpack.io/#ItsHarshXD/ZentrixAPI)
[![Javadoc](https://img.shields.io/badge/JavaDoc-Online-green)](https://ItsHarshXD.github.io/ZentrixAPI/)

Developer API for creating Zentrix Battle Royale addons.

## Resources

- [Developer API Wiki](https://zentrix.gitbook.io/docs/dev-api) - Full documentation
- [Javadocs](https://itsharshxd.github.io/ZentrixAPI/) - API reference
- [Example Addon](https://github.com/ItsHarshXD/ZentrixExampleAddon) - Working example
- [Extending Zentrix](docs/EXTENDING.md) - Ownership, ordering and coexistence of addon contributions
- [Threads, results and safety](docs/THREADING.md) - Legal calls, result meanings and data lifetime
- [Configuration, persistence and frozen state](docs/CONFIGURATION.md) - What is saved, and what a match keeps
- [Challenges](docs/CHALLENGES.md) - Custom objectives, conditions and rewards, runtime challenges, progress and lifecycle events

## Installation

### Gradle (Kotlin DSL)

```kotlin
repositories {
    maven("https://jitpack.io")
}

dependencies {
    compileOnly("com.github.ItsHarshXD:ZentrixAPI:1.17.0")
}
```

### Gradle (Groovy)

```groovy
repositories {
    maven { url 'https://jitpack.io' }
}

dependencies {
    compileOnly 'com.github.ItsHarshXD:ZentrixAPI:1.17.0'
}
```

### Maven

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependency>
    <groupId>com.github.ItsHarshXD</groupId>
    <artifactId>ZentrixAPI</artifactId>
    <version>1.17.0</version>
    <scope>provided</scope>
</dependency>
```

## Quick Start

### 1. Create Your Addon

```java
public final class MyAddon extends ZentrixAddon {
    @Override
    protected void onAddonEnable() {
        // Get the API
        ZentrixAPI api = ZentrixAPI.get();
        
        // Use a service
        api.getGameService().getActiveGames();
        
        // Register listeners
        getServer().getPluginManager().registerEvents(new MyListener(), this);
    }
}
```

### 2. Add plugin.yml

```yaml
name: MyAddon
version: 1.0.0
main: com.example.myaddon.MyAddon
depend: [Zentrix]
api-version: '1.21'
```

### 3. Use the API Anywhere

```java
// Get the API from one place
ZentrixAPI api = ZentrixAPI.get();
api.getGameService().getActiveGames();
api.getCurrencyService().getBalance(player);
```

## Compatibility

| | Supported |
|---|---|
| API contract | 1.17.0, reported at runtime by `ZentrixAPI.get().getAPIVersion()` and `ApiVersion.CURRENT` |
| Server software | Paper or Purpur |
| Minecraft | 1.21.9 – 26.3; 26.3 support is in beta and flagged by the startup report and `ServerPlatform#beta()` |
| Java | 21 for 1.21.x servers; 26.x servers need Java 25. The API itself is compiled for Java 21 |
| Editions | Premium, Unlicensed and Free. Free restricts some features; check `PlatformService#getCapability` |
| Required plugin | PlaceholderAPI 2.12.3 or newer (Zentrix does not start without it) |
| Optional plugins | TAB 6.1.2+, Simple Voice Chat bukkit-2.6.21+, WorldGuard 7.0.14+, FastAsyncWorldEdit 2.15.4+ (Cornucopia), ItemsAdder and Nexo (Premium) |

These are the combinations the Zentrix source declares support for; the published artifact and a
given server are not verified by this table. Ask the running server instead of assuming:

```java
PlatformService platform = ZentrixAPI.get().getPlatformService();
platform.getEdition();                       // PREMIUM, UNLICENSED or FREE
platform.getServer();                        // Minecraft version, software, Java, beta flag
platform.getIntegration("WorldGuard");       // installed, version, hooked or why not
platform.getCapability(ZentrixCapabilities.CORNUCOPIA); // AVAILABLE, RESTRICTED, DEPENDENCY_MISSING, ...
```

### Behaviour changes in 1.17.0

- **Random cosmetic choices.** A player may choose Random in any cosmetic type. Their
  `CosmeticOwnership#selected()` is then `null`, as for the server's default; check
  `CosmeticOwnership#random()` or `CosmeticsService#isRandom` to tell the two apart.
  `CosmeticSelectEvent` and `CosmeticEquipEvent` report it through `isRandom()`, with an empty
  cosmetic ID, so a listener that reads an empty ID as "back to the default" should check
  `isRandom()` first.
- **Built-in cosmetics can carry a rarity.** `Cosmetic#rarity()` is no longer always `null` for
  Zentrix's own cosmetics; `Cosmetic#rarityId()` names the server's `CosmeticRarity`.
- **Challenges.** `ZentrixAPI#getChallengeService()` and the `events.challenge` package are new;
  see [Challenges](docs/CHALLENGES.md). Nothing existing changes.
- **More loot item origins.** `LootItemSourceType` gains `CRAFTENGINE` and `MMOITEMS`, which were
  reported as `COPIED` before, and `LINKED` for an item chosen from the list or typed, which follows
  later changes to its definition (its source ID is the full identifier, such as `custom:key`). A `switch` over it needs a default branch. Item identifiers also
  accept `mmoitems:TYPE:ID`, and `mmoitems` joins the reserved item provider namespaces.
- **Sound and phase scenario settings.** `ScenarioSettingType` gains `SOUND` (a sound key, empty
  for silence, chosen from the server's sounds) and `PHASE` (a `gameplay/phases.yml` phase ID, empty
  for none, stepped through in phase order), with `ScenarioSetting.sound(...)` and
  `ScenarioSetting.phase(...)`. Read either with `ScenarioSettings#getString`. A `switch` over
  `ScenarioSettingType` needs a default branch.
- **Renamed settings report a change twice.** Many `settings.yml` paths were renamed. Changing such a
  setting fires `SettingChangeEvent` with the current path and then with the former one, so a
  listener that compares either keeps working. One that handles every change, such as an audit log,
  should skip events whose `isFormerPath()` is true.

### Behaviour changes in 1.16.0

- **Endless phases report `-1`.** A phase that runs until the match ends now returns `-1` from
  `GamePhase#getDuration()`, `ZentrixGame#getPhaseTimeRemaining()` and
  `PhaseRuntimeState#durationSeconds()`/`remainingSeconds()`; `PhaseService#getTotalPhaseDuration()`
  returns `-1` when any phase is endless. An addon that reads `remaining <= 0` as "the phase is
  ending" must check for `-1` first:

  ```java
  int remaining = game.getPhaseTimeRemaining();
  boolean endless = remaining == -1;
  boolean ending = !endless && remaining <= 10;
  ```

### Dependency and load order

- Depend on the API as `compileOnly` / `provided` and never shade it: Zentrix ships the API
  classes itself, so there is exactly one copy of them at runtime in every edition, obfuscated
  releases included.
- Declare `depend: [Zentrix]` so Zentrix is enabled first. A plugin that only `softdepend`s can
  listen for `ZentrixReadyEvent`; `ZentrixShutdownEvent` fires just before the API goes away.
- `ZentrixAddon` checks `getRequiredAPIVersion()` with semantic versioning: same major version,
  and at least that minor and patch version. A different major version or a malformed version
  string keeps the addon from starting, as do any `getRequiredCapabilities()` that this server
  cannot provide.
- `ZentrixProvider.register`/`unregister` are core bootstrap internals, not for addons.

## Requirements

- Java 21+ to compile against the API
- A server from the compatibility table above
- Zentrix plugin

## License

All Rights Reserved
