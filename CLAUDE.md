# Border Trim: notes for Claude Code

Client-only Fabric mod for Minecraft 26.4: the client ignores chunks past the world border on servers. The README describes the behaviour and limits; keep it in step with the code. Keep the code small and don't add features that weren't asked for.

## Files

- `BorderTrim`: the border maths (`isOutside`) and the singleplayer check (`skip`). While a border grows its final size counts; while it shrinks, its current size.
- `mixin/ClientPacketListenerMixin`: cancels `handleLevelChunkWithLight`, after the switch to the main thread and before the chunk or its light is stored.
- `mixin/SharedApiMixin`: keeps the margin chunks out of Distant Horizons (DH). `@Pseudo` and `require = 0`, so the mod works without DH or with a changed one. DH is `compileOnly`.
- `src/test`: unit tests. `src/gametest`: a real client against a dedicated server, then singleplayer.

## Build and test

- Versions are in `gradle.properties`. 26.x is unobfuscated: no mappings line. Needs a full JDK 25.
- `./gradlew build -x runClientGameTest` builds the jar and runs the 8 unit tests. Plain `build` may also start the game client.
- `./gradlew runClientGameTest` opens a game window. Headless on Linux: `gamescope --backend headless -- env -u WAYLAND_DISPLAY ./gradlew runClientGameTest`. gamescope's exit code is not Gradle's; read the log.
- Run one game client at a time and cap its memory (e.g. `systemd-run --user --scope -p MemoryMax=6G -p MemorySwapMax=0`). Two at once have locked up a 32 GB machine.

## Facts checked in the code (26.4, DH 3.5.0, Sodium 0.9.4)

- The server sends the border before any chunk on join, respawn and dimension change (`PlayerList.sendLevelInfo`; chunks go out later, in the server tick). Until it arrives the client has the default border, so nothing is skipped.
- Vanilla (`SectionUpdateTracker.hasAllNeighbors`) and Sodium (`ChunkTracker`) need all 8 neighbours before drawing a chunk, so `MARGIN` can't be below 1.
- DH takes client chunks from Fabric's `CHUNK_LOAD` event, the end of `enableChunkLight`, and block clicks. All go through `SharedApi.applyChunkUpdate`.
- `ClientLevel.hasChunk` always returns true. Use `getChunkSource().hasChunk`.
- Light, block, block entity and unload packets for a missing chunk are harmless in vanilla. Only `/fillbiome` logs a warning per chunk.
- DH's terrain API blocks forever if called from the render thread.

## Not tested in the game

Shaders on, and a border that shrinks or moves mid-game.

## Rules

- The repo is public: never commit real names, personal emails, home paths, server addresses, logs, worlds or build output. Commit with the GitHub noreply address.
- Don't push or release unless asked. For a release, bump `mod_version`, tag `v<mod_version>` and attach the jar from `build/libs/`.
