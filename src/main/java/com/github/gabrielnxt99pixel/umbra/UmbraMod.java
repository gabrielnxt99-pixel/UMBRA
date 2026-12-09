package com.github.gabrielnxt99pixel.umbra;

import com.github.gabrielnxt99pixel.umbra.online.UmbraChatCommand;
import com.github.gabrielnxt99pixel.umbra.online.UmbraOnline;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Parte online do UMBRA: chat entre usuarios, lista online e capas compartilhadas. */
@Mod(modid = "umbraonline", name = "UMBRA Online", version = "1.0.0", clientSideOnly = true)
public class UmbraMod {

    private int ticks = 0;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        ClientCommandHandler.instance.registerCommand(new UmbraChatCommand());
        MinecraftForge.EVENT_BUS.register(this);
        UmbraOnline.conectar(Minecraft.getMinecraft().getSession().getUsername());
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (++ticks % 20 == 0) {
            // a cada 1 segundo: se voce trocou de capa no menu, avisa os outros
            UmbraOnline.atualizarMinhaCapa();
        }
    }
}
