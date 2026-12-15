package com.github.gabrielnxt99pixel.umbra.conquistas;

import com.github.gabrielnxt99pixel.umbra.online.UmbraOnline;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Conquistas e niveis do UMBRA.
 * O client conta o que acontece no jogo e manda para o Worker, que guarda tudo, confere os limites,
 * calcula as medalhas de contador e o nivel, e devolve o estado ("stats").
 */
public final class UmbraConquistas {

    // ------------------------------------------------------------------ definicoes

    public static final String COMUM = "comum", INCOMUM = "incomum", RARA = "rara", EPICA = "epica", LENDARIA = "lendaria";

    public static final class Medalha {
        public final String id, nome, desc, rar, cat, contador;
        public final int meta;

        Medalha(String id, String nome, String desc, String rar, String cat, String contador, int meta) {
            this.id = id; this.nome = nome; this.desc = desc; this.rar = rar; this.cat = cat; this.contador = contador; this.meta = meta;
        }

        public boolean secreta() {
            return id.equals("secreta");
        }
    }

    public static final String[] CATEGORIAS = {"Tempo de jogo", "PvP", "Itens", "Social", "Client", "Níveis", "Especiais"};
    public static final List<Medalha> TODAS = new ArrayList<Medalha>();
    private static final Map<String, Medalha> POR_ID = new HashMap<String, Medalha>();

    private static void m(String id, String nome, String desc, String rar, String cat, String cont, int meta) {
        Medalha x = new Medalha(id, nome, desc, rar, cat, cont, meta);
        TODAS.add(x);
        POR_ID.put(id, x);
    }

