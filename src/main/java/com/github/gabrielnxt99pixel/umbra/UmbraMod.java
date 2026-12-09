package com.github.gabrielnxt99pixel.umbra;

import com.github.gabrielnxt99pixel.umbra.online.UmbraChatCommand;
import com.github.gabrielnxt99pixel.umbra.online.UmbraOnline;
import com.github.gabrielnxt99pixel.umbra.online.UmbraUpdateBanner;
import com.github.gabrielnxt99pixel.umbra.online.UmbraUpdater;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Parte online do UMBRA: chat, lista online, capas compartilhadas e atualizacao automatica. */
@Mod(modid = "umbraonline", name = "UMBRA Online", version = "1.0.0", clientSideOnly = true)
public class UmbraMod {

    private int ticks = 0;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        ClientCommandHandler.instance.registerCommand(new UmbraChatCommand());
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new UmbraUpdateBanner());
        UmbraOnline.conectar(mc.getSession().getUsername());

        ModContainer eu = Loader.instance().activeModContainer();
        UmbraUpdater.verificar(eu != null ? eu.getSource() : null, mc.mcDataDir);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();

        if (++ticks % 20 == 0) {
            // a cada 1 segundo: se voce trocou de capa no menu, avisa os outros
            UmbraOnline.atualizarMinhaCapa();
        }

        String aviso = UmbraUpdater.aviso;
        if (aviso != null && mc.thePlayer != null && UmbraUpdater.pronto) {
            mc.thePlayer.addChatMessage(new ChatComponentText(aviso));
            UmbraUpdater.aviso = null;
        }
    }
}
