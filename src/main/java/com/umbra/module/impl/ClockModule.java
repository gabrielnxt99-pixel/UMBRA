package com.umbra.module.impl;

import com.umbra.module.Setting;
import com.umbra.module.TextHudModule;

import java.text.SimpleDateFormat;
import java.util.Date;

public final class ClockModule extends TextHudModule {

    private static final Setting H24 = new Setting("h24", "24-hour format", true);
    private final SimpleDateFormat f24 = new SimpleDateFormat("HH:mm"), f12 = new SimpleDateFormat("h:mm a");
    private long lastMinute = -1;
    private boolean last24;

    public ClockModule() {
        super("clock", "Clock", "Shows your computer's time.", "clock", Category.VISUAL, false, 0.005f, 0.205f, H24);
    }

    @Override
    public void update() {
        long now = System.currentTimeMillis();
        long minute = now / 60000L;
        if (minute != lastMinute || last24 != H24.value) {
            lastMinute = minute;
            last24 = H24.value;
            text((H24.value ? f24 : f12).format(new Date(now)));
        }
    }
}