    static {
        String T = CATEGORIAS[0], P = CATEGORIAS[1], I = CATEGORIAS[2], S = CATEGORIAS[3], C = CATEGORIAS[4], N = CATEGORIAS[5], E = CATEGORIAS[6];
        m("primeiros_passos", "Primeiros Passos", "Abrir o UMBRA pela primeira vez", COMUM, T, null, 0);
        m("viciado", "Viciado", "Jogar 10 horas com o UMBRA", INCOMUM, T, "tempo", 36000);
        m("veterano", "Veterano", "Jogar 50 horas", RARA, T, "tempo", 180000);
        m("morador", "Morador", "Jogar 200 horas", EPICA, T, "tempo", 720000);
        m("eterno", "Eterno", "Jogar 1.000 horas", LENDARIA, T, "tempo", 3600000);
        m("fiel", "Fiel", "Abrir o UMBRA 7 dias seguidos", INCOMUM, T, "dias", 7);
        m("inabalavel", "Inabalável", "Abrir o UMBRA 30 dias seguidos", EPICA, T, "dias", 30);
        m("coruja", "Coruja", "Jogar entre 3h e 5h da manhã", RARA, T, null, 0);
        m("maratona", "Maratona", "Jogar 6 horas seguidas", RARA, T, null, 0);

        m("primeiro_sangue", "Primeiro Sangue", "Matar 1 jogador", COMUM, P, "kills", 1);
        m("cacador", "Caçador", "Matar 100 jogadores", INCOMUM, P, "kills", 100);
        m("matador", "Matador", "Matar 500 jogadores", RARA, P, "kills", 500);
        m("ceifador", "Ceifador", "Matar 2.500 jogadores", EPICA, P, "kills", 2500);
        m("deus_guerra", "Deus da Guerra", "Matar 10.000 jogadores", LENDARIA, P, "kills", 10000);
        m("imparavel", "Imparável", "10 kills sem morrer", RARA, P, null, 0);
        m("massacre", "Massacre", "25 kills sem morrer", EPICA, P, null, 0);
        m("combo_rei", "Combo Rei", "Combo de 10 hits sem levar dano", RARA, P, null, 0);
        m("combo_lendario", "Combo Lendário", "Combo de 20 hits sem levar dano", EPICA, P, null, 0);
        m("por_um_fio", "Por um Fio", "Matar alguém com menos de 1 coração", RARA, P, null, 0);
        m("vinganca", "Vingança", "Matar quem te matou por último", INCOMUM, P, null, 0);
        m("intocavel", "Intocável", "Matar alguém sem levar nenhum hit", EPICA, P, null, 0);
        m("duplo", "Duplo", "2 kills em 3 segundos", RARA, P, null, 0);
        m("triplo", "Triplo", "3 kills em 5 segundos", EPICA, P, null, 0);

        m("banquete_dourado", "Banquete Dourado", "Comer 100 maçãs douradas", INCOMUM, I, "macas", 100);
        m("perola_certeira", "Pérola Certeira", "Jogar 500 ender pearls", RARA, I, "perolas", 500);
        m("alquimista", "Alquimista", "Usar 200 poções", RARA, I, "pocoes", 200);
        m("quebra_tudo", "Quebra-Tudo", "Quebrar 10.000 blocos", EPICA, I, "blocos", 10000);

        m("amigavel", "Amigável", "Adicionar o primeiro amigo", COMUM, S, null, 0);
        m("popular", "Popular", "Ter 10 amigos", INCOMUM, S, null, 0);
        m("influente", "Influente", "Ter 25 amigos", RARA, S, null, 0);
        m("esquadrao", "Esquadrão", "Estar no mesmo servidor com 3 amigos do UMBRA", RARA, S, null, 0);
        m("exercito", "Exército", "Estar no mesmo servidor com 10 usuários do UMBRA", EPICA, S, null, 0);
        m("voz_umbra", "Voz do UMBRA", "Mandar 500 mensagens no chat do UMBRA", INCOMUM, S, "msgs", 500);
        m("recrutador", "Recrutador", "Um amigo seu entrar no UMBRA pela primeira vez", RARA, S, null, 0);

        m("estiloso", "Estiloso", "Equipar uma capa", COMUM, C, null, 0);
        m("colecionador", "Colecionador", "Usar 10 texturas diferentes", INCOMUM, C, "texturas", 10);
        m("curador", "Curador", "Usar 50 texturas diferentes", RARA, C, "texturas", 50);
        m("conjunto_completo", "Conjunto Completo", "Equipar um conjunto de texturas inteiro", RARA, C, null, 0);
        m("fotografo", "Fotógrafo", "Tirar 50 prints", INCOMUM, C, "prints", 50);
        m("paparazzi", "Paparazzi", "Tirar 500 prints", RARA, C, "prints", 500);
        m("mascote", "Mascote", "Ter um pet", INCOMUM, C, null, 0);
        m("fashion", "Fashion", "Usar capa, asas, aura e pet juntos", RARA, C, null, 0);
        m("engenheiro", "Engenheiro", "Compartilhar uma config com .config enviar", INCOMUM, C, null, 0);

        m("nivel_10", "Nível 10", "Chegar ao nível 10", INCOMUM, N, "nivel", 10);
        m("nivel_25", "Nível 25", "Chegar ao nível 25", RARA, N, "nivel", 25);
        m("nivel_50", "Nível 50", "Chegar ao nível 50", EPICA, N, "nivel", 50);
        m("nivel_100", "Nível 100", "Chegar ao nível 100", LENDARIA, N, "nivel", 100);

        m("fundador", "Fundador", "Usar o UMBRA até 31/01/2027", LENDARIA, E, null, 0);
        m("staff", "Staff", "Fazer parte da staff do UMBRA", LENDARIA, E, null, 0);
        m("testador", "Testador", "Ajudar a testar o UMBRA (dada pela staff)", EPICA, E, null, 0);
        m("aniversario", "Aniversário UMBRA", "Jogar no aniversário do UMBRA (09/12)", RARA, E, null, 0);
        m("secreta", "???", "Medalha secreta. Descubra como conseguir!", EPICA, E, null, 0);
    }

    public static Medalha medalha(String id) {
        return POR_ID.get(id);
    }

