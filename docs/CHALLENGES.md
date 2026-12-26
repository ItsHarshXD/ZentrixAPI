# Challenges API

`ChallengeService` (API 1.17.0) exposes the challenge system behind `/challenges`. With it you can:

- add your own objective types, conditions and reward types;
- create, change or remove challenges at runtime;
- read the current sets, draw them again, and read and change players' progress;
- react to and intervene in each step of a challenge's lifecycle.

Players see and progress the challenges in the current sets, such as a daily, a weekly and a monthly
one. Each set is replaced by a fresh one after its period, and everyone gets the same. Server owners
write challenges in `content/challenges/` and the sets, with every other setting, in
`gameplay/challenges.yml`. Anything you register is used exactly like their own.

```java
ChallengeService challenges = ZentrixAPI.get().getChallengeService();
if (!challenges.isEnabled()) {
    return; // the owner turned challenges off
}
```

Call every method on the main thread. Futures also complete on the main thread. Methods that
take a `UUID` work for offline players. They complete exceptionally while storage is unavailable.

## 1. A new objective type

An objective type is one kind of action players can take. Register yours under your plugin's
namespace, with the attributes its triggers carry. Those attributes become the conditions owners
can write, and the editor offers them.

```java
@Override
public void onEnable() {
    ChallengeService challenges = ZentrixAPI.get().getChallengeService();
    challenges.registerObjectiveType(this,
            ObjectiveType.of("bosses:boss_kill", "Boss Kills", "boss", "solo"));
}
```

Fire a trigger each time a player does the action. Zentrix then counts it in every challenge of the
current sets that uses the type and whose conditions and filters hold. Spectators never count. A
type made with `ObjectiveType.of` counts only during a match. Use `ObjectiveType.anywhere` for one
that counts in the lobby too.

```java
@EventHandler
public void onBossDeath(BossDeathEvent event) {
    Player killer = event.getKiller();
    challenges.trigger(ObjectiveTrigger.of(killer, "bosses:boss_kill")
            .attribute("boss", event.getBoss().getId())      // condition: boss: [wither_king]
            .attribute("solo", event.getDamagers().size() == 1)
            .build());
}
```

A trigger's `amount` is what one occurrence is worth (default 1). Set it for things you measure,
such as damage or distance. Owners can now write `content/challenges/wither-hunter.yml`:

```yaml
display-name: "Wither Hunter"
description:
  - "Defeat 5 Wither Kings alone this week."
sets: [weekly]
difficulty: hard
icon: WITHER_SKELETON_SKULL
scope: SET
objective:
  type: bosses:boss_kill
  amount: 5
  conditions:
    boss: wither_king
    solo: true
rewards:
  points: 40
```

Every trigger in a match also carries the match's own attributes: `game-type`, `class`,
`scenario`, `dimension`, `match-time`, `health`, `armor` and the rest listed on `TriggerContext`.
Conditions compare an attribute in four ways: equal (`boss: wither_king`), any of a list
(`boss: [a, b]`), a lower or upper bound (`match-time-max: 600`), or a boolean.

## 2. A condition with its own logic

When a plain comparison is not enough, register a condition type:

```java
challenges.registerConditionType(this, new ConditionType() {
    public String key() { return "ranks:rank"; }
    public String validate(Object value) {            // checked when the challenge loads
        return ranks.exists(String.valueOf(value)) ? null : "no rank called " + value;
    }
    public boolean test(TriggerContext context, Object value) {   // keep it cheap
        return ranks.has(context.getPlayer(), String.valueOf(value));
    }
});
```

```yaml
  conditions:
    ranks:rank: gold
```

## 3. A new reward type

