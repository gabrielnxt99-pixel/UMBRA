package com.github.gabrielnxt99pixel.umbra;

import com.github.gabrielnxt99pixel.umbra.online.UmbraChatCommand;
import com.github.gabrielnxt99pixel.umbra.online.UmbraOnline;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

@Mod(modid = "umbra", useMetadata = true, clientSideOnly = true)
public class UmbraMod {

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        // Comando /uc para o chat entre usuarios do UMBRA
        ClientCommandHandler.instance.registerCommand(new UmbraChatCommand());

        // Conecta ao servidor do UMBRA (Cloudflare) com o nome da conta
        UmbraOnline.conectar(Minecraft.getMinecraft().getSession().getUsername());
    }
}
