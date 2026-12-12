package com.danilo.client.gui;

import com.danilo.client.module.Config;
import com.danilo.client.module.Module;
import com.danilo.client.module.Modules;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** Editor visual de HUD: arraste os elementos para posiciona-los na tela. */
public class HudEditorScreen extends Screen {
    private final Screen parent;
    private final List<Module> hud = new ArrayList<>();
    private Module selected, dragging;
    private boolean grid = true, snap = true;
    private double grabX, grabY;

    public HudEditorScreen(Screen parent) {
        super(Text.literal("Danilo HUD Studio"));
        this.parent = parent;
        for (Module m : Modules.ALL) if ("HUD".equals(m.category)) hud.add(m);
    }

    private int sw() { return width; }
    private int sh() { return height; }

    private String sample(Module m) {
        switch (m.id) {
            case "fps": return "144 FPS";
            case "cps": return "CPS: 8 | 3";
            case "ping": return "42 ms";
            case "pinggraph": return "PING 42 ms";
            case "coords": return "XYZ: 120 64 -38";
            case "relogio": return "12:45:30";
            case "armadura": return "Armadura";
            case "efeitos": return "Velocidade  0:32";
            case "keys": return "W  A  S  D";
            case "itens": return "Pearl x3";
            case "velocidade": return "5.2 blocos/s";
            case "ram": return "RAM: 2048 MB";
            case "itemmao": return "Espada de diamante";
            case "horajogo": return "Dia 4  12:30";
            case "servidor": return "servidor.boxpvp.net";
            case "combo": return "Combo: 5";
            case "reach": return "Reach: 3.00";
            case "alvo": return "Jogador  ♥  18 HP";
            case "cooldown": return "Pearl  █████";
            case "estado": return "[Correndo]";
            case "kills": return "Kills: 12";
            case "timer": return "Combate: 2.4s";
            case "bioma": return "Planicie | luz 15";
            default: return m.name;
        }
    }

