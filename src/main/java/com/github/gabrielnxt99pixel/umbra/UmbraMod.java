package com.github.gabrielnxt99pixel.umbra;

import com.github.gabrielnxt99pixel.umbra.online.UmbraAdminCommand;
import com.github.gabrielnxt99pixel.umbra.online.UmbraChatCommand;
import com.github.gabrielnxt99pixel.umbra.online.UmbraOnline;
import com.github.gabrielnxt99pixel.umbra.online.UmbraUpdateBanner;
import com.github.gabrielnxt99pixel.umbra.online.UmbraUpdateCommand;
import com.github.gabrielnxt99pixel.umbra.online.UmbraUpdater;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import com.github.gabrielnxt99pixel.umbra.texturas.UmbraTexturas;
import com.github.gabrielnxt99pixel.umbra.cosmetics.UmbraCosmeticsHooks;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Parte online do UMBRA: chat, lista online, capas compartilhadas e atualizacao automatica. */
@Mod(modid = "umbraonline", name = "UMBRA Online", version = "1.0.0", clientSideOnly = true)
public class UmbraMod {

    private int ticks = 0;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        // aba Textures: precisa estar ouvindo antes do atlas ser montado
        UmbraTexturas.iniciar();
        com.github.gabrielnxt99pixel.umbra.online.UmbraBan.iniciar();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        ClientCommandHandler.instance.registerCommand(new UmbraChatCommand());
        ClientCommandHandler.instance.registerCommand(new UmbraUpdateCommand());
        ClientCommandHandler.instance.registerCommand(new UmbraAdminCommand());
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new UmbraUpdateBanner());
        MinecraftForge.EVENT_BUS.register(com.github.gabrielnxt99pixel.umbra.conquistas.UmbraConquistas.EVENTOS_FORGE);
        MinecraftForge.EVENT_BUS.register(com.github.gabrielnxt99pixel.umbra.conquistas.MedalhaToast.EVENTOS);
        UmbraCosmeticsHooks.iniciar();
        UmbraOnline.conectar(mc.getSession().getUsername());

        ModContainer eu = Loader.instance().activeModContainer();
        UmbraUpdater.iniciar(eu != null ? eu.getSource() : null, mc.mcDataDir);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        UmbraCosmeticsHooks.registrarCamada();
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        com.github.gabrielnxt99pixel.umbra.online.UmbraIcone.aplicar();
        com.umbra.module.impl.SessaoModule.contar();

        if (++ticks % 20 == 0) {
            // a cada 1 segundo: se voce trocou de capa no menu, avisa os outros
            UmbraOnline.atualizarMinhaCapa();
            UmbraOnline.atualizarMeuServidor();
            // e se trocou de skin
            UmbraOnline.atualizarMinhaSkin();
            // e de 5 em 5 minutos confere se saiu versao nova
            UmbraUpdater.talvezVerificar();
        }

    }
}
