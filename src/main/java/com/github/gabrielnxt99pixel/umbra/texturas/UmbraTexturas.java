package com.github.gabrielnxt99pixel.umbra.texturas;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

/**
 * Aba "Textures": variantes de textura para itens, blocos e armadura, trocadas na hora (sem recarregar o resource pack).
 *
 * Onde ficam as variantes (nada de codigo para adicionar uma nova):
 *   src/main/resources/assets/umbra/textures/texturas/<pasta>/lista.txt   (uma linha por variante: arquivo | Nome)
 *   src/main/resources/assets/umbra/textures/texturas/<pasta>/<arquivo>.png
 * Armadura: <arquivo>_layer_1.png e <arquivo>_layer_2.png (formato da armadura do Minecraft, qualquer resolucao).
 * Pocao: opcional <arquivo>_overlay.png para trocar tambem o liquido (sem ele, fica o liquido colorido normal).
 *
 * Como funciona:
 *  - Itens e blocos: as variantes entram no atlas no TextureStitchEvent.Pre. O modelo da variante e montado uma vez
 *    (e guardado) e o MixinItemModelMesher / MixinBlockModelShapes so devolvem o objeto pronto.
 *  - Armadura: o MixinLayerArmorBase troca o ResourceLocation de diamond_layer_1/2; a textura carrega na primeira vez
 *    que aparece (TextureManager) e fica em cache.
 *  - A escolha de cada categoria fica em config/umbra/texturas.properties.
 */
public final class UmbraTexturas {

    public static final int ESPADA = 0, MACHADO = 1, PICARETA = 2, MACA = 3, PEROLA = 4, BEDROCK = 5, ENDSTONE = 6,
            POCAO = 7, ARMADURA = 8, TOTAL = 9;

    /** nomes das sub-abas, na ordem */
    public static final String[] NOME = {"Espada", "Machado", "Picareta", "Maçã dourada", "Ender Pearl", "Bedrock", "Endstone",
            "Poção", "Armadura"};
    /** pasta de cada categoria dentro de assets/umbra/textures/texturas/ */
    public static final String[] PASTA = {"espada", "machado", "picareta", "maca", "perola", "bedrock", "endstone", "pocao", "armadura"};
    /** textura original de cada categoria no atlas (cartao "Padrão") */
    public static final String[] ORIGINAL = {"minecraft:items/diamond_sword", "minecraft:items/diamond_axe",
            "minecraft:items/diamond_pickaxe", "minecraft:items/apple_golden", "minecraft:items/ender_pearl",
            "minecraft:blocks/bedrock", "minecraft:blocks/end_stone", "minecraft:items/potion_bottle_drinkable", null};
    public static final String ORIGINAL_LIQUIDO = "minecraft:items/potion_overlay";
    public static final ResourceLocation ARMADURA_1 = new ResourceLocation("textures/models/armor/diamond_layer_1.png");
    public static final ResourceLocation ARMADURA_2 = new ResourceLocation("textures/models/armor/diamond_layer_2.png");
    /** sufixo dos icones opcionais da armadura: <nome>_capacete.png, _peitoral, _calca, _botas */
    public static final String[] ICONE_PECA = {"capacete", "peitoral", "calca", "botas"};

    /** uma variante da lista */
    public static final class Variante {
        public final int categoria;
        public final String id, nome;
        /** no atlas (itens e blocos); null na armadura */
        public TextureAtlasSprite sprite, liquido;
        boolean temLiquido;
        /** armadura */
        public final ResourceLocation camada1, camada2;
        /** armadura: icones opcionais no inventario (capacete, peitoral, calca, botas); null = icone original */
        public final TextureAtlasSprite[] icones = new TextureAtlasSprite[4];
        final boolean[] temIcone = new boolean[4];

        Variante(int categoria, String id, String nome) {
            this.categoria = categoria;
            this.id = id;
            this.nome = nome;
            if (categoria == ARMADURA) {
                camada1 = new ResourceLocation("umbra", "textures/texturas/armadura/" + id + "_layer_1.png");
                camada2 = new ResourceLocation("umbra", "textures/texturas/armadura/" + id + "_layer_2.png");
            } else {
                camada1 = camada2 = null;
            }
        }

