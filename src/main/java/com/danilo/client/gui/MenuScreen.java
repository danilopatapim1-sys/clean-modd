package com.danilo.client.gui;

import com.danilo.client.module.Config;
import com.danilo.client.module.Module;
import com.danilo.client.module.Modules;
import com.danilo.client.module.Profiles;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MenuScreen extends Screen {
    // filtros (0-3) e telas separadas (4 = Capas, 5 = Profiles)
    private static final String[] NAV = {"Todos", "HUD", "PvP", "Cosmetics", "Capas", "Profiles"};
    private static final String[] NAV_ICON = {"cat_all", "cat_hud", "cat_pvp", "cat_cosmetics", "cat_capes", "cat_profiles"};
    private static final String[] CATS = {"All", "HUD", "PvP", "Cosmetics"};
    private static final int GAP = 8, CH = 66, NAV_H = 26;
    private static int lastTab = 0;

    private final long openTime = System.currentTimeMillis();
    private final Map<Module, Float> hov = new HashMap<>();
    private final Map<Module, Float> on = new HashMap<>();
    private int tab = lastTab;
    private float navSel = lastTab;
    private double scroll = 0, scrollTarget = 0;
    private String query = "";
    private int px, py, pw, ph;

    public MenuScreen() {
        super(Text.literal("Danilo Client"));
    }

    private int sb() { return pw >= 440 ? 128 : 44; }
    private boolean compact() { return sb() < 100; }
    private int mx0() { return px + sb() + 10; }
    private int mw() { return pw - sb() - 20; }

    private void layout(float ease) {
        pw = Math.min(520, Math.max(330, (int) (width * 0.62f)));
        pw = Math.min(pw, width - 16);
        int pos = width < 420 ? 1 : Modules.MENUBG.i("posicao");
        int slide = (int) ((1f - ease) * 30);
        px = pos == 0 ? 16 - slide : (pos == 2 ? width - pw - 16 + slide : (width - pw) / 2);
        ph = Math.min(height - 24, 400);
        py = (height - ph) / 2 + (pos == 1 ? (int) ((1f - ease) * 18) : 0);
    }

    private List<Module> visible() {
        List<Module> list = new ArrayList<>();
        String q = query.toLowerCase();
        for (Module m : Modules.ALL) {
            if (tab > 0 && !m.category.equals(CATS[tab])) continue;
            if (!q.isEmpty() && !m.name.toLowerCase().contains(q) && !m.id.contains(q)) continue;
            list.add(m);
        }
        return list;
    }

    private int cols() { return mw() >= 420 ? 3 : (mw() >= 270 ? 2 : 1); }
    private int cw() { return (mw() - GAP * (cols() - 1)) / cols(); }
    private int cx(int i) { return mx0() + (i % cols()) * (cw() + GAP); }
    private int viewTop() { return py + 50; }
    private int viewBottom() { return py + ph - 10; }
    private int cy(int i) { return viewTop() + 4 + (i / cols()) * (CH + GAP) - (int) scroll; }

    private int maxScroll(int count) {
        int rows = (count + cols() - 1) / cols();
        int content = rows * (CH + GAP) + 8;
        return Math.max(0, content - (viewBottom() - viewTop()));
    }

    private int navY(int i) { return py + 56 + i * (NAV_H + 3); }

    private static String clip(net.minecraft.client.font.TextRenderer tr, String s, int max) {
        if (tr.getWidth(s) <= max) return s;
        while (s.length() > 1 && tr.getWidth(s + "..") > max) s = s.substring(0, s.length() - 1);
        return s + "..";
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        float ease = Ui.ease(openTime, 380f);
        layout(ease);
        Ui.background(ctx, width, height, mx, my, ease, false);
        MatrixStack ms = ctx.getMatrices();
        int pa = Ui.panelAlpha();

        // painel de vidro + barra lateral
        Ui.rrect(ctx, px, py, pw, ph, Ui.argb(pa, 0x0A0C10));
        
        Ui.rborder(ctx, px, py, pw, ph, 0x22FFFFFF);

        // logo
        if (compact()) {
            ctx.drawCenteredTextWithShadow(textRenderer, "D", px + sb() / 2 + 2, py + 14, Ui.ORANGE);
        } else {
            ms.push();
            ms.translate(px + 14, py + 12, 0);
            ms.scale(1.5f, 1.5f, 1f);
            ctx.drawText(textRenderer, "DANILO", 0, 0, 0xFFFFFFFF, true);
            ms.pop();
            ctx.drawText(textRenderer, "CLIENT", px + 15, py + 29, Ui.ORANGE, false);
        }

        // navegacao
        navSel += (Math.min(tab, 3) - navSel) * 0.25f;
        int selY = py + 56 + Math.round(navSel * (NAV_H + 3));
        Ui.rrect(ctx, px + 8, selY, sb() - 12, NAV_H, 0x55F08A24);
        ctx.fill(px + 8, selY + 5, px + 10, selY + NAV_H - 5, Ui.ORANGE);
        for (int i = 0; i < NAV.length; i++) {
            int y = navY(i);
            boolean act = i == tab, hv = Ui.in(mx, my, px + 8, y, sb() - 12, NAV_H);
            if (i >= 4 && hv) Ui.rrect(ctx, px + 8, y, sb() - 12, NAV_H, 0x22FFFFFF);
            int col = act ? 0xFFFFFFFF : (hv ? 0xFFE0E3E8 : 0xFF9AA0A9);
            if (i == 3) { /* separador antes de Capas */ }
            Ui.icon(ctx, NAV_ICON[i], px + (compact() ? sb() / 2 - 8 : 16), y + 5, 16, col);
            if (!compact()) ctx.drawText(textRenderer, NAV[i], px + 38, y + 9, col, false);
        }
        ctx.fill(px + 12, navY(4) - 2, px + sb() - 8, navY(4) - 1, 0x22FFFFFF);
        int editY = navY(5) + NAV_H + 10;
        boolean editHover = Ui.in(mx, my, px + 8, editY, sb() - 16, 25);
        Ui.rrect(ctx, px + 8, editY, sb() - 16, 25, editHover ? 0x66F08A24 : 0x22FFFFFF);
        Ui.rborder(ctx, px + 8, editY, sb() - 16, 25, editHover ? 0x88F08A24 : 0x22FFFFFF);
        Ui.icon(ctx, "sliders-horizontal", px + (compact() ? sb() / 2 - 8 : 13), editY + 5, 15, 0xFFFFB066);
        if (!compact()) ctx.drawText(textRenderer, "Editar HUD", px + 34, editY + 9, 0xFFFFD2A0, false);
        if (!compact()) {
            String prof = Profiles.current == null ? "sem profile" : Profiles.current;
            ctx.drawText(textRenderer, clip(textRenderer, prof, sb() - 24), px + 14, py + ph - 34, 0xFFB0B5BE, false);
            ctx.drawText(textRenderer, "Right Shift fecha", px + 14, py + ph - 22, 0xFF6C727C, false);
        }

        // cabecalho da area principal
        String title = tab == 0 ? "Todos os modulos" : CATS[tab];
        List<Module> list = visible();
        ctx.drawText(textRenderer, title, mx0(), py + 14, 0xFFFFFFFF, true);
        ctx.drawText(textRenderer, list.size() + " modulos", mx0() + textRenderer.getWidth(title) + 8, py + 14, 0xFF7C828B, false);
        int sbW = Math.min(130, mw() - textRenderer.getWidth(title) - 80);
        if (sbW > 60) {
            int sx = mx0() + mw() - sbW, sy = py + 9;
            Ui.rrect(ctx, sx, sy, sbW, 18, Ui.argb(Math.min(255, pa + 70), 0x14171C));
            Ui.rborder(ctx, sx, sy, sbW, 18, query.isEmpty() ? 0x22FFFFFF : 0x88F08A24);
            boolean blink = (System.currentTimeMillis() / 500) % 2 == 0;
            String shown = query.isEmpty() ? "Digite para buscar" : clip(textRenderer, query, sbW - 14) + (blink ? "|" : "");
            ctx.drawText(textRenderer, shown, sx + 6, sy + 5, query.isEmpty() ? 0xFF666B73 : 0xFFFFFFFF, false);
        }
        ctx.fill(mx0(), py + 36, mx0() + mw(), py + 37, 0x22FFFFFF);

        // cartoes
        scrollTarget = Math.max(0, Math.min(scrollTarget, maxScroll(list.size())));
        scroll += (scrollTarget - scroll) * 0.3;

        ctx.enableScissor(mx0() - 2, viewTop(), mx0() + mw() + 2, viewBottom());
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int x = cx(i), y = cy(i), w = cw();
            if (y + CH < viewTop() - 4 || y > viewBottom()) continue;

            float appear = Math.max(0f, Math.min(1f, (System.currentTimeMillis() - openTime - i * 22L) / 260f));
            appear = 1f - (1f - appear) * (1f - appear);

            boolean hovered = Ui.in(mx, my, x, y, w, CH) && my >= viewTop() && my <= viewBottom();
            float h0 = hov.getOrDefault(m, 0f);
            h0 += ((hovered ? 1f : 0f) - h0) * 0.3f;
            hov.put(m, h0);
            float o0 = on.getOrDefault(m, m.enabled ? 1f : 0f);
            o0 += ((m.enabled ? 1f : 0f) - o0) * 0.25f;
            on.put(m, o0);

            int yy = y - Math.round(h0 * 2) + Math.round((1f - appear) * 10);
            int ca = Math.min(255, pa + 40), cah = Math.min(255, pa + 85);
            Ui.rrect(ctx, x, yy, w, CH, Ui.fade(Ui.lerp(Ui.argb(ca, 0x10131A), Ui.argb(cah, 0x222B35), h0), appear));
            Ui.rborder(ctx, x, yy, w, CH, Ui.fade(Ui.lerp(0x00FFFFFF, 0x77F08A24, Math.max(h0 * 0.7f, o0 * 0.45f)), appear));
            if (appear < 0.2f) continue;

            // caixinha do icone
            Ui.rrect(ctx, x + 8, yy + 8, 32, 32, Ui.lerp(0x22FFFFFF, 0x55F08A24, o0));
            Ui.icon(ctx, m.id, x + 13, yy + 13, 22, Ui.lerp(0xFFA0A6AF, 0xFFFFB066, o0));

            ctx.drawText(textRenderer, clip(textRenderer, m.name, w - 52), x + 47, yy + 20, Ui.lerp(0xFFC0C5CD, 0xFFFFFFFF, o0), false);

            // liga/desliga + engrenagem
            Ui.toggle(ctx, x + 9, yy + CH - 20, 34, 14, o0);
            ctx.drawText(textRenderer, m.enabled ? "ON" : "OFF", x + 49, yy + CH - 17, Ui.lerp(0xFF7C828B, 0xFF9CE03C, o0), false);
            boolean hg = Ui.in(mx, my, x + w - 30, y + CH - 24, 22, 20);
            Ui.rrect(ctx, x + w - 30, yy + CH - 24, 22, 20, hg ? 0x55FFFFFF : 0x22FFFFFF);
            Ui.icon(ctx, "gear", x + w - 26, yy + CH - 21, 14, hg ? 0xFFFFFFFF : 0xFFB0B5BE);
        }
        ctx.disableScissor();

        if (list.isEmpty()) {
            ctx.drawCenteredTextWithShadow(textRenderer, "Nada encontrado", mx0() + mw() / 2, py + 90, 0xFF7C828B);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        layout(1f);
        int editY = navY(5) + NAV_H + 10;
        if (Ui.in(mx, my, px + 8, editY, sb() - 16, 25)) {
            client.setScreen(new HudEditorScreen(this));
            return true;
        }
        for (int i = 0; i < NAV.length; i++) {
            if (Ui.in(mx, my, px + 8, navY(i), sb() - 12, NAV_H)) {
                if (i == 4) client.setScreen(new CapesScreen(this));
                else if (i == 5) client.setScreen(new ProfilesScreen(this));
                else { tab = i; lastTab = i; scroll = 0; scrollTarget = 0; }
                return true;
            }
        }
        if (my < viewTop() || my > viewBottom() || mx < mx0() || mx > mx0() + mw())
            return super.mouseClicked(mx, my, button);
        List<Module> list = visible();
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int x = cx(i), y = cy(i), w = cw();
            if (!Ui.in(mx, my, x, y, w, CH)) continue;
            boolean gear = Ui.in(mx, my, x + w - 30, y + CH - 24, 22, 20);
            if (gear || button == 1) {
                client.setScreen(m == Modules.CAPE ? new CapesScreen(this) : new SettingsScreen(this, m));
            } else {
                m.enabled = !m.enabled;
            }
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        scrollTarget = Math.max(0, Math.min(scrollTarget - amount * 30, maxScroll(visible().size())));
        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (chr >= 32 && chr != 127 && query.length() < 24) {
            query += chr;
            scroll = 0; scrollTarget = 0;
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !query.isEmpty()) {
            query = query.substring(0, query.length() - 1);
            scroll = 0; scrollTarget = 0;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
