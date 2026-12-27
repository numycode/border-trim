package com.bordertrim;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.world.level.border.WorldBorder;
import org.junit.jupiter.api.Test;

class BorderTrimTest {
    private static WorldBorder border(double x, double z, double size) {
        WorldBorder border = new WorldBorder();
        border.setCenter(x, z);
        border.setSize(size);
        return border;
    }

    /** Checks that exactly the chunks first..last are kept on each axis, corners included. */
    private static void assertKept(WorldBorder border, int margin, int firstX, int lastX, int firstZ, int lastZ) {
        for (int x = firstX - 3; x <= lastX + 3; x++) {
            for (int z = firstZ - 3; z <= lastZ + 3; z++) {
                boolean kept = x >= firstX && x <= lastX && z >= firstZ && z <= lastZ;
                assertEquals(!kept, BorderTrim.isOutside(border, x, z, margin), "chunk " + x + ", " + z);
            }
        }
    }

    @Test void liveBorder() {
        // -250..250 touches chunks -16..15
        assertKept(border(0, 0, 500), 0, -16, 15, -16, 15);
        assertKept(border(0, 0, 500), 1, -17, 16, -17, 16);
        assertKept(border(0, 0, 500), 3, -19, 18, -19, 18);
    }

    @Test void borderOnChunkEdge() {
        assertKept(border(0, 0, 512), 0, -16, 15, -16, 15);
        assertKept(border(0, 0, 512), 1, -17, 16, -17, 16);
    }

    @Test void oddAndTinySizes() {
        assertKept(border(0, 0, 33), 0, -2, 1, -2, 1);
        assertKept(border(0, 0, 33), 1, -3, 2, -3, 2);
        assertKept(border(8, 8, 1), 0, 0, 0, 0, 0);
        assertKept(border(8, 8, 1), 1, -1, 1, -1, 1);
    }

    @Test void offCenter() {
        // x 950.5..1050.5, z -2050..-1950
        assertKept(border(1000.5, -2000, 100), 0, 59, 65, -129, -122);
        assertKept(border(1000.5, -2000, 100), 1, 58, 66, -130, -121);
    }

    @Test void defaultBorderSkipsNothing() {
        assertEquals(false, BorderTrim.isOutside(new WorldBorder(), 1_874_999, -1_875_000, 1));
        assertEquals(false, BorderTrim.isOutside(new WorldBorder(), 5_000_000, 0, 0));
    }

    @Test void growingUsesFinalSize() {
        WorldBorder border = border(0, 0, 100);
        border.lerpSizeBetween(100, 500, 1000, 0);
        assertKept(border, 1, -17, 16, -17, 16);
    }

    @Test void shrinkingUsesCurrentSize() {
        WorldBorder border = border(0, 0, 500);
        border.lerpSizeBetween(500, 100, 1000, 0);
        assertKept(border, 1, -17, 16, -17, 16);
        for (int i = 0; i < 500; i++) border.tick(); // halfway: 300 wide, -150..150
        assertKept(border, 1, -11, 10, -11, 10);
    }

    @Test void movedBorderUsesNewCenter() {
        WorldBorder border = border(0, 0, 500);
        border.setCenter(1600, 0);
        assertKept(border, 1, 83, 116, -17, 16);
    }
}
