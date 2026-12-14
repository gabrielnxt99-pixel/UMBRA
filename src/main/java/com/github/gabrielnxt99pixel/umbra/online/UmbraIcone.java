package com.github.gabrielnxt99pixel.umbra.online;

import org.lwjgl.opengl.Display;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

/** Troca o icone da janela do Minecraft (barra de tarefas) pela logo do UMBRA. */
public final class UmbraIcone {

    private static final int[] TAMANHOS = {16, 32, 64, 128, 256};
    private static boolean feito;

    private UmbraIcone() {}

    /** chamar na thread do jogo, depois da tela de carregamento do Forge */
    public static void aplicar() {
        if (feito) return;
        feito = true;
        try {
            List<ByteBuffer> bufs = new ArrayList<ByteBuffer>();
            for (int n : TAMANHOS) {
                ByteBuffer b = ler("/assets/umbra/textures/icone/icone_" + n + ".png");
                if (b != null) bufs.add(b);
            }
            if (!bufs.isEmpty()) Display.setIcon(bufs.toArray(new ByteBuffer[0]));
        } catch (Throwable t) {
            System.out.println("[UMBRA] nao consegui trocar o icone da janela: " + t);
        }
    }

    private static ByteBuffer ler(String caminho) throws Exception {
        InputStream in = UmbraIcone.class.getResourceAsStream(caminho);
        if (in == null) return null;
        BufferedImage img;
        try {
            img = ImageIO.read(in);
        } finally {
            in.close();
        }
        int w = img.getWidth(), h = img.getHeight();
        int[] px = img.getRGB(0, 0, w, h, null, 0, w);
        ByteBuffer b = ByteBuffer.allocate(4 * px.length);
        for (int p : px) b.putInt(p << 8 | p >>> 24 & 255); // ARGB -> RGBA (igual ao Minecraft)
        b.flip();
        return b;
    }
}
