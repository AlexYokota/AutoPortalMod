<img src="preview.png" align="left" width="120" alt="Auto Portal on Death">

# Auto Portal on Death

A Necesse mod that opens a portal at the spot where you died.<br>
**[Steam Workshop](https://steamcommunity.com/sharedfiles/filedetails/?id=3797102581)** · Java · Gradle · Necesse 1.4.0

<br clear="left">

## Overview

Dying in Necesse usually means a long trip back to your dropped items. This mod uses the portal flask you are carrying to open a portal at your death location automatically, so you can return in one step. It works even when your death penalty settings make you drop the flask, and it behaves exactly like using the flask by hand: a new portal replaces any portal you placed earlier.

![The death message with an automatically placed portal](preview1.png)

## Features

- Places a portal at the death location, using a portal flask from your inventory
- Works when the death penalty drops the flask, because the check happens before the drop
- Reuses the game's own portal logic, so it behaves like normal flask use, including replacing your previous portal
- No configuration, no new items, no extra UI

## How it works

The mod is three small classes and hooks a single vanilla method.

1. **Hook.** Necesse's `@ModMethodPatch` applies a ByteBuddy `@Advice.OnMethodEnter` to `PlayerMob.onDeath(Attacker, HashSet)`. The advice runs before the vanilla method body, which is where `ServerClient.die` applies the death penalty and drops items. That ordering is what keeps the flask available.
2. **Check.** `AutoPortalLogic` looks up `portalflask` in the `ItemRegistry`, confirms it is a `PortalFlaskItem`, and counts the player's flasks through `PlayerInventoryManager.getAmount`. It stops early if the player has none.
3. **Place.** It calls the vanilla `PortalFlaskItem.onPlace` with a temporary `InventoryItem` at the player's position. Reusing the game's own placement code avoids reimplementing portal rules and keeps the mod small.

```java
@ModMethodPatch(
    target = PlayerMob.class,
    name = "onDeath",
    arguments = {Attacker.class, HashSet.class}
)
public class AutoPortalDeathPatch {

    @Advice.OnMethodEnter
    public static void onEnter(@Advice.This PlayerMob player) {
        AutoPortalLogic.tryAutoPortal(player);
    }
}
```

Because the mod calls into vanilla code instead of copying it, maintenance stays low. After the 1.4.0 update I checked the patched method and every API the mod calls against the decompiled game source, and none of them had changed.

## Installation

Subscribe on the [Steam Workshop page](https://steamcommunity.com/sharedfiles/filedetails/?id=3797102581) and Steam downloads the mod for you. Enable it in Necesse's mod list if it is not already enabled, then load your world.

## Building from source

The build compiles against the game's own `Necesse.jar` and `lib` folder, so you need Necesse installed and a JDK. I build with JDK 12, while the code itself is compiled at Java 8 level. The Gradle wrapper is included, so no separate Gradle install is needed.

1. Set `gameDirectory` at the top of `build.gradle` to your Necesse install folder. The build stops with an error if it cannot find `Necesse.jar` there.
2. Point `JAVA_HOME` at your JDK and run the `buildModJar` task from the repository root. In PowerShell:

   ```powershell
   $env:JAVA_HOME = "C:\Program Files\Java\jdk-12.0.2"
   .\gradlew.bat buildModJar
   ```

   The mod jar is written to `build/jar/Auto Portal.jar`.
3. Optionally run the `runClient` task (or `runDevClient` for dev mode) the same way to start the game with the freshly built mod loaded from `build/jar`.

## Tech stack

- Java, compiled at source and target level 1.8
- Gradle build with tasks to generate the mod info file, build the jar and launch the game with the mod
- Necesse modding API with ByteBuddy method advice
- Mod ID `thealmightylootius.autoportal`, version 1.0.1, built for Necesse 1.4.0