    public static String nomeRaridade(String r) {
        if (COMUM.equals(r)) return "Comum";
        if (INCOMUM.equals(r)) return "Incomum";
        if (RARA.equals(r)) return "Rara";
        if (EPICA.equals(r)) return "Épica";
        return "Lendária";
    }

    public static int corRaridade(String r) {
        if (COMUM.equals(r)) return 0xFEE8A06A;
        if (INCOMUM.equals(r)) return 0xFE5BE08A;
        if (RARA.equals(r)) return 0xFE6FB0FF;
        if (EPICA.equals(r)) return 0xFECF95FF;
        return 0xFEFFD659;
    }

    public static int ordemRaridade(String r) {
        if (COMUM.equals(r)) return 0;
        if (INCOMUM.equals(r)) return 1;
        if (RARA.equals(r)) return 2;
        if (EPICA.equals(r)) return 3;
        return 4;
    }

    // ------------------------------------------------------------------ estado (vem do Worker)

    private static final Map<String, Long> TENHO = new ConcurrentHashMap<String, Long>();
    private static final Map<String, Long> CONTADORES = new ConcurrentHashMap<String, Long>();
    private static volatile int xp, nivel, xpNivel, xpProximo = 10;
    private static volatile boolean recebido;

    /** nivel e 3 melhores medalhas de cada usuario online (para o perfil e o TAB) */
    private static final Map<String, Object[]> PERFIS = new ConcurrentHashMap<String, Object[]>();

    public static boolean tem(String id) { return TENHO.containsKey(id); }

    /** medalhas que voce escolheu mostrar no perfil (ate 3) */
    private static final List<String> VITRINE = new java.util.concurrent.CopyOnWriteArrayList<String>();

    public static boolean naVitrine(String id) { return VITRINE.contains(id); }
    public static int tamanhoVitrine() { return VITRINE.size(); }

    /** poe ou tira da vitrine; false se a vitrine estiver cheia ou sem conexao */
    public static boolean alternarVitrine(String id) {
        List<String> nova = new ArrayList<String>(VITRINE);
        if (nova.contains(id)) nova.remove(id);
        else if (nova.size() >= 3 || !tem(id)) return false;
        else nova.add(id);
        JsonObject o = new JsonObject();
        o.addProperty("type", "vitrine");
        JsonArray a = new JsonArray();
        for (String s2 : nova) a.add(new com.google.gson.JsonPrimitive(s2));
        o.add("ids", a);
        if (!UmbraOnline.enviarJson(o)) return false;
        VITRINE.clear();
        VITRINE.addAll(nova);
        return true;
    }
    public static long quando(String id) { Long t = TENHO.get(id); return t == null ? 0 : t; }
    public static int quantas() { return TENHO.size(); }
    public static int xp() { return xp; }
    public static int nivel() { return nivel; }
    public static int xpNivel() { return xpNivel; }
    public static int xpProximo() { return xpProximo; }
    public static boolean recebido() { return recebido; }

    /** valor atual de um contador (o do servidor + o que ainda nao foi enviado) */
    public static long contador(String nome) {
        if ("nivel".equals(nome)) return nivel;
        Long v = CONTADORES.get(nome);
        long base = v == null ? 0 : v;
        Integer p = PENDENTE.get(nome);
        if (p != null && !"texturas".equals(nome)) base += p;
        return base;
    }

    public static Object[] perfil(String nome) {
        return nome == null ? null : PERFIS.get(nome.toLowerCase());
    }