        ResourceLocation png() {
            return new ResourceLocation("umbra", "textures/texturas/" + PASTA[categoria] + "/" + id + ".png");
        }
    }

    /** modelo pronto + o modelo original de onde ele saiu (se o original mudar, por F3+T, monta de novo) */
    private static final class Cache {
        final IBakedModel base, modelo;
        Cache(IBakedModel base, IBakedModel modelo) {
            this.base = base;
            this.modelo = modelo;
        }
    }

    @SuppressWarnings("unchecked")
    private static final List<Variante>[] LISTAS = new List[TOTAL];
    private static final String[] escolhido = new String[TOTAL];
    private static volatile Variante[] ativa = new Variante[TOTAL];
    private static final Cache[] cacheItem = new Cache[TOTAL];
    private static final Cache[] cacheBloco = new Cache[TOTAL];
    private static final Cache[] cacheArm = new Cache[4];
    /** algum item trocado? (atalho para o mixin nao fazer nada quando esta tudo no padrao) */
    private static volatile boolean algumItem, algumBloco;
    private static boolean configLida;
    private static Item itemBedrock, itemEndstone;

    static {
        for (int i = 0; i < TOTAL; i++) {
            LISTAS[i] = Collections.emptyList();
            escolhido[i] = "";
        }
    }

    private UmbraTexturas() {}

    public static void iniciar() {
        MinecraftForge.EVENT_BUS.register(new UmbraTexturas.Eventos());
        garantirConfig();
    }

    // ------------------------------------------------------------------ atlas

    public static final class Eventos {
        @SubscribeEvent
        public void antes(TextureStitchEvent.Pre e) {
            garantirConfig();
            carregarListas();
            Mascara.limpar();
            for (int c = 0; c < TOTAL; c++) {
                if (c == ARMADURA) {
                    for (Variante v : LISTAS[c])
                        for (int k = 0; k < 4; k++)
                            v.icones[k] = v.temIcone[k] ? e.map.registerSprite(
                                    new ResourceLocation("umbra", "texturas/armadura/" + v.id + "_" + ICONE_PECA[k])) : null;
                    continue;
                }
                for (Variante v : LISTAS[c]) {
                    v.sprite = e.map.registerSprite(new ResourceLocation("umbra", "texturas/" + PASTA[c] + "/" + v.id));
                    v.liquido = v.temLiquido
                            ? e.map.registerSprite(new ResourceLocation("umbra", "texturas/" + PASTA[c] + "/" + v.id + "_overlay")) : null;
                }
            }
            resolverTodas();
        }

        @SubscribeEvent
        public void depois(TextureStitchEvent.Post e) {
            // o atlas foi montado de novo: as coordenadas mudaram, entao os modelos sao refeitos no proximo uso
            limparModelos();
        }
    }

    private static void carregarListas() {
        for (int c = 0; c < TOTAL; c++) {
            List<Variante> l = new ArrayList<Variante>();
            List<String> linhas = lerLinhas(new ResourceLocation("umbra", "textures/texturas/" + PASTA[c] + "/lista.txt"));
            for (String linha : linhas) {
                String t = linha.trim();
                if (t.isEmpty() || t.startsWith("#")) continue;
                String arq = t, nome = null;
                int bar = t.indexOf('|');
                if (bar >= 0) {
                    arq = t.substring(0, bar).trim();
                    nome = t.substring(bar + 1).trim();
                }
                if (arq.toLowerCase().endsWith(".png")) arq = arq.substring(0, arq.length() - 4);
                if (c == ARMADURA) arq = arq.replaceAll("_layer_[12]$", "");
                if (arq.isEmpty() || !arq.matches("[a-z0-9_.\\-/]+")) {
                    System.out.println("[UMBRA] Textures: nome de arquivo invalido em " + PASTA[c] + "/lista.txt: " + arq
                            + " (use so letras minusculas, numeros e _)");
                    continue;
                }
                if (nome == null || nome.isEmpty()) nome = bonito(arq);
                boolean repetido = false;
                for (Variante o : l) if (o.id.equals(arq)) repetido = true;
                if (repetido) continue;
                Variante v = new Variante(c, arq, nome);
                if (c == ARMADURA)
                    for (int k = 0; k < 4; k++)
                        v.temIcone[k] = existe(new ResourceLocation("umbra", "textures/texturas/armadura/" + arq + "_" + ICONE_PECA[k] + ".png"));
                if (c == POCAO) v.temLiquido = existe(new ResourceLocation("umbra", "textures/texturas/pocao/" + arq + "_overlay.png"));
                l.add(v);
            }
            LISTAS[c] = Collections.unmodifiableList(l);
        }
        carregarConjuntos();
    }

