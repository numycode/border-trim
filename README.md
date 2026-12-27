# Border Trim

A tiny client-only Fabric mod for Minecraft 26.4. On a server with a world border, your client ignores the chunks past it, so neither the game nor [Distant Horizons](https://modrinth.com/mod/distanthorizons) (DH) draws or saves that land.

> **This mod is 100% vibecoded.** All the code, tests and docs were written by an AI (Claude), directed by a human. Judge it accordingly.

## Install

1. Get `border-trim-1.0.0.jar` from the [releases](https://github.com/numycode/border-trim/releases).
2. Put it in your client's `mods/` folder. The server doesn't need it.

It needs Minecraft 26.4 (not 26.4.1), Fabric Loader 0.20.1 or newer and Java 25. Fabric API and DH are not required.

**If you already use DH on that server:** land it saved past the border stays until you delete DH's saved data for that server. That removes all its saved terrain there, which comes back as you explore.

## What it does

- Skips a chunk if all of it is more than 1 chunk past the border. The game only draws a chunk once its 8 neighbours are loaded, so that margin keeps the land at the edge visible.
- Keeps the margin chunks out of DH.
- Uses the border the server sends, whatever its centre and size.
- Does nothing in singleplayer or with the default (huge) border.

There are no settings.

## Good to know

- If the border grows or moves, newly covered land may need a rejoin to show up.
- If you go more than a chunk past the border, for example as a spectator, you see empty space.
- `/fillbiome` on skipped chunks logs one harmless warning per chunk.
- Entities and players past the border are not hidden.
- If a DH update renames the method this hooks, DH saves the 1-chunk margin again. The game still starts.

## Tested

- Unit tests for the border maths, and a test with a real client and dedicated server.
- Linux, Vulkan, with DH 3.5.0, Sodium 0.9.4, Iris 1.12.5, Lithium 0.27.1, ModernFix-mVUS 5.29.1, EntityCulling 1.12.3, More Culling 1.10.0-beta.1 and Fabric API 0.170.1.
- An M1 Mac (macOS) with DH 3.5.0, Sodium and Iris (shaders off) on a live server.

Not tested in the game: shaders turned on, and a border that shrinks or moves while you play (only its maths has unit tests).

## Build

Needs a full JDK 25.

```
./gradlew build -x runClientGameTest   # jar in build/libs/, runs the unit tests
./gradlew runClientGameTest            # opens a real game client
```

## License

[MIT](LICENSE)
