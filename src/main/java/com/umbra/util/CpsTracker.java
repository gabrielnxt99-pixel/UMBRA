package com.umbra.util;

/** Clicks per second using fixed ring buffers (no allocation). */
public final class CpsTracker {

    private static final int SIZE = 64;
    private static final long[] LEFT = new long[SIZE], RIGHT = new long[SIZE];
    private static int li, ri;

    private CpsTracker() {
    }

    public static void click(int button) {
        long now = System.currentTimeMillis();
        if (button == 0) LEFT[li++ & (SIZE - 1)] = now;
        else if (button == 1) RIGHT[ri++ & (SIZE - 1)] = now;
    }

    public static int left() {
        return count(LEFT);
    }

    public static int right() {
        return count(RIGHT);
    }

    private static int count(long[] buf) {
        long limit = System.currentTimeMillis() - 1000L;
        int n = 0;
        for (long t : buf) if (t > limit) n++;
        return n;
    }
}