    // ------------------------------------------------------------------ conjuntos (aba Conjunto)

    /** um texture pack inteiro: a variante dele em cada categoria (null = o pack nao tem esse item) */
    public static final class Conjunto {
        public final String id, nome;
        public final Variante[] itens = new Variante[TOTAL];
        public int quantidade;

        Conjunto(String id, String nome) {
            this.id = id;
            this.nome = nome;
        }
    }

    private static volatile List<Conjunto> CONJUNTOS = Collections.emptyList();

    public static List<Conjunto> conjuntos() {
        return CONJUNTOS;
    }

    private static void carregarConjuntos() {
        List<Conjunto> out = new ArrayList<Conjunto>();
        for (String linha : lerLinhas(new ResourceLocation("umbra", "textures/texturas/conjuntos.txt"))) {
            String t = linha.trim();
            if (t.isEmpty() || t.startsWith("#")) continue;
            String id = t, nome = null;
            int bar = t.indexOf('|');
            if (bar >= 0) {
                id = t.substring(0, bar).trim();
                nome = t.substring(bar + 1).trim();
            }
            Conjunto k = new Conjunto(id, nome == null || nome.isEmpty() ? bonito(id) : nome);
            for (int c = 0; c < TOTAL; c++) {
                k.itens[c] = achar(c, id);
                if (k.itens[c] != null) k.quantidade++;
            }
            if (k.quantidade > 0) out.add(k);
        }
        CONJUNTOS = Collections.unmodifiableList(out);
    }

    /** true se todos os itens do conjunto estao equipados agora */
    public static boolean conjuntoEquipado(Conjunto k) {
        if (k == null) return false;
        for (int c = 0; c < TOTAL; c++) if (k.itens[c] != null && !k.id.equals(escolhido(c))) return false;
        return true;
    }

    /** true se algum item do conjunto esta equipado */
    public static boolean conjuntoEmUso(Conjunto k) {
        if (k == null) return false;
        for (int c = 0; c < TOTAL; c++) if (k.itens[c] != null && k.id.equals(escolhido(c))) return true;
        return false;
    }

    /** equipa todos os itens do conjunto de uma vez (as categorias que o pack nao tem ficam como estao) */
    public static void equiparConjunto(Conjunto k) {
        trocarConjunto(k, true);
    }

    /** volta ao padrao as categorias que estao com um item desse conjunto */
    public static void removerConjunto(Conjunto k) {
        trocarConjunto(k, false);
    }

    private static void trocarConjunto(Conjunto k, boolean equipar) {
        if (k == null) return;
        garantirConfig();
        boolean blocos = false;
        for (int c = 0; c < TOTAL; c++) {
            if (k.itens[c] == null) continue;
            String antes = escolhido(c), depois = equipar ? k.id : (k.id.equals(antes) ? "" : antes);
            if (antes.equals(depois)) continue;
            escolhido[c] = depois;
            if (!depois.isEmpty()) com.github.gabrielnxt99pixel.umbra.conquistas.UmbraConquistas.texturaUsada(PASTA[c] + ":" + depois);
            if (c == BEDROCK || c == ENDSTONE) blocos = true;
        }
        resolverTodas();
        salvar();
        if (blocos) {
            preparaBloco(BEDROCK);
            preparaBloco(ENDSTONE);
            reconstruirChunks();
        }
    }

