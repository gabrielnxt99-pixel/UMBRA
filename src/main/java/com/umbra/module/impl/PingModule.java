package com.umbra.module.impl;

import com.umbra.module.TextHudModule;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;

public final class PingModule extends TextHudModule {

    private int last = -1;

    public PingModule() {
        super("ping", "Ping", "Shows your latency to the server.", "wifi", Category.VISUAL, true, 0.005f, 0.14f);
    }

    @Override
    public void update() {
        int ping = 0;
        NetHandlerPlayClient nh = mc.getNetHandler();
        if (nh != null && mc.thePlayer != null && !mc.isSingleplayer()) {
            NetworkPlayerInfo info = nh.getPlayerInfo(mc.thePlayer.getUniqueID());
            if (info != null) ping = info.getResponseTime();
        }
        if (ping != last) {
            last = ping;
            text(ping + " ms");
        }
    }
}
