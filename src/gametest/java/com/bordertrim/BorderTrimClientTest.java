package com.bordertrim;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.border.WorldBorder;

/** A real client against a real dedicated server, then singleplayer. */
public class BorderTrimClientTest implements FabricClientGameTest {
    private static final int RADIUS = 4;

    @Override
    public void runTest(ClientGameTestContext context) {
        try (var server = context.worldBuilder().createServer()) {
            BlockPos spawn = server.computeOnServer(s -> s.overworld().getRespawnData().pos());
            int cx = spawn.getX() + 3, cz = spawn.getZ() - 5;
            server.runCommand("worldborder center " + cx + " " + cz);
            server.runCommand("worldborder set 41");

            try (var connection = server.connect()) {
                server.runCommand("gamemode creative @a");
                settle(context, server, connection);
                assertTrimmed(context, connection, true);
                context.takeScreenshot("trimmed");

                // Follow-up packets for skipped chunks: blocks, light, block entity, biome, then unload and reload
                int x = cx + 56, y = 200;
                server.runCommand("fill %d %d %d %d %d %d glowstone".formatted(x, y, cz, x + 2, y, cz + 2));
                server.runCommand("setblock %d %d %d oak_sign{front_text:{messages:['a','','','']}}".formatted(x, y + 1, cz));
                server.runCommand("data merge block %d %d %d {front_text:{messages:['b','','','']}}".formatted(x, y + 1, cz));
                settle(context, server, connection);
                server.runCommand("tp @a %d 200 %d".formatted(cx + 2000, cz));
                settle(context, server, connection);
                server.runCommand("tp @a %d 200 %d".formatted(cx, cz));
                settle(context, server, connection);
                assertTrimmed(context, connection, true);

                // Dimension change and back
                server.runCommand("execute in the_end run tp @a 0 100 0");
                settle(context, server, connection);
                server.runCommand("execute in overworld run tp @a %d 200 %d".formatted(cx, cz));
                settle(context, server, connection);
                assertTrimmed(context, connection, true);

                // Death and respawn
                server.runCommand("gamerule immediate_respawn true");
                server.runCommand("kill @a");
                settle(context, server, connection);
                server.runCommand("tp @a %d 200 %d".formatted(cx, cz));
                settle(context, server, connection);
                assertTrimmed(context, connection, true);
                server.runCommand("worldborder set 400");
            }
            // A grown border loads the new land after a rejoin
            try (var connection = server.connect()) {
                settle(context, server, connection);
                assertTrimmed(context, connection, false);
            }
        }

        try (var world = context.worldBuilder().create()) {
            // Singleplayer: nothing is trimmed, even after a trip that reloads every chunk
            world.getServer().runCommand("gamemode creative @a");
            world.getServer().runCommand("worldborder set 20");
            world.getServer().runCommand("tp @a 1000 200 1000");
            settle(context, world.getServer(), world.getConnection());
            assertTrimmed(context, world.getConnection(), false);
        }
    }

    /** Waits until the server has sent every chunk and the client has handled the packets. */
    private static void settle(ClientGameTestContext context, TestServerContext server, TestServerConnection connection) {
        context.waitTicks(20);
        server.waitFor(s -> {
            var player = s.getPlayerList().getPlayers().getFirst();
            var pos = player.chunkPosition();
            for (int x = -RADIUS; x <= RADIUS; x++) {
                for (int z = -RADIUS; z <= RADIUS; z++) {
                    long key = net.minecraft.world.level.ChunkPos.pack(pos.x() + x, pos.z() + z);
                    if (player.connection.chunkSender.isPending(key) || !player.level().getChunkSource().hasChunk(pos.x() + x, pos.z() + z)) return false;
                }
            }
            return true;
        });
        connection.waitForClientboundPackets();
        context.waitTicks(5);
    }

    /** Around the player, exactly the chunks within the border plus 16 blocks must be loaded. */
    private static void assertTrimmed(ClientGameTestContext context, TestServerConnection connection, boolean expectSkipped) {
        context.runOnClient(client -> {
            WorldBorder border = client.level.getWorldBorder();
            var pos = client.player.chunkPosition();
            int skipped = 0;
            for (int x = pos.x() - RADIUS; x <= pos.x() + RADIUS; x++) {
                for (int z = pos.z() - RADIUS; z <= pos.z() + RADIUS; z++) {
                    boolean near = client.hasSingleplayerServer();
                    for (int bx = 0; bx < 16; bx++) {
                        for (int bz = 0; bz < 16; bz++) near |= border.isWithinBounds(x * 16 + bx + 0.5, z * 16 + bz + 0.5, 16);
                    }
                    if (client.level.getChunkSource().hasChunk(x, z) != near) throw new AssertionError("chunk " + x + ", " + z + " should be " + (near ? "loaded" : "skipped"));
                    if (!near) skipped++;
                }
            }
            if ((skipped > 0) != expectSkipped) throw new AssertionError(skipped + " chunks skipped");
        });
    }
}
