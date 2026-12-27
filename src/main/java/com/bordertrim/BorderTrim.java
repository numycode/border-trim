package com.bordertrim;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.border.WorldBorder;

public final class BorderTrim {
    /** Vanilla and Sodium only draw a chunk once all 8 neighbours are loaded, so 1 is the smallest margin that works. */
    public static final int MARGIN = 1;

    private BorderTrim() {}

    public static boolean skip(ClientLevel level, int chunkX, int chunkZ, int margin) {
        return !Minecraft.getInstance().hasSingleplayerServer() && isOutside(level.getWorldBorder(), chunkX, chunkZ, margin);
    }

    /** True if the whole chunk is more than {@code margin} chunks past the border. */
    static boolean isOutside(WorldBorder border, int chunkX, int chunkZ, int margin) {
        // While the border grows, its final size counts, so land it is about to reach isn't skipped
        double size = Math.max(border.getSize(), border.getLerpTarget());
        if (size >= WorldBorder.MAX_SIZE) return false;
        double reach = size / 2 + margin * 16;
        return isOutside(border.getCenterX(), chunkX, reach) || isOutside(border.getCenterZ(), chunkZ, reach);
    }

    private static boolean isOutside(double center, int chunk, double reach) {
        double min = chunk * 16.0;
        return min + 16 <= center - reach || min >= center + reach;
    }
}