    /** "stats" do Worker */
    public static void receberStats(JsonObject o) {
        try {
            if (o.has("m") && o.get("m").isJsonObject()) {
                Set<String> novasLocais = new LinkedHashSet<String>();
                Map<String, Long> m = new HashMap<String, Long>();
                for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("m").entrySet()) m.put(e.getKey(), e.getValue().getAsLong());
                TENHO.keySet().retainAll(m.keySet());
                TENHO.putAll(m);
            }
            if (o.has("c") && o.get("c").isJsonObject()) {
                CONTADORES.clear();
                for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("c").entrySet()) {
                    try { CONTADORES.put(e.getKey(), e.getValue().getAsLong()); } catch (Exception ignored) {}
                }
            }
            if (o.has("vit") && o.get("vit").isJsonArray()) {
                List<String> v = new ArrayList<String>();
                for (JsonElement e : o.getAsJsonArray("vit")) v.add(e.getAsString());
                VITRINE.clear();
                VITRINE.addAll(v);
            }
            if (o.has("xp")) xp = o.get("xp").getAsInt();
            if (o.has("lv")) nivel = o.get("lv").getAsInt();
            if (o.has("xpNivel")) xpNivel = o.get("xpNivel").getAsInt();
            if (o.has("xpProximo")) xpProximo = o.get("xpProximo").getAsInt();
            recebido = true;
            if (o.has("novas") && o.get("novas").isJsonArray()) {
                for (JsonElement e : o.getAsJsonArray("novas")) {
                    Medalha md = POR_ID.get(e.getAsString());
                    if (md != null) MedalhaToast.mostrar(md);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /** "perfis" (dentro do estado) do Worker */
    public static void receberPerfis(JsonObject perfis) {
        PERFIS.clear();
        for (Map.Entry<String, JsonElement> e : perfis.entrySet()) {
            try {
                JsonObject p = e.getValue().getAsJsonObject();
                List<String> top = new ArrayList<String>();
                if (p.has("top")) for (JsonElement t : p.getAsJsonArray("top")) top.add(t.getAsString());
                PERFIS.put(e.getKey().toLowerCase(), new Object[]{p.has("lv") ? p.get("lv").getAsInt() : 0, top});
            } catch (Throwable ignored) {
            }
        }
    }

    /** outra pessoa conseguiu uma medalha epica ou lendaria */
    public static void avisoConquista(String nome, String id) {
        Medalha md = POR_ID.get(id);
        if (md == null) return;
        Minecraft mc = Minecraft.getMinecraft();
        String eu = mc.getSession() != null ? mc.getSession().getUsername() : "";
        if (nome.equalsIgnoreCase(eu)) return;
        final String msg = EnumChatFormatting.GOLD + "[UMBRA] " + EnumChatFormatting.WHITE + nome + EnumChatFormatting.GRAY + " desbloqueou a medalha "
                + (LENDARIA.equals(md.rar) ? EnumChatFormatting.GOLD : EnumChatFormatting.LIGHT_PURPLE) + md.nome
                + EnumChatFormatting.GRAY + " (" + nomeRaridade(md.rar) + ")!";
        mc.addScheduledTask(new Runnable() {
            @Override public void run() {
                if (Minecraft.getMinecraft().thePlayer != null) Minecraft.getMinecraft().thePlayer.addChatMessage(new ChatComponentText(msg));
            }
        });
    }

    public static void conexaoPerdida() {
        PERFIS.clear();
    }

    // ------------------------------------------------------------------ o que ainda nao foi enviado

    private static final Map<String, Integer> PENDENTE = new ConcurrentHashMap<String, Integer>();
    private static final Set<String> EVENTOS = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
    private static final Set<String> TEXTURAS = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
    private static volatile long ultimoEnvio, eventoEm;

    public static void somar(String contador, int v) {
        if (v <= 0) return;
        Integer a = PENDENTE.get(contador);
        PENDENTE.put(contador, (a == null ? 0 : a) + v);
    }

    public static void evento(String id) {
        if (tem(id) || !POR_ID.containsKey(id)) return;
        if (EVENTOS.add(id)) eventoEm = System.currentTimeMillis();
    }

    /** chamado quando uma textura e equipada ("espada:brasa") */
    public static void texturaUsada(String id) {
        if (id == null || id.endsWith(":")) return;
        TEXTURAS.add(id);
    }

    private static void talvezEnviar(long agora) {
        boolean temEvento = !EVENTOS.isEmpty() && agora - eventoEm > 1500;
        if (!temEvento && agora - ultimoEnvio < 60000) return;
        if (PENDENTE.isEmpty() && EVENTOS.isEmpty() && TEXTURAS.isEmpty()) { ultimoEnvio = agora; return; }
        JsonObject o = new JsonObject();
        o.addProperty("type", "stats");
        JsonObject d = new JsonObject();
        Map<String, Integer> copia = new HashMap<String, Integer>(PENDENTE);
        for (Map.Entry<String, Integer> e : copia.entrySet()) d.addProperty(e.getKey(), e.getValue());
        o.add("d", d);
        JsonArray ev = new JsonArray();
        List<String> evs = new ArrayList<String>(EVENTOS);
        for (String s : evs) ev.add(new com.google.gson.JsonPrimitive(s));
        o.add("ev", ev);
        JsonArray tx = new JsonArray();
        List<String> txs = new ArrayList<String>(TEXTURAS);
        for (String s : txs) tx.add(new com.google.gson.JsonPrimitive(s));
        o.add("tex", tx);
        if (!UmbraOnline.enviarJson(o)) return; // sem conexao: tenta de novo depois
        for (Map.Entry<String, Integer> e : copia.entrySet()) {
            Integer a = PENDENTE.get(e.getKey());
            if (a == null) continue;
            int resto = a - e.getValue();
            if (resto <= 0) PENDENTE.remove(e.getKey()); else PENDENTE.put(e.getKey(), resto);
        }
        EVENTOS.removeAll(evs);
        TEXTURAS.removeAll(txs);
        ultimoEnvio = agora;
    }

    // ------------------------------------------------------------------ rastreio no jogo

    private static final class Alvo {
        long primeiroHit, ultimoHit;
        boolean leveiDano, maoVazia;
    }

    private static final Map<Integer, Alvo> ALVOS = new HashMap<Integer, Alvo>();
    private static final List<Long> KILLS_RECENTES = new ArrayList<Long>();
    private static long msJogo, msSessao, ultimoTick, ultimaChecagem, ultimoHitCombo;
    private static int sequencia, combo, ultimoHurt;
    private static String ultimoAtacante, quemMeMatou;
    private static long ultimoAtacanteEm;
    private static boolean morto, usandoMaca, usandoPocao;
    private static int qtdUso, slotUso;

    public static final UmbraConquistas EVENTOS_FORGE = new UmbraConquistas();

    private UmbraConquistas() {}

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        long agora = System.currentTimeMillis();
        long dt = ultimoTick == 0 ? 0 : Math.min(1000, agora - ultimoTick);
        ultimoTick = agora;
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP p = mc.thePlayer;
        try {
            if (p != null && mc.theWorld != null && !mc.isGamePaused()) {
                msJogo += dt;
                msSessao += dt;
                if (msJogo >= 1000) {
                    somar("tempo", (int) (msJogo / 1000));
                    msJogo %= 1000;
                }
                if (msSessao >= 6L * 3600000) evento("maratona");
                combate(mc, p, agora);
                itens(p);
                if (agora - ultimaChecagem > 5000) {
                    ultimaChecagem = agora;
                    checagens(mc);
                }
            } else {
                if (mc.theWorld == null) msSessao = 0; // saiu do mundo: a maratona recomeca
                ALVOS.clear();
            }
            talvezEnviar(agora);
        } catch (Throwable ignored) {
        }
    }

    private static void combate(Minecraft mc, EntityPlayerSP p, long agora) {
        // levei dano agora? (hurtTime sobe de 0)
        if (p.hurtTime > 0 && ultimoHurt == 0) {
            combo = 0;
            for (Alvo a : ALVOS.values()) a.leveiDano = true;
            EntityPlayer perto = null;
            double melhor = 36;
            for (EntityPlayer o : mc.theWorld.playerEntities) {
                if (o == p) continue;
                double d = o.getDistanceSqToEntity(p);
                if (d < melhor) { melhor = d; perto = o; }
            }
            if (perto != null) {
                ultimoAtacante = perto.getGameProfile().getName();
                ultimoAtacanteEm = agora;
            }
        }
        ultimoHurt = p.hurtTime;
        if (agora - ultimoHitCombo > 2500) combo = 0;

        // morri
        boolean mortoAgora = p.getHealth() <= 0 || p.isDead;
        if (mortoAgora && !morto) {
            sequencia = 0;
            combo = 0;
            quemMeMatou = ultimoAtacante != null && agora - ultimoAtacanteEm < 10000 ? ultimoAtacante : null;
            ALVOS.clear();
        }
        morto = mortoAgora;
        if (morto) return;

        // kills
        Iterator<Map.Entry<Integer, Alvo>> it = ALVOS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, Alvo> en = it.next();
            Alvo a = en.getValue();
            Entity ent = mc.theWorld.getEntityByID(en.getKey());
            if (agora - a.ultimoHit > 4000) { it.remove(); continue; }
            if (!(ent instanceof EntityPlayer)) continue;
            EntityPlayer alvo = (EntityPlayer) ent;
            if (alvo.getHealth() <= 0 || alvo.deathTime > 0 || alvo.isDead) {
                it.remove();
                matei(alvo, a, p, agora);
            }
        }
    }

