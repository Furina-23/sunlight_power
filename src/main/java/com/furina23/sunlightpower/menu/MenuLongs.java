package com.furina23.sunlightpower.menu;

import java.util.function.IntUnaryOperator;

/** Container data is sent as signed 16-bit values in Minecraft 1.20.1. */
final class MenuLongs {
    static final int WORDS = Long.SIZE / Short.SIZE;

    private MenuLongs() {
    }

    static int word(long value, int index) {
        return (short) (value >>> (index * Short.SIZE));
    }

    static long read(IntUnaryOperator words, int offset) {
        long value = 0;
        for (int i = 0; i < WORDS; i++) {
            value |= (words.applyAsInt(offset + i) & 0xffffL) << (i * Short.SIZE);
        }
        return value;
    }
}