    private int boxW(Module m) {
        if (m.id.equals("keys")) return 72;
        if (m.id.equals("alvo")) return 142;
        return Math.max(44, Math.min(166, client.textRenderer.getWidth(sample(m)) + 12));
    }
    private int boxH(Module m) {
        if (m.id.equals("keys")) return 88;
        if (m.id.equals("alvo")) return 44;
        if (m.id.equals("pinggraph")) return 40;
        return 18;
    }
    private int x(Module m) { return (int)(m.f("x") / 100.0 * Math.max(1, sw() - boxW(m))); }
    private int y(Module m) { return (int)(m.f("y") / 100.0 * Math.max(1, sh() - boxH(m))); }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x99050910);
        if (grid) {
            for (int gx = 0; gx < width; gx += 20) ctx.fill(gx, 0, gx + 1, height, 0x12FFFFFF);
            for (int gy = 0; gy < height; gy += 20) ctx.fill(0, gy, width, gy + 1, 0x12FFFFFF);
        }
        ctx.fill(0, 0, width, 34, 0xDD090C12);
        ctx.drawText(textRenderer, "DANILO HUD STUDIO", 12, 12, 0xFFFFB066, true);
        ctx.drawText(textRenderer, "Arraste os elementos com o mouse  |  Botao direito: ativar/desativar",
                160, 12, 0xFFCFD4DC, false);

        // preview de todos os widgets HUD, inclusive desativados para facilitar a organizacao.
        for (Module m : hud) {
            int bx = x(m), by = y(m), bw = boxW(m), bh = boxH(m);
            boolean active = m.enabled;
            boolean hover = mx >= bx && mx <= bx + bw && my >= by && my <= by + bh;
            int fill = m == selected ? 0xDD70401E : (active ? 0xCC111820 : 0x99505050);
            ctx.fill(bx, by, bx + bw, by + bh, fill);
            ctx.fill(bx, by, bx + bw, by + 1, m == selected ? 0xFFFFB066 : 0x66FFFFFF);
            ctx.fill(bx, by + bh - 1, bx + bw, by + bh, 0x44FFFFFF);
            ctx.fill(bx, by, bx + 1, by + bh, 0x44FFFFFF);
            ctx.fill(bx + bw - 1, by, bx + bw, by + bh, 0x44FFFFFF);
            String label = sample(m);
            if (m.id.equals("keys")) label = "W   A S D";
            ctx.drawText(textRenderer, label, bx + 5, by + (bh - 8) / 2, active ? 0xFFFFFFFF : 0xFFB0B0B0, true);
            if (m == selected || hover) {
                ctx.drawText(textRenderer, m.name + (active ? "" : " [OFF]"), bx, Math.max(36, by - 11), 0xFFFFD2A0, true);
            }
        }

        int by = height - 31;
        button(ctx, 12, by, 90, "Grade: " + (grid ? "ON" : "OFF"), mx, my);
        button(ctx, 108, by, 112, "Imantar: " + (snap ? "ON" : "OFF"), mx, my);
        button(ctx, 226, by, 112, "Resetar posicoes", mx, my);
        button(ctx, width - 92, by, 80, "Concluir", mx, my);
        ctx.drawText(textRenderer, selected == null ? "Selecione um elemento para mover" :
                "Selecionado: " + selected.name + "  |  arraste para posicionar",
                350, by + 8, 0xFFB8C0CC, false);
    }

    private void button(DrawContext ctx, int x, int y, int w, String label, int mx, int my) {
        boolean h = mx >= x && mx <= x + w && my >= y && my <= y + 22;
        ctx.fill(x, y, x + w, y + 22, h ? 0xCC70401E : 0xAA171C25);
        ctx.drawBorder(x, y, w, 22, h ? 0xFFFFB066 : 0x55777777);
        ctx.drawCenteredTextWithShadow(textRenderer, label, x + w / 2, y + 7, 0xFFFFFFFF);
    }

    private void moveTo(Module m, double mx, double my) {
        int bw = boxW(m), bh = boxH(m);
        double px = mx - grabX, py = my - grabY;
        if (snap) {
            if (Math.abs(px) < 12) px = 0;
            if (Math.abs(py) < 12) py = 0;
            if (Math.abs((width - bw) - px) < 12) px = width - bw;
            if (Math.abs((height - bh) - py) < 12) py = height - bh;
            px = Math.round(px / 10.0) * 10;
            py = Math.round(py / 10.0) * 10;
        }
        double nx = Math.max(0, Math.min(100, px / Math.max(1.0, width - bw) * 100.0));
        double ny = Math.max(0, Math.min(100, py / Math.max(1.0, height - bh) * 100.0));
        m.get("x").set(nx);
        m.get("y").set(ny);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int by = height - 31;
        if (my >= by && my <= by + 22) {
            if (mx >= 12 && mx <= 102) { grid = !grid; return true; }
            if (mx >= 108 && mx <= 220) { snap = !snap; return true; }
            if (mx >= 226 && mx <= 338) {
                for (Module m : hud) { m.get("x").set(m.get("x").def); m.get("y").set(m.get("y").def); }
                Config.save(); return true;
            }
            if (mx >= width - 92) { close(); return true; }
        }
        for (int i = hud.size() - 1; i >= 0; i--) {
            Module m = hud.get(i);
            int bx=x(m), by0=y(m), bw=boxW(m), bh=boxH(m);
            if (mx >= bx && mx <= bx+bw && my >= by0 && my <= by0+bh) {
                selected = m;
                if (button == 1) { m.enabled = !m.enabled; Config.save(); return true; }
                dragging = m; grabX = mx - bx; grabY = my - by0;
                return true;
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging != null) { moveTo(dragging, mx, my); return true; }
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null; Config.save(); return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) { close(); return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() { client.setScreen(parent); }
    @Override
    public void removed() { Config.save(); }
    @Override
    public boolean shouldPause() { return false; }
}