    private static void matei(EntityPlayer alvo, Alvo a, EntityPlayerSP p, long agora) {
        somar("kills", 1);
        sequencia++;
        if (sequencia >= 10) evento("imparavel");
        if (sequencia >= 25) evento("massacre");
        if (p.getHealth() < 2f) evento("por_um_fio");
        if (!a.leveiDano) evento("intocavel");
        if (a.maoVazia) evento("secreta");
        String nome = alvo.getGameProfile().getName();
        if (quemMeMatou != null && quemMeMatou.equalsIgnoreCase(nome)) {
            evento("vinganca");
            quemMeMatou = null;
        }
        KILLS_RECENTES.add(agora);
        while (!KILLS_RECENTES.isEmpty() && agora - KILLS_RECENTES.get(0) > 5000) KILLS_RECENTES.remove(0);
        int em3 = 0;
        for (long t : KILLS_RECENTES) if (agora - t <= 3000) em3++;
        if (em3 >= 2) evento("duplo");
        if (KILLS_RECENTES.size() >= 3) evento("triplo");
    }

    @SubscribeEvent
    public void ataque(AttackEntityEvent e) {
        try {
            Minecraft mc = Minecraft.getMinecraft();
            if (e.entityPlayer != mc.thePlayer || !(e.target instanceof EntityPlayer)) return;
            EntityPlayer alvo = (EntityPlayer) e.target;
            long agora = System.currentTimeMillis();
            Alvo a = ALVOS.get(alvo.getEntityId());
            if (a == null) {
                a = new Alvo();
                a.primeiroHit = agora;
                ALVOS.put(alvo.getEntityId(), a);
            }
            a.ultimoHit = agora;
            a.maoVazia = mc.thePlayer.getHeldItem() == null;
            // hit que conta para o combo: o alvo nao estava invulneravel
            if (alvo.hurtTime == 0) {
                combo++;
                ultimoHitCombo = agora;
                if (combo >= 10) evento("combo_rei");
                if (combo >= 20) evento("combo_lendario");
            }
        } catch (Throwable ignored) {
        }
    }

