# Warzone Mod (Fabric, Minecraft 1.21.1)

Military/warzone themed Fabric mod. Mod ID: `warzone_mod`. Java 21, Fabric Loader 0.15.x, Fabric API 0.102.x.

## Building

Two options. You never need Gradle installed for either one.

**Option A, on your PC (needs only a Java 21 JDK):**

```
.\gradlew build        (Windows)
./gradlew build        (Mac/Linux)
```

The wrapper downloads its own private Gradle 8.8, so an installed Gradle 9 cannot interfere. First run takes a few minutes. Jar lands in `build/libs/warzone_mod-1.0.0.jar`. Use `.\gradlew runClient` to test in a dev client without installing anything.

**Option B, zero installs, build on GitHub:**

1. Create a new GitHub repo and upload this whole project folder (drag and drop on github.com works, or git push).
2. GitHub Actions builds it automatically (workflow in `.github/workflows/build.yml`).
3. Open the repo's Actions tab, click the newest run, download the `warzone-mod-jar` artifact. Unzip it, that's your mod jar.

## What is included

**Weapons** (all in the Warzone creative tab)
- Assault Rifle: right click to fire (4 dmg, ~10 rps), 20-round magazine stored as a data component on the stack. Sneak + right click reloads from Rifle Ammo items. Dry firing auto-reloads.
- Sniper Rifle: hitscan, 14 dmg, 100 block range, 1.5s cooldown, crit-particle tracer.
- RPG Launcher: rocket projectile, explodes on impact. Blast radius from config (default 5). Terrain damage respects the mobGriefing gamerule.
- Frag Grenade: thrown, 3-second fuse, exactly 10 dmg to entities within 4 blocks.
- Tactical Knife: 6 dmg melee, fast attack speed.
- Tactical Nuke: 5-second countdown with a server-wide red warning, radius-30 blast (configurable), 10-minute per-player cooldown saved in world data (survives restarts).

**Structures** (data-driven jigsaw, one NBT template each, real templates included)
- Military Base: walled compound, four watchtowers, barracks, armory shed, sandbags, loot crates. Arms Dealers spawn here via structure spawn_overrides.
- Urban Combat Zone: ruined street, collapsed buildings, sandbag cover, rubble.
- Bunker: buried reinforced complex with corridor cross, two armories, barracks, and a command center. Find it with `/locate structure warzone_mod:bunker`.

**Mobs**
- Soldier (hostile): zombie-based humanoid in iron armor, fires rifle bullets, drops ammo and rarely a rifle. Does not burn in daylight.
- Heavy Gunner (hostile): 60 HP, slow, fires weak rockets, rarely drops an RPG.
- Sniper (hostile): long-range high-damage shots, flees when a player gets within 5 blocks.
- Arms Dealer (passive): merchant that trades weapons and ammo for emeralds or War Bonds. Only spawns in Military Bases.

**Config**: `config/warzone_mod.json` is written with defaults on first launch:
`nukeDamageRadius`, `nukeCountdownSeconds`, `soldierSpawnWeight`, `structureGenerationEnabled`, `rpgBlastRadius`.
`structureGenerationEnabled` works through a custom Fabric resource condition on the structure sets, so setting it to false cleanly disables generation (existing worlds keep chunks already generated).

## Textures

All textures ship with the mod: 16x16 pixel art for every item and 64x64 skin-format textures for all four mobs. Spawn eggs use the vanilla tinted egg template. To restyle anything, replace the PNG in `assets/warzone_mod/textures/` with the same file name.

## Known notes

- Written against Yarn 1.21.1+build.3. If Yarn renames anything between builds you may need one or two trivial method-name fixes at compile time (most likely candidates: `burnsInDaylight`, `shootAt`).
- Pending nuke countdowns are not persisted across a server stop (on purpose); the cooldown itself is persisted.
- The structure NBT templates were generated programmatically and are intentionally simple. Replace them by saving your own builds with structure blocks to the same file names in `data/warzone_mod/structure/`.
