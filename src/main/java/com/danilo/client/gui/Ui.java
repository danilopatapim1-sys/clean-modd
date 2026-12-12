package com.danilo.client.gui;

import com.danilo.client.module.Modules;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

public class Ui {
    public static final Identifier BG = new Identifier("danilo", "textures/gui/menu_bg.png");
    public static final int BG_W = 1824, BG_H = 1788;
    public static final int ORANGE = 0xFFF08A24, GREEN = 0xFF86D12B;

    public static float ease(long start, float ms) {
        float p = Math.min(1f, (System.currentTimeMillis() - start) / ms);
        return 1f - (1f - p) * (1f - p) * (1f - p);
    }

    public static int lerp(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int aa = (a >>> 24) & 255, ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
        int ba = (b >>> 24) & 255, br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        return ((int) (aa + (ba - aa) * t) << 24) | ((int) (ar + (br - ar) * t) << 16)
                | ((int) (ag + (bg - ag) * t) << 8) | (int) (ab + (bb - ab) * t);
    }

    public static int argb(int alpha, int rgb) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (rgb & 0xFFFFFF);
    }

    /** Opacidade do painel (0-255), conforme "Transparencia do painel" do Fundo do Menu. */
    public static int panelAlpha() {
        return (int) (255 * (1f - Modules.MENUBG.f("vidro") / 100f));
    }

    /** Retangulo com cantos cortados (parece arredondado). */
    public static void rrect(DrawContext c, int x, int y, int w, int h, int color) {
        if (w < 6 || h < 6) { c.fill(x, y, x + w, y + h, color); return; }
        c.fill(x + 2, y, x + w - 2, y + h, color);
        c.fill(x + 1, y + 1, x + 2, y + h - 1, color);
        c.fill(x + w - 2, y + 1, x + w - 1, y + h - 1, color);
        c.fill(x, y + 2, x + 1, y + h - 2, color);
        c.fill(x + w - 1, y + 2, x + w, y + h - 2, color);
    }

    /** Borda fina que combina com o rrect. */
    public static void rborder(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x + 2, y, x + w - 2, y + 1, color);
        c.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
        c.fill(x, y + 2, x + 1, y + h - 2, color);
        c.fill(x + w - 1, y + 2, x + w, y + h - 2, color);
        c.fill(x + 1, y + 1, x + 2, y + 2, color);
        c.fill(x + w - 2, y + 1, x + w - 1, y + 2, color);
        c.fill(x + 1, y + h - 2, x + 2, y + h - 1, color);
        c.fill(x + w - 2, y + h - 2, x + w - 1, y + h - 1, color);
    }

    /** Fundo da tela: foto do Madara com leve zoom e movimento do mouse. */
    public static void background(DrawContext ctx, int w, int h, int mx, int my, float open, boolean extraDark) {
        ctx.fill(0, 0, w, h, 0xFF000000);
        double t = System.currentTimeMillis() / 1000.0;
        double zoom = 1.07 + 0.012 * Math.sin(t * 0.5) + (1 - open) * 0.12;
        double sc = Math.max(w / (double) BG_W, h / (double) BG_H) * zoom;
        int dw = (int) Math.ceil(BG_W * sc), dh = (int) Math.ceil(BG_H * sc);
        int x = (int) ((w - dw) / 2.0 + (mx - w / 2.0) / w * -18);
        int y = (int) (-(dh - h) * 0.2 + (my - h / 2.0) / h * -10);
        x = Math.max(w - dw, Math.min(0, x));
        y = Math.max(h - dh, Math.min(0, y));
        ctx.drawTexture(BG, x, y, dw, dh, 0f, 0f, BG_W, BG_H, BG_W, BG_H);
        int base = (int) (255 * Modules.MENUBG.f("escuro") / 100f);
        if (extraDark) base = Math.min(255, base + 15);
        ctx.fillGradient(0, 0, w, h, argb((int) (base * 0.35f), 0), argb((int) (base * 1.1f), 0));
    }
    // ---------- icones e controles ----------
    private static final String[] ICON_IDS = {"alvo", "armadura", "asas", "aura", "aureola", "back", "bioma", "brilhos", "capa", "cat_all", "cat_capes", "cat_cosmetics", "cat_hud", "cat_profiles", "cat_pvp", "chifres", "clima", "combo", "cooldown", "coords", "coroa", "cps", "efeitos", "estado", "fita", "fogobaixo", "fov", "fps", "fundo", "gear", "hitbox", "hitcolor", "hiteffect", "hitsound", "hora", "horajogo", "itemmao", "itens", "keys", "killeffect", "kills", "lowhp", "mira", "numdano", "orbes", "orelhas", "outline", "ping", "ram", "rastro", "reach", "relogio", "sembalanco", "semchuva", "semtremor", "servidor", "sprint", "swing", "timer", "velocidade", "vida", "viewmodel", "zoom"};
    private static final java.util.Map<String, Integer> ICON_INDEX = new java.util.HashMap<>();
    private static final Identifier ICON_ATLAS = new Identifier("danilo", "textures/gui/danilo_icons.png");
    private static final int ICON_COLS = 8, ICON_ROWS = 8;

    /** Icone desenhado (branco) pintado com a cor dada. Todos os icones ficam numa imagem so. */
    public static void icon(DrawContext c, String id, int x, int y, int size, int argb) {
        if (ICON_INDEX.isEmpty()) for (int i = 0; i < ICON_IDS.length; i++) ICON_INDEX.put(ICON_IDS[i], i);
        Integer idx = ICON_INDEX.get(id);
        if (idx == null) return;
        float a = ((argb >>> 24) & 255) / 255f, r = ((argb >> 16) & 255) / 255f,
                g = ((argb >> 8) & 255) / 255f, b = (argb & 255) / 255f;
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(r, g, b, a);
        c.drawTexture(ICON_ATLAS, x, y, size, size, (idx % ICON_COLS) * 64f, (idx / ICON_COLS) * 64f, 64, 64,
                ICON_COLS * 64, ICON_ROWS * 64);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
    }

    /** Botao liga/desliga (t = 0..1 anima entre desligado e ligado). */
    public static void toggle(DrawContext c, int x, int y, int w, int h, float t) {
        rrect(c, x, y, w, h, lerp(0xCC2A2F38, 0xFF86D12B, t));
        int k = h - 4;
        int kx = x + 2 + Math.round(t * (w - k - 4));
        rrect(c, kx, y + 2, k, k, lerp(0xFFB9BEC7, 0xFFFFFFFF, t));
    }

    /** Multiplica a opacidade de uma cor. */
    public static int fade(int argb, float f) {
        int a = (int) (((argb >>> 24) & 255) * Math.max(0f, Math.min(1f, f)));
        return (a << 24) | (argb & 0xFFFFFF);
    }

    /** Botao simples com cantos cortados. */
    public static void button(DrawContext c, net.minecraft.client.font.TextRenderer tr, int x, int y, int w, int h,
                              String label, boolean enabled, boolean hover, int color) {
        int base = color != 0 ? color : argb(Math.min(255, panelAlpha() + 90), 0x2A2F38);
        int col = !enabled ? 0x55262A31 : (hover ? lerp(base, 0xFFFFFFFF, 0.14f) : base);
        rrect(c, x, y, w, h, col);
        c.drawCenteredTextWithShadow(tr, label, x + w / 2, y + (h - 8) / 2, enabled ? 0xFFFFFFFF : 0xFF666B73);
    }

    public static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
