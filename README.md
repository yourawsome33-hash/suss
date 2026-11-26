# Anime Fight (Forge 1.20.1)

Cinematic anime-style combat for Minecraft. Mod id: `animefight`.

## Pinned versions

| Thing | Value | Why |
|---|---|---|
| Minecraft | 1.20.1 | target |
| Forge | 47.4.28 | 1.20.1 "recommended" on Forge promotions (latest is 47.4.29) |
| Mappings | `official` / `1.20.1` | Mojang names, MDK default. No Parchment. |
| ForgeGradle | `[6.0,6.2)` (resolves 6.0.54) | from the 47.4.28 MDK |
| Gradle wrapper | 8.8 | from the 47.4.28 MDK |
| Java | 17 | toolchain set in build.gradle |

## Layout

```
com.animefight            AnimeFight (@Mod), common entry, both sides
com.animefight.common     server combat logic + shared data. No client imports.
com.animefight.client     presentation only. Loaded on Dist.CLIENT only.
com.animefight.compat     the only place that may touch Epic Fight
```

Epic Fight is optional: `mandatory=false` in mods.toml, checked at runtime
with `ModList.isLoaded("epicfight")`. No compile dependency on it yet.

## Build and test

```bash
./gradlew build
```

```bash
./gradlew runClient
```

Check the log for both lines:

```
[animefight] common setup done. Epic Fight loaded: false
[animefight] client setup done
```

`./gradlew runServer` should show only the first line. It never loads client code.

## Combat events (step 2)

Server code in `common/combat` watches vanilla combat and posts these on
`MinecraftForge.EVENT_BUS`. Other code listens; it never detects combat itself.

| Event | When |
|---|---|
| `HitLanded` | a melee hit goes through. `heavy` = charged and (crit or 8+ damage) |
| `ParryLanded` | a shield block in the first few ticks of raising it |
| `Clash` | two fighters hit each other within 6 ticks |
| `Launch` | strong knockback right after a hit (sprint + Knockback I, or Knockback II) |

Tuning numbers live in `CombatTuning`. Per-player swing data is a Forge capability (`CombatData`).

Test in game: type `/animefight debug`, then fight. Events show in chat.

## Roadmap (one step at a time)

1. Project skeleton, client/common split. **(done)**
2. Combat events: `HitLanded`, `ParryLanded`, `Clash`, `Launch`, fired server-side. **(done)**
3. SimpleChannel packets that carry those events to clients.
4. Client hit stop (2-4 ticks on heavy hit).
5. Client screen shake + small FOV punch.
6. Config: hit stop duration, shake strength.
7. Epic Fight hooks in `compat`.
