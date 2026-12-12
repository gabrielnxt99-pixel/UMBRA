package com.umbra.module.impl;

import com.umbra.module.TextHudModule;
import com.umbra.util.CpsTracker;

public final class CpsModule extends TextHudModule {

    private int lastL = -1, lastR = -1;

    public CpsModule() {
        super("cps", "CPS", "Clicks per second (left | right).", "mouse", Category.VISUAL, true, 0.005f, 0.075f);
    }

    @Override
    public void update() {
        int l = CpsTracker.left(), r = CpsTracker.right();
        if (l != lastL || r != lastR) {
            lastL = l;
            lastR = r;
            text(l + " | " + r + " CPS");
        }
    }
}
