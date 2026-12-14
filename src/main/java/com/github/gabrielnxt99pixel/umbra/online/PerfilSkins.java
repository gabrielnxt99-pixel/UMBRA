package com.github.gabrielnxt99pixel.umbra.online;

import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Skin inteira de um nick para o perfil (boneco 3D): usa a do servidor se o jogador estiver no TAB,
 * a skin do UMBRA se ele tiver uma, ou baixa pelo nick em segundo plano.
 */
public final class PerfilSkins {

    private static final class Entrada {
        volatile BufferedImage pendente;
        volatile boolean fino, falhou;
        ResourceLocation tex;
    }

    private static final Map<String, Entrada> CACHE = new ConcurrentHashMap<String, Entrada>();

    private PerfilSkins() {}

    /** {textura, fino}; textura null = ainda carregando / sem skin */
    public static Object[] skin(String nome) {
        Minecraft mc = Minecraft.getMinecraft();
        try {
            ResourceLocation u = UmbraSkins.textura(nome);
            if (u != null) {
                Boolean f = UmbraSkins.fino(nome);
                return new Object[]{u, f != null && f};
            }
        } catch (Throwable ignored) {
        }
        try {
            if (mc.getNetHandler() != null) {
                NetworkPlayerInfo info = mc.getNetHandler().getPlayerInfo(nome);
                if (info != null && info.hasLocationSkin()) return new Object[]{info.getLocationSkin(), "slim".equals(info.getSkinType())};
            }
        } catch (Throwable ignored) {
        }
        String k = nome.toLowerCase();
        Entrada e = CACHE.get(k);
        if (e == null) {
            e = new Entrada();
            CACHE.put(k, e);
            baixar(nome, e);
        }
        if (e.tex == null && e.pendente != null) {
            e.tex = mc.getTextureManager().getDynamicTextureLocation("umbra_perfil_" + k.replaceAll("[^a-z0-9_]", "_"),
                    new DynamicTexture(e.pendente));
            e.pendente = null;
        }
        return new Object[]{e.tex, e.fino};
    }

    private static void baixar(final String nome, final Entrada e) {
        Thread t = new Thread(new Runnable() {
            @Override public void run() {
                try {
                    HttpURLConnection c = (HttpURLConnection) new URL("https://mc-heads.net/skin/" + nome).openConnection();
                    c.setConnectTimeout(6000);
                    c.setReadTimeout(6000);
                    c.setRequestProperty("User-Agent", "UmbraClient");
                    BufferedImage img;
                    InputStream in = c.getInputStream();
                    try {
                        img = ImageIO.read(in);
                    } finally {
                        in.close();
                    }
                    if (img == null || img.getWidth() != 64 || (img.getHeight() != 64 && img.getHeight() != 32)) { e.falhou = true; return; }
                    e.fino = fino(img);
                    e.pendente = para64(img);
                } catch (Throwable ex) {
                    e.falhou = true;
                }
            }
        }, "UMBRA-PerfilSkin");
        t.setDaemon(true);
        t.start();
    }

    /** skin antiga 64x32 vira 64x64 (braco e perna esquerdos copiados dos direitos) */
    private static BufferedImage para64(BufferedImage src) {
        BufferedImage out = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.drawImage(src, 0, 0, null);
        g.dispose();
        if (src.getHeight() == 32) {
            copiar(out, 0, 16, 16, 48); // perna
            copiar(out, 40, 16, 32, 48); // braco
        }
        return out;
    }

    private static void copiar(BufferedImage img, int sx, int sy, int dx, int dy) {
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) img.setRGB(dx + x, dy + y, img.getRGB(sx + x, sy + y));
    }

    /** bracos finos: a coluna 54 do braco direito (x 54, y 20..31) fica transparente */
    private static boolean fino(BufferedImage img) {
        if (img.getHeight() != 64) return false;
        for (int y = 20; y < 32; y++) if ((img.getRGB(54, y) >>> 24) != 0) return false;
        return true;
    }
}
