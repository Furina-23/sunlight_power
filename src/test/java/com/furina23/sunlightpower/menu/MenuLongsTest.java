package com.furina23.sunlightpower.menu;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MenuLongsTest {
    @Test
    void preservesCapacityAndEnergyAboveTheSignedShortRange() {
        long[] values = {0, 32768, 64000, 65535, 65536, 128000, 1L << 48, Long.MAX_VALUE};
        int[] words = new int[values.length * MenuLongs.WORDS];
        for (int i = 0; i < values.length; i++) {
            for (int j = 0; j < MenuLongs.WORDS; j++) {
                words[i * MenuLongs.WORDS + j] = (short) MenuLongs.word(values[i], j);
            }
        }
        for (int i = 0; i < values.length; i++) {
            assertEquals(values[i], MenuLongs.read(index -> words[index], i * MenuLongs.WORDS));
        }
    }
}