```java
challenges.registerRewardType(this, new RewardType() {
    public String key() { return "gems:gems"; }
    public String describe(Object value) { return "&d" + value + " Gems"; }  // shown in menus
    public boolean scalable() { return true; }       // streak, booster and event bonuses apply
    public CompletableFuture<Boolean> grant(RewardContext context) {
        int gems = (int) Math.round(context.number(0) * context.multiplier());
        return gemStore.add(context.playerId(), gems);   // the player may be offline
    }
});
```

```yaml
rewards:
  points: 20
  gems:gems: 5
```

When a challenge comes back in a later set, its scalable rewards are granted again, as points and
currency are. A reward that is not scalable, such as a cosmetic, is granted the first time only.

## 4. Challenges at runtime

Register a challenge under your namespace and name the sets it can appear in. It joins their pool
from the next draw on, and appears in `/challenges` while it is in one of them.

```java
ChallengeRegistration registration = challenges.register(this,
        ChallengeDefinition.builder("bosses:first_boss")
                .name("&5First Boss")
                .description(List.of("Defeat any boss during a match."))
                .sets(List.of("daily"))
                .difficulty("medium")
                .icon("DRAGON_HEAD")
                .scope(ChallengeScope.MATCH)
                .objective(ChallengeObjective.of("bosses:boss_kill").build())
                .rewards(List.of(ChallengeReward.points(20), ChallengeReward.of("gems:gems", 3)))
                .build());

// Change it: progress is kept.
registration.update(registration.definition().toBuilder().difficulty("hard").build());

// Remove it. It also ends on its own when your plugin disables.
registration.unregister();
```

The scope says how progress is counted while the set lasts:

| Scope | The objective is reached |
|---|---|
| `MATCH` | Once, within one match |
| `SET` | Adding up over every match until the set changes; can have tiers |
| `MATCHES` | In `times(10)` matches, at most once in each |
| `MATCH_STREAK` | In `times(3)` matches in a row |
| `DAYS` | On `times(7)` different days |

Every scope but `SET` counts the objective within one match, so it can be combined and use time
windows and fail rules:

```java
ChallengeObjective secondWind = ChallengeObjective.sequence(
        ChallengeObjective.of("get_revived").build(),
        ChallengeObjective.of("win").build());

ChallengeObjective tripleThreat = ChallengeObjective.of("player_kill").amount(3).within(30).build();

ChallengeDefinition.builder("bosses:boss_week")
        // ...
        .scope(ChallengeScope.DAYS).times(5)                      // scope: DAYS, days: 5
        .objective(ChallengeObjective.of("bosses:boss_kill").amount(2).build())
        .filters(ChallengeFilters.builder()                       // filters:
                .arenas(List.of("castle")).teamSizes(List.of(1)).maxPlayers(24).build())
        .options(ChallengeOptions.builder()                       // notifications:, claim-mode:, ...
                .autoClaim(true).unit("bosses").progressNotify(List.of(50)).multiplied(false).build())
        .build();
```

Dates and permissions belong to sets rather than to challenges, so everyone who gets a set can
finish it.

Any challenge, the server's own included, can be turned off until the next reload with
`setEnabled(id, false)`. A registration that does not validate throws `IllegalArgumentException`
saying why, such as an unknown difficulty or a misspelled condition.

## 5. Sets

```java
challenges.getSets();                                 // every set, shortest period first
challenges.getCurrentChallenges("daily");             // the challenge IDs it holds now
challenges.getCurrentSet("longshot");                 // the set a challenge is in now, if any
challenges.getTimeUntilChange("weekly");              // empty for a set that never changes
challenges.getSetProgress(playerId, "daily")          // where a player stands on it
        .thenAccept(progress -> progress.ifPresent(set -> set.completed()));
challenges.redraw("daily");                           // draw it again now, on every server
```

A match keeps the sets it started with. What a player has not claimed when a set changes is granted
to them on its own.

## 6. Players' progress

Progress lasts as long as the set. Changing it does nothing for a challenge in no current set.