    private static String bonito(String arq) {
        String s = arq.replace('_', ' ').replace('-', ' ').trim();
        return s.isEmpty() ? arq : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private static List<String> lerLinhas(ResourceLocation rl) {
        List<String> out = new ArrayList<String>();
        try {
            IResource r = Minecraft.getMinecraft().getResourceManager().getResource(rl);
            InputStream in = r.getInputStream();
            try {
                BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
                String s;
                while ((s = br.readLine()) != null) out.add(s.replace("﻿", ""));
            } finally {
                in.close();
            }
        } catch (Throwable ignored) {
            // sem lista = so o Padrao
        }
        return out;
    }

    private static boolean existe(ResourceLocation rl) {
        try {
            Minecraft.getMinecraft().getResourceManager().getResource(rl).getInputStream().close();
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    // ------------------------------------------------------------------ escolha

    public static List<Variante> lista(int c) {
        return LISTAS[c];
    }

    /** id escolhido na categoria ("" = Padrao) */
    public static String escolhido(int c) {
        garantirConfig();
        Variante v = ativa[c];
        return v == null ? "" : v.id;
    }

    public static Variante ativa(int c) {
        return ativa[c];
    }

    public static Variante achar(int c, String id) {
        if (id == null || id.isEmpty()) return null;
        for (Variante v : LISTAS[c]) if (v.id.equals(id)) return v;
        return null;
    }

    /** equipa (id "" = volta ao padrao). Salva na hora. */
    public static void equipar(int c, String id) {
        garantirConfig();
        String antes = escolhido(c);
        escolhido[c] = id == null ? "" : id;
        if (id != null && !id.isEmpty()) com.github.gabrielnxt99pixel.umbra.conquistas.UmbraConquistas.texturaUsada(PASTA[c] + ":" + id);
        resolverTodas();
        salvar();
        if (antes.equals(escolhido(c))) return;
        if (c == BEDROCK || c == ENDSTONE) {
            // monta o modelo novo aqui (thread do jogo) antes de pedir os chunks, para as threads de chunk so lerem o cache
            preparaBloco(c);
            reconstruirChunks();
        }
    }

    private static void resolverTodas() {
        Variante[] nova = new Variante[TOTAL];
        boolean item = false, bloco = false;
        for (int c = 0; c < TOTAL; c++) {
            nova[c] = achar(c, escolhido[c]);
            if (nova[c] == null) continue;
            if (c == BEDROCK || c == ENDSTONE) bloco = true;
            else if (c != ARMADURA) item = true;
            if (c == BEDROCK || c == ENDSTONE) item = true; // o bloco na mao tambem troca
            if (c == ARMADURA) for (boolean t : nova[c].temIcone) if (t) item = true;
        }
        limparModelos();
        ativa = nova;
        algumItem = item;
        algumBloco = bloco;
    }

    private static void limparModelos() {
        for (int c = 0; c < TOTAL; c++) {
            cacheItem[c] = null;
            cacheBloco[c] = null;
        }
        for (int k = 0; k < 4; k++) cacheArm[k] = null;
    }

    /**
     * Bedrock/Endstone: o modelo do bloco troca de sprite, mas os chunks ja desenhados guardam os quads antigos.
     * Entao, so quando voce equipa ou remove, os chunks em volta sao marcados para reconstruir UMA vez.
     * Nunca por frame: depois disso o MixinBlockModelShapes so devolve o modelo que esta no cache.
     */
    private static void reconstruirChunks() {
        Minecraft mc = Minecraft.getMinecraft();
        Entity olho = mc.getRenderViewEntity();
        if (mc.theWorld == null || mc.renderGlobal == null || olho == null) return;
        int r = (mc.gameSettings.renderDistanceChunks + 1) * 16;
        int x = MathHelper.floor_double(olho.posX), z = MathHelper.floor_double(olho.posZ);
        mc.renderGlobal.markBlockRangeForRenderUpdate(x - r, 0, z - r, x + r, 255, z + r);
    }

    // ------------------------------------------------------------------ config

    private static File arquivoConfig() {
        try {
            File d = com.umbra.Umbra.configDir();
            if (d != null) return new File(d, "texturas.properties");
        } catch (Throwable ignored) {
        }
        return new File(new File(Minecraft.getMinecraft().mcDataDir, "config/umbra"), "texturas.properties");
    }

    /** le de novo config/umbra/texturas.properties (usado pelo .config usar) */
    public static void recarregarConfig() {
        configLida = false;
        garantirConfig();
        preparaBloco(BEDROCK);
        preparaBloco(ENDSTONE);
        reconstruirChunks();
    }

    private static void garantirConfig() {
        if (configLida) return;
        configLida = true;
        File f = arquivoConfig();
        if (!f.isFile()) return;
        Properties p = new Properties();
        try {
            InputStream in = new FileInputStream(f);
            try {
                p.load(in);
            } finally {
                in.close();
            }
        } catch (Throwable t) {
            return;
        }
        for (int c = 0; c < TOTAL; c++) {
            String v = p.getProperty(PASTA[c], "").trim();
            escolhido[c] = v;
        }
        resolverTodas();
    }

    private static void salvar() {
        Properties p = new Properties();
        for (int c = 0; c < TOTAL; c++) p.setProperty(PASTA[c], escolhido[c]);
        File f = arquivoConfig();
        try {
            f.getParentFile().mkdirs();
            OutputStream out = new FileOutputStream(f);
            try {
                p.store(out, "UMBRA - aba Textures (variante escolhida em cada categoria; vazio = padrao)");
            } finally {
                out.close();
            }
        } catch (Throwable t) {
            System.out.println("[UMBRA] Textures: nao consegui salvar " + f + ": " + t);
        }
    }

    // ------------------------------------------------------------------ usados pelos mixins

    /** categoria do item, ou -1. So comparacoes, sem alocar nada. */
    private static int categoriaDoItem(ItemStack s) {
        Item it = s.getItem();
        if (it == null) return -1;
        if (it == Items.diamond_sword) return ESPADA;
        if (it == Items.diamond_axe) return MACHADO;
        if (it == Items.diamond_pickaxe) return PICARETA;
        if (it == Items.golden_apple) return MACA;
        if (it == Items.ender_pearl) return PEROLA;
        if (it == Items.diamond_helmet || it == Items.diamond_chestplate || it == Items.diamond_leggings || it == Items.diamond_boots)
            return ARMADURA;
        if (it == Items.potionitem) return ItemPotion.isSplash(s.getMetadata()) ? -1 : POCAO;
        if (itemBedrock == null) {
            itemBedrock = Item.getItemFromBlock(Blocks.bedrock);
            itemEndstone = Item.getItemFromBlock(Blocks.end_stone);
        }
        if (it == itemBedrock) return BEDROCK;
        if (it == itemEndstone) return ENDSTONE;
        return -1;
    }

    /** MixinItemModelMesher: modelo da variante para este item, ou null (fica o original) */
    public static IBakedModel trocarItem(ItemStack s, IBakedModel original) {
        if (!algumItem || s == null || original == null) return null;
        int c = categoriaDoItem(s);
        if (c < 0) return null;
        Variante v = ativa[c];
        if (v == null) return null;
        if (c == ARMADURA) {
            Item it = s.getItem();
            int p = it == Items.diamond_helmet ? 0 : it == Items.diamond_chestplate ? 1 : it == Items.diamond_leggings ? 2 : 3;
            TextureAtlasSprite ic = v.icones[p];
            if (ic == null) return null;
            Cache k = cacheArm[p];
            if (k == null || k.base != original) {
                k = new Cache(original, montarIcone(v, ic, ICONE_PECA[p], original));
                cacheArm[p] = k;
            }
            return k.modelo;
        }
        if (v.sprite == null) return null;
        Cache k = cacheItem[c];
        if (k == null || k.base != original) {
            k = new Cache(original, montarItem(c, v, original));
            cacheItem[c] = k;
        }
        return k.modelo;
    }

    /** MixinBlockModelShapes: modelo do bloco com a variante, ou null. Pode ser chamado pelas threads de chunk. */
    public static IBakedModel trocarBloco(IBlockState estado, IBakedModel original) {
        if (!algumBloco || estado == null || original == null) return null;
        int c;
        if (estado.getBlock() == Blocks.bedrock) c = BEDROCK;
        else if (estado.getBlock() == Blocks.end_stone) c = ENDSTONE;
        else return null;
        Variante v = ativa[c];
        if (v == null || v.sprite == null) return null;
        Cache k = cacheBloco[c];
        if (k == null || k.base != original) {
            k = new Cache(original, remapear(c, v, original));
            cacheBloco[c] = k;
        }
        return k.modelo;
    }

    private static void preparaBloco(int c) {
        try {
            Minecraft mc = Minecraft.getMinecraft();
            IBlockState st = (c == BEDROCK ? Blocks.bedrock : Blocks.end_stone).getDefaultState();
            mc.getBlockRendererDispatcher().getBlockModelShapes().getModelForState(st);
        } catch (Throwable ignored) {
        }
    }

    /** MixinLayerArmorBase: textura da armadura de diamante, ou null */
    public static ResourceLocation armadura(ItemStack s, int camada) {
        Variante v = ativa[ARMADURA];
        if (v == null || s == null) return null;
        Item it = s.getItem();
        if (it != Items.diamond_helmet && it != Items.diamond_chestplate && it != Items.diamond_leggings && it != Items.diamond_boots)
            return null;
        return camada == 2 ? v.camada2 : v.camada1;
    }

    // ------------------------------------------------------------------ montagem dos modelos (uma vez por variante)

    private static IBakedModel montarItem(int c, Variante v, IBakedModel original) {
        try {
            if (c == BEDROCK || c == ENDSTONE) return remapear(c, v, original);
            List<BakedQuad> q = new ArrayList<BakedQuad>();
            if (c == POCAO) {
                if (v.liquido != null) {
                    ModeloTextura.quadsItem(q, v.liquido, Mascara.ler(v.id + "_overlay", c), 0);
                } else {
                    // liquido colorido original (tint 0 = cor da pocao)
                    for (BakedQuad b : original.getGeneralQuads()) if (b.getTintIndex() == 0) q.add(b);
                }
            }
            ModeloTextura.quadsItem(q, v.sprite, Mascara.ler(v.id, c), -1);
            return ModeloTextura.criar(original, q, null, v.sprite);
        } catch (Throwable t) {
            System.out.println("[UMBRA] Textures: erro montando " + PASTA[c] + "/" + v.id + ": " + t);
            return original;
        }
    }

    private static IBakedModel montarIcone(Variante v, TextureAtlasSprite ic, String peca, IBakedModel original) {
        try {
            List<BakedQuad> q = new ArrayList<BakedQuad>();
            ModeloTextura.quadsItem(q, ic, Mascara.ler(v.id + "_" + peca, ARMADURA), -1);
            return ModeloTextura.criar(original, q, null, ic);
        } catch (Throwable t) {
            System.out.println("[UMBRA] Textures: erro no icone " + v.id + "_" + peca + ": " + t);
            return original;
        }
    }

    private static IBakedModel remapear(int c, Variante v, IBakedModel original) {
        try {
            TextureAtlasSprite de = Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(ORIGINAL[c]);
            @SuppressWarnings("unchecked")
            List<BakedQuad>[] faces = new List[EnumFacing.values().length];
            for (EnumFacing f : EnumFacing.values()) faces[f.ordinal()] = ModeloTextura.remapear(original.getFaceQuads(f), de, v.sprite);
            return ModeloTextura.criar(original, ModeloTextura.remapear(original.getGeneralQuads(), de, v.sprite), faces, v.sprite);
        } catch (Throwable t) {
            System.out.println("[UMBRA] Textures: erro trocando " + PASTA[c] + "/" + v.id + ": " + t);
            return original;
        }
    }

    /** atlas dos blocos/itens (para desenhar os cartoes) */
    public static ResourceLocation atlas() {
        return TextureMap.locationBlocksTexture;
    }

    public static TextureAtlasSprite original(int c) {
        if (ORIGINAL[c] == null) return null;
        return Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(ORIGINAL[c]);
    }

    public static TextureAtlasSprite liquidoOriginal() {
        return Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(ORIGINAL_LIQUIDO);
    }
}