    @SubscribeEvent
    public void usar(PlayerInteractEvent e) {
        try {
            Minecraft mc = Minecraft.getMinecraft();
            if (e.entityPlayer != mc.thePlayer || e.action == PlayerInteractEvent.Action.LEFT_CLICK_BLOCK) return;
            ItemStack s = mc.thePlayer.getHeldItem();
            if (s == null) return;
            if (s.getItem() == Items.ender_pearl) somar("perolas", 1);
            else if (s.getItem() instanceof ItemPotion && ItemPotion.isSplash(s.getMetadata())) somar("pocoes", 1);
        } catch (Throwable ignored) {
        }
    }

    /** maca dourada e pocao de beber: conta quando o uso termina e o item some da mao */
    private static void itens(EntityPlayerSP p) {
        ItemStack uso = p.getItemInUse();
        if (uso != null) {
            if (!usandoMaca && !usandoPocao) {
                usandoMaca = uso.getItem() == Items.golden_apple;
                usandoPocao = uso.getItem() instanceof ItemPotion && !ItemPotion.isSplash(uso.getMetadata());
                qtdUso = uso.stackSize;
                slotUso = p.inventory.currentItem;
            }
            return;
        }
        if (usandoMaca || usandoPocao) {
            ItemStack agora = p.inventory.getStackInSlot(slotUso);
            boolean usou = agora == null || agora.stackSize < qtdUso
                    || (usandoPocao && agora.getItem() == Items.glass_bottle);
            if (usou && p.inventory.currentItem == slotUso) somar(usandoMaca ? "macas" : "pocoes", 1);
        }
        usandoMaca = usandoPocao = false;
    }