```java
challenges.getProgress(playerId, "executioner").thenAccept(progress -> {
    // value(), target(), tiersCompleted(), tierCount(), isCompleted(), isClaimable()
});

challenges.addProgress(playerId, "executioner", 5);   // completes tiers it reaches
challenges.setProgress(playerId, "executioner", 120);
challenges.complete(playerId, "longshot");
challenges.reset(playerId, "longshot");
challenges.resetAll(playerId);

challenges.claim(player, "executioner").thenAccept(result -> { /* ClaimResult */ });
challenges.addPoints(playerId, 100);                  // levels the player up
challenges.getProfile(playerId).thenAccept(profile -> profile.level()); // streakFreezes() too

challenges.getLoadedProgress(player, "longshot");     // online players, from memory
challenges.openMenu(player);                          // /challenges, for an NPC or your own menu
```

Tracking, the challenges a player follows in their action bar during a match (online players):

```java
challenges.getTrackedLimit();                         // notifications.max-tracked-challenges, 0 while off
challenges.getTracked(player);                        // in action-bar order: challengeId(), auto()
challenges.track(player, "longshot");
challenges.untrack(player, "longshot");
```

`track` returns false while the player tracks as many as they may by their own choice; an
auto-tracked challenge gives way to it. To show your own action-bar line without Zentrix's tracked
line writing over it, call `ZentrixAPI.get().getBroadcastService().reserveActionBar(player, 40)` as
you send it.

## 7. Lifecycle events

All of them fire on the main thread, and only while a listener is registered.

| Event | When | You can |
|---|---|---|
| `ChallengeStartEvent` | The first progress on a challenge, in this match unless its scope is `SET` | Observe |
| `ChallengeProgressEvent` | Before progress is added | Cancel it, or change the amount |
| `ChallengeFailEvent` | A fail rule ended a challenge for the match | Observe |
| `ChallengeCompleteEvent` | A challenge, or a tier of one, was completed and stored | Observe |
| `ChallengeClaimEvent` | Before rewards are granted: challenge, finished set, milestone, streak milestone | Cancel it, change the rewards or the multiplier |
| `ChallengeResetEvent` | Before an admin or addon reset | Cancel it |
| `ChallengeSetDrawEvent` | A set's challenges are drawn, before the draw is saved | Change the selection |
| `ChallengeLevelUpEvent` | Points raised the Challenge Level | Observe |
| `ChallengeTrackEvent` | A player started or stopped tracking a challenge: their click, auto-track or an addon | Observe |

```java
// Double progress for VIPs on weekends.
@EventHandler
public void onProgress(ChallengeProgressEvent event) {
    event.getPlayer().filter(player -> player.hasPermission("vip"))
            .ifPresent(player -> event.setAmount(event.getAmount() * 2));
}

// Never grant currency for a challenge completed in a custom arena.
@EventHandler
public void onClaim(ChallengeClaimEvent event) {
    if (event.getKind() == ChallengeClaimEvent.Kind.CHALLENGE && inCustomArena(event.getPlayerId())) {
        event.getRewards().removeIf(reward -> reward.type().equals("currency"));
    }
}

// Always keep one challenge in the daily set.
@EventHandler
public void onDraw(ChallengeSetDrawEvent event) {
    if (event.getSet().id().equals("daily") && !event.getSelection().contains("bosses:first_boss")) {
        event.getSelection().set(0, "bosses:first_boss");
    }
}
```

Servers sharing a database share each draw, so `ChallengeSetDrawEvent` fires on the server that
makes it and its selection holds for all of them.

A cancelled claim is not recorded, so the player can claim it again later. A claim is recorded in
storage before its rewards are granted, so the same rewards are never granted twice.

Nothing is granted to a player in a game (waiting, playing or spectating), since an item or a
command reward would be an advantage there. `claim` then returns `ClaimResult.IN_GAME` without
recording anything. Rewards a challenge grants automatically wait the same way and are granted
once the player is back in the lobby.