    /** a cada 5 s: horario, amigos, cosmeticos, texturas, gente do UMBRA no servidor */
    private static void checagens(Minecraft mc) {
        int hora = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hora >= 3 && hora < 5) evento("coruja");

        int amigos = amigos().size();
        if (amigos >= 1) evento("amigavel");
        if (amigos >= 10) evento("popular");
        if (amigos >= 25) evento("influente");

        try {
            String capa = com.github.gabrielnxt99pixel.umbra.online.UmbraCapes.selecionada();
            boolean temCapa = capa != null && !capa.isEmpty() && !capa.equals("none");
            if (temCapa) evento("estiloso");
            String pet = com.github.gabrielnxt99pixel.umbra.cosmetics.UmbraCosmetics.meu(com.github.gabrielnxt99pixel.umbra.cosmetics.UmbraCosmetics.PET);
            String asas = com.github.gabrielnxt99pixel.umbra.cosmetics.UmbraCosmetics.meu(com.github.gabrielnxt99pixel.umbra.cosmetics.UmbraCosmetics.WINGS);
            String aura = com.github.gabrielnxt99pixel.umbra.cosmetics.UmbraCosmetics.meu(com.github.gabrielnxt99pixel.umbra.cosmetics.UmbraCosmetics.AURA);
            boolean temPet = pet != null && !pet.isEmpty();
            if (temPet) evento("mascote");
            if (temCapa && temPet && asas != null && !asas.isEmpty() && aura != null && !aura.isEmpty()) evento("fashion");
        } catch (Throwable ignored) {
        }

        try {
            for (com.github.gabrielnxt99pixel.umbra.texturas.UmbraTexturas.Conjunto k : com.github.gabrielnxt99pixel.umbra.texturas.UmbraTexturas.conjuntos()) {
                if (com.github.gabrielnxt99pixel.umbra.texturas.UmbraTexturas.conjuntoEquipado(k)) { evento("conjunto_completo"); break; }
            }
        } catch (Throwable ignored) {
        }

        if (mc.getNetHandler() != null) {
            int umbra = 0, amigosUmbra = 0;
            Set<String> lista = new java.util.HashSet<String>();
            for (String a : amigos()) lista.add(a.toLowerCase());
            for (NetworkPlayerInfo info : mc.getNetHandler().getPlayerInfoMap()) {
                if (info.getGameProfile() == null) continue;
                String n = info.getGameProfile().getName();
                if (!UmbraOnline.temUmbra(n) && !n.equalsIgnoreCase(mc.getSession().getUsername())) continue;
                umbra++;
                if (lista.contains(n.toLowerCase())) amigosUmbra++;
            }
            if (amigosUmbra >= 3) evento("esquadrao");
            if (umbra >= 10) evento("exercito");
        }
    }

    @SuppressWarnings("unchecked")
    private static List<String> amigos() {
        try {
            return com.umbra.Umbra.friends().list();
        } catch (Throwable t) {
            return Collections.emptyList();
        }
    }

    public static long msSessao() {
        return msSessao;
    }
}
