package com.flvisual.gui;

import com.flvisual.FLVisual;
import com.flvisual.config.ConfigManager;
import com.flvisual.modules.InterfaceModule;
import com.flvisual.modules.Module;
import com.flvisual.modules.ModuleManager;
import com.flvisual.rendering.ColorUtil;
import com.flvisual.settings.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Меню FL Visual: категории → модули → настройки, с встроенным цветовым пикером. */
public class FLScreen extends Screen {
    private static final int W = 620, H = 350;
    private static final int BG = 0xF0101018, PANEL = 0xFF171722, PANEL2 = 0xFF1E1E2C, TEXT = 0xFFEDEDF5, DIM = 0xFF8A8AA3;

    private interface Press { void on(double mx, double my, int button); }
    private interface Drag { void on(double mx, double my); }
    private static final class Region {
        final int x, y, w, h; final Press press; final Drag drag;
        Region(int x, int y, int w, int h, Press p, Drag d) { this.x = x; this.y = y; this.w = w; this.h = h; this.press = p; this.drag = d; }
        boolean hit(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    private final List<Region> regions = new ArrayList<>();
    private Region active;
    private Module.Category category = Module.Category.VISUAL;
    private Module selected;
    private int scroll;
    private int maxScroll;
    private long openTime;

    // цветовой пикер
    private ColorSetting picker;
    private float ph, ps, pv;
    private boolean hexFocus;
    private String hexText = "";

    public FLScreen() {
        super(Text.literal(FLVisual.NAME));
    }

    @Override
    protected void init() {
        openTime = Util.getMeasuringTimeMs();
        if (selected == null) {
            List<Module> l = ModuleManager.byCategory(category);
            if (!l.isEmpty()) selected = l.get(0);
        }
    }

    @Override public boolean shouldPause() { return false; }    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) { }

    @Override
    public void removed() { ConfigManager.save(); }

    private int accent() {
        InterfaceModule i = ModuleManager.get(InterfaceModule.class);
        return i == null ? 0xFF8A5CFF : i.accent.argb();
    }

    // ------------------------------------------------------------------ drawing helpers
    private static void rr(DrawContext c, int x, int y, int w, int h, int r, int col) {
        r = Math.min(r, Math.min(w, h) / 2);
        c.fill(x + r, y, x + w - r, y + h, col);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = r - (int) Math.round(Math.sqrt(Math.max(0, r * r - dy * dy)));
            c.fill(x + inset, y + i, x + r, y + i + 1, col);
            c.fill(x + w - r, y + i, x + w - inset, y + i + 1, col);
            c.fill(x + inset, y + h - i - 1, x + r, y + h - i, col);
            c.fill(x + w - r, y + h - i - 1, x + w - inset, y + h - i, col);
        }
    }

    private void text(DrawContext c, String s, int x, int y, int col) { c.drawText(textRenderer, s, x, y, col, false); }

    private void region(int x, int y, int w, int h, Press p, Drag d) { regions.add(new Region(x, y, w, h, p, d)); }

    private void sw(DrawContext c, int x, int y, boolean on, int acc) {
        rr(c, x, y, 24, 12, 6, on ? acc : 0xFF34344A);
        rr(c, on ? x + 13 : x + 1, y + 1, 10, 10, 5, 0xFFFFFFFF);
    }

    private void slider(DrawContext c, int x, int y, int w, float t, int acc, java.util.function.Consumer<Float> set) {
        t = Math.max(0, Math.min(1, t));
        rr(c, x, y + 3, w, 4, 2, 0xFF34344A);
        rr(c, x, y + 3, Math.max(4, (int) (w * t)), 4, 2, acc);
        rr(c, x + (int) ((w - 8) * t), y, 8, 10, 4, 0xFFFFFFFF);
        Press p = (mx, my, b) -> set.accept((float) ((mx - x) / w));
        region(x - 2, y - 3, w + 4, 16, p, (mx, my) -> set.accept((float) ((mx - x) / w)));
    }

    private static String fmt(float v, float step) {
        return step >= 1f ? Integer.toString(Math.round(v)) : String.format(Locale.ROOT, "%.2f", v);
    }

    // ------------------------------------------------------------------ render
    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        regions.clear();
        InterfaceModule im = ModuleManager.get(InterfaceModule.class);
        int acc = accent();
        float t = Math.min(1f, (Util.getMeasuringTimeMs() - openTime) / 200f);
        float e = 1f - (1f - t) * (1f - t);

        ctx.fill(0, 0, width, height, ColorUtil.argb((int) (255 * (im == null ? 0.45f : im.dim.f()) * e), 0, 0, 0));

        int x0 = (width - W) / 2, y0 = (height - H) / 2 + (int) ((1f - e) * 14);
        rr(ctx, x0, y0, W, H, 10, BG);

        // --- боковая панель
        rr(ctx, x0 + 8, y0 + 8, 128, H - 16, 8, PANEL);
        text(ctx, "FL", x0 + 20, y0 + 20, acc);
        text(ctx, "Visual", x0 + 34, y0 + 20, TEXT);
        ctx.fill(x0 + 20, y0 + 36, x0 + 124, y0 + 37, 0xFF2A2A3C);
        int cy = y0 + 46;
        for (Module.Category c : Module.Category.values()) {
            final Module.Category cc = c;
            boolean sel = c == category;
            rr(ctx, x0 + 16, cy, 112, 24, 6, sel ? ColorUtil.withAlpha(acc, 70) : PANEL2);
            if (sel) rr(ctx, x0 + 16, cy + 5, 3, 14, 1, acc);
            text(ctx, c.title, x0 + 28, cy + 8, sel ? TEXT : DIM);
            region(x0 + 16, cy, 112, 24, (mx, my, b) -> {
                category = cc; scroll = 0; picker = null;
                List<Module> l = ModuleManager.byCategory(cc);
                selected = l.isEmpty() ? null : l.get(0);
            }, null);
            cy += 30;
        }
        text(ctx, "Right Shift — закрыть", x0 + 16, y0 + H - 26, DIM);

        // --- список модулей
        int mx0 = x0 + 144, mw = 170;
        rr(ctx, mx0, y0 + 8, mw, H - 16, 8, PANEL);
        int my = y0 + 18;
        for (Module m : ModuleManager.byCategory(category)) {
            final Module mm = m;
            boolean sel = m == selected;
            rr(ctx, mx0 + 8, my, mw - 16, 30, 6, sel ? 0xFF2A2A40 : PANEL2);
            if (m.isEnabled() && !m.alwaysOn) ctx.fill(mx0 + 8, my + 8, mx0 + 10, my + 22, acc);
            text(ctx, m.name, mx0 + 16, my + 6, TEXT);
            String d = m.description.length() > 24 ? m.description.substring(0, 23) + "…" : m.description;
            text(ctx, d, mx0 + 16, my + 18, DIM);
            region(mx0 + 8, my, mw - 16, 30, (a, b, btn) -> { selected = mm; scroll = 0; picker = null; }, null);
            if (!m.alwaysOn) {
                sw(ctx, mx0 + mw - 40, my + 9, m.isEnabled(), acc);
                region(mx0 + mw - 42, my + 5, 30, 20, (a, b, btn) -> { mm.toggle(); ConfigManager.save(); }, null);
            }
            my += 36;
        }

        // --- панель настроек
        int sx = mx0 + mw + 8, sw = x0 + W - 8 - sx, sTop = y0 + 8, sH = H - 16;
        rr(ctx, sx, sTop, sw, sH, 8, PANEL);
        if (selected != null) renderSettings(ctx, selected, sx, sTop, sw, sH, acc);

        if (picker != null) renderPicker(ctx, sx, sTop, sw, sH, acc);

        super.render(ctx, mouseX, mouseY, delta);
    }

    private void renderSettings(DrawContext ctx, Module m, int sx, int sTop, int sw, int sH, int acc) {
        text(ctx, m.name, sx + 14, sTop + 12, TEXT);
        text(ctx, m.description, sx + 14, sTop + 24, DIM);
        ctx.fill(sx + 12, sTop + 38, sx + sw - 12, sTop + 39, 0xFF2A2A3C);

        int clipTop = sTop + 42, clipBot = sTop + sH - 6;
        ctx.enableScissor(sx, clipTop, sx + sw, clipBot);
        int y = clipTop - scroll;
        int total = 0;
        int inner = sw - 28;
        for (Setting<?> s : m.settings) {
            final Setting<?> st = s;
            int rowH;
            if (s instanceof FloatSetting f) {
                rowH = 32;
                text(ctx, f.name, sx + 14, y + 2, TEXT);
                String v = fmt(f.f(), f.step);
                text(ctx, v, sx + sw - 14 - textRenderer.getWidth(v), y + 2, DIM);
                if (y + 14 > clipTop - 12 && y < clipBot) {
                    slider(ctx, sx + 14, y + 16, inner, (f.f() - f.min) / (f.max - f.min), acc, k -> f.set(f.min + k * (f.max - f.min)));
                } else slider0(ctx, sx + 14, y + 16, inner, (f.f() - f.min) / (f.max - f.min), acc);
            } else if (s instanceof BoolSetting b) {
                rowH = 24;
                rr(ctx, sx + 12, y, sw - 24, 20, 5, PANEL2);
                text(ctx, b.name, sx + 20, y + 6, TEXT);
                sw(ctx, sx + sw - 42, y + 4, b.get(), acc);
                if (y > clipTop - 20 && y < clipBot) region(sx + 12, y, sw - 24, 20, (a, c, btn) -> b.toggle(), null);
            } else if (s instanceof ModeSetting md) {
                rowH = 24;
                rr(ctx, sx + 12, y, sw - 24, 20, 5, PANEL2);
                text(ctx, md.name, sx + 20, y + 6, TEXT);
                String v = "‹ " + md.get() + " ›";
                text(ctx, v, sx + sw - 20 - textRenderer.getWidth(v), y + 6, acc);
                if (y > clipTop - 20 && y < clipBot) region(sx + 12, y, sw - 24, 20, (a, c, btn) -> md.cycle(), null);
            } else if (s instanceof ColorSetting cs) {
                rowH = 24;
                rr(ctx, sx + 12, y, sw - 24, 20, 5, PANEL2);
                text(ctx, cs.name, sx + 20, y + 6, TEXT);
                rr(ctx, sx + sw - 54, y + 3, 34, 14, 4, 0xFFFFFFFF);
                rr(ctx, sx + sw - 53, y + 4, 32, 12, 3, 0xFF0D0D14);
                rr(ctx, sx + sw - 53, y + 4, 32, 12, 3, cs.argb());
                if (y > clipTop - 20 && y < clipBot) region(sx + 12, y, sw - 24, 20, (a, c, btn) -> openPicker(cs), null);
            } else rowH = 0;
            y += rowH + 4;
            total += rowH + 4;
        }
        // кнопка сброса модуля
        rr(ctx, sx + 12, y + 4, sw - 24, 20, 5, 0xFF2A2A3C);
        String rs = "Сбросить настройки";
        text(ctx, rs, sx + (sw - textRenderer.getWidth(rs)) / 2, y + 10, DIM);
        if (y + 4 > clipTop - 20 && y + 4 < clipBot) region(sx + 12, y + 4, sw - 24, 20, (a, c, btn) -> {
            for (Setting<?> q : m.settings) q.reset();
            ConfigManager.save();
        }, null);
        total += 28;
        ctx.disableScissor();
        maxScroll = Math.max(0, total - (clipBot - clipTop));
        scroll = Math.max(0, Math.min(maxScroll, scroll));
    }

    /** Слайдер без области клика (когда строка вне видимой зоны). */
    private void slider0(DrawContext c, int x, int y, int w, float t, int acc) {
        t = Math.max(0, Math.min(1, t));
        rr(c, x, y + 3, w, 4, 2, 0xFF34344A);
        rr(c, x, y + 3, Math.max(4, (int) (w * t)), 4, 2, acc);
        rr(c, x + (int) ((w - 8) * t), y, 8, 10, 4, 0xFFFFFFFF);
    }

    // ------------------------------------------------------------------ color picker
    private void openPicker(ColorSetting cs) {
        picker = cs;
        syncHsv();
        hexFocus = false;
        hexText = hex(cs.argb());
    }

    private void syncHsv() {
        float[] hsv = ColorUtil.rgbToHsv(picker.argb());
        ph = hsv[0]; ps = hsv[1]; pv = hsv[2];
    }

    private static String hex(int argb) {
        return String.format(Locale.ROOT, "%06X", argb & 0xFFFFFF);
    }

    private void applyHsv() {
        int a = picker.hasAlpha ? ColorUtil.a(picker.argb()) : 255;
        picker.set(ColorUtil.hsvToRgb(ph, ps, pv, a));
        if (!hexFocus) hexText = hex(picker.argb());
    }

    private void setRgb(int r, int g, int b) {
        int a = picker.hasAlpha ? ColorUtil.a(picker.argb()) : 255;
        picker.set(ColorUtil.argb(a, r, g, b));
        syncHsv();
        if (!hexFocus) hexText = hex(picker.argb());
    }

    private void renderPicker(DrawContext ctx, int sx, int sTop, int sw, int sH, int acc) {
        // клик вне пикера закрывает его
        region(0, 0, width, height, (a, b, btn) -> { picker = null; hexFocus = false; ConfigManager.save(); }, null);

        int px = sx + 6, py = sTop + 6, pw = sw - 12, ph0 = sH - 12;
        rr(ctx, px, py, pw, ph0, 8, 0xFF11111A);
        rr(ctx, px + 1, py + 1, pw - 2, ph0 - 2, 8, PANEL2);
        region(px, py, pw, ph0, (a, b, btn) -> { if (hexFocus) { hexFocus = false; } }, null);

        text(ctx, picker.name, px + 12, py + 10, TEXT);
        text(ctx, "×", px + pw - 18, py + 9, DIM);
        region(px + pw - 24, py + 4, 20, 18, (a, b, btn) -> { picker = null; ConfigManager.save(); }, null);

        // --- квадрат насыщенность/яркость
        int sqx = px + 12, sqy = py + 30, sqw = 136, sqh = 110;
        for (int i = 0; i < sqw; i += 2) {
            float s = i / (float) (sqw - 1);
            ctx.fillGradient(sqx + i, sqy, sqx + i + 2, sqy + sqh,
                    0xFF000000 | (ColorUtil.hsvToRgb(ph, s, 1f, 255) & 0xFFFFFF), 0xFF000000);
        }
        int kx = sqx + (int) (ps * (sqw - 1)), ky = sqy + (int) ((1 - pv) * (sqh - 1));
        rr(ctx, kx - 4, ky - 4, 8, 8, 4, 0xFFFFFFFF);
        rr(ctx, kx - 3, ky - 3, 6, 6, 3, 0xFF000000 | (picker.argb() & 0xFFFFFF));
        Drag sqDrag = (mx, my) -> {
            ps = (float) Math.max(0, Math.min(1, (mx - sqx) / (sqw - 1)));
            pv = 1f - (float) Math.max(0, Math.min(1, (my - sqy) / (sqh - 1)));
            applyHsv();
        };
        region(sqx, sqy, sqw, sqh, (mx, my, b) -> sqDrag.on(mx, my), sqDrag);

        // --- полоса оттенка
        int hx = sqx + sqw + 10, hw = 14;
        for (int i = 0; i < 6; i++) {
            int y1 = sqy + i * sqh / 6, y2 = sqy + (i + 1) * sqh / 6;
            ctx.fillGradient(hx, y1, hx + hw, y2,
                    0xFF000000 | (ColorUtil.hsvToRgb(i / 6f, 1, 1, 255) & 0xFFFFFF),
                    0xFF000000 | (ColorUtil.hsvToRgb((i + 1) / 6f, 1, 1, 255) & 0xFFFFFF));
        }
        int hy = sqy + (int) (ph * (sqh - 1));
        ctx.fill(hx - 2, hy - 1, hx + hw + 2, hy + 2, 0xFFFFFFFF);
        Drag hDrag = (mx, my) -> { ph = (float) Math.max(0, Math.min(0.9999, (my - sqy) / (sqh - 1))); applyHsv(); };
        region(hx - 2, sqy, hw + 4, sqh, (mx, my, b) -> hDrag.on(mx, my), hDrag);

        // --- полоса прозрачности
        int ax = hx + hw + 8;
        if (picker.hasAlpha) {
            int rgb = picker.argb() & 0xFFFFFF;
            ctx.fill(ax, sqy, ax + hw, sqy + sqh, 0xFF2B2B3A);
            ctx.fillGradient(ax, sqy, ax + hw, sqy + sqh, 0xFF000000 | rgb, rgb);
            int ay = sqy + (int) ((1 - ColorUtil.a(picker.argb()) / 255f) * (sqh - 1));
            ctx.fill(ax - 2, ay - 1, ax + hw + 2, ay + 2, 0xFFFFFFFF);
            Drag aDrag = (mx, my) -> {
                float k = 1f - (float) Math.max(0, Math.min(1, (my - sqy) / (sqh - 1)));
                picker.set(ColorUtil.withAlpha(picker.argb(), Math.round(k * 255)));
            };
            region(ax - 2, sqy, hw + 4, sqh, (mx, my, b) -> aDrag.on(mx, my), aDrag);
        }

        // --- превью, HEX, сброс
        int prx = ax + (picker.hasAlpha ? hw + 12 : 0);
        int prw = px + pw - 12 - prx;
        if (prw > 20) {
            rr(ctx, prx, sqy, prw, 28, 5, 0xFF0D0D14);
            rr(ctx, prx + 1, sqy + 1, prw - 2, 26, 4, picker.argb());
        }

        int fy = sqy + sqh + 12;
        text(ctx, "HEX", px + 12, fy + 6, DIM);
        rr(ctx, px + 38, fy, 78, 20, 5, hexFocus ? 0xFF2F2F48 : 0xFF11111A);
        String shown = "#" + hexText + (hexFocus && (Util.getMeasuringTimeMs() / 400) % 2 == 0 ? "|" : "");
        text(ctx, shown, px + 44, fy + 6, TEXT);
        region(px + 38, fy, 78, 20, (a, b, btn) -> { hexFocus = true; hexText = hex(picker.argb()); }, null);

        rr(ctx, px + 126, fy, 74, 20, 5, 0xFF2A2A3C);
        text(ctx, "По умолч.", px + 134, fy + 6, TEXT);
        region(px + 126, fy, 74, 20, (a, b, btn) -> {
            picker.reset(); syncHsv(); hexFocus = false; hexText = hex(picker.argb()); ConfigManager.save();
        }, null);

        // --- RGB-слайдеры
        String[] ch = {"R", "G", "B"};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            int ry = fy + 30 + i * 18;
            int val = idx == 0 ? ColorUtil.r(picker.argb()) : idx == 1 ? ColorUtil.g(picker.argb()) : ColorUtil.b(picker.argb());
            int col = idx == 0 ? 0xFFFF5566 : idx == 1 ? 0xFF55E07A : 0xFF5C8AFF;
            text(ctx, ch[i], px + 12, ry + 1, DIM);
            int w = pw - 90;
            slider(ctx, px + 26, ry, w, val / 255f, col, k -> {
                int v = Math.round(Math.max(0, Math.min(1, k)) * 255);
                int r = ColorUtil.r(picker.argb()), g = ColorUtil.g(picker.argb()), b = ColorUtil.b(picker.argb());
                if (idx == 0) r = v; else if (idx == 1) g = v; else b = v;
                setRgb(r, g, b);
            });
            text(ctx, Integer.toString(val), px + 26 + w + 10, ry + 1, TEXT);
        }
        if (picker.hasAlpha) {
            text(ctx, "A: " + Math.round(ColorUtil.a(picker.argb()) / 255f * 100) + "%", px + 210, fy + 6, DIM);
        }
    }

    // ------------------------------------------------------------------ input
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int i = regions.size() - 1; i >= 0; i--) {
            Region r = regions.get(i);
            if (r.hit(mx, my)) {
                active = r;
                if (r.press != null) r.press.on(mx, my, button);
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (active != null && active.drag != null) { active.drag.on(mx, my); return true; }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (active != null) { active = null; ConfigManager.save(); }
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double h, double v) {
        if (picker == null) { scroll = (int) Math.max(0, Math.min(maxScroll, scroll - v * 16)); return true; }
        return super.mouseScrolled(mx, my, h, v);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (hexFocus && picker != null) {
            if (key == GLFW.GLFW_KEY_BACKSPACE) { if (!hexText.isEmpty()) hexText = hexText.substring(0, hexText.length() - 1); return true; }
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) { commitHex(); return true; }
            if (key == GLFW.GLFW_KEY_ESCAPE) { hexFocus = false; hexText = hex(picker.argb()); return true; }
            return true;
        }
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean charTyped(char chr, int mods) {
        if (hexFocus && picker != null) {
            if (Character.digit(chr, 16) >= 0 && hexText.length() < 6) {
                hexText += Character.toUpperCase(chr);
                if (hexText.length() == 6) commitHex();
            }
            return true;
        }
        return super.charTyped(chr, mods);
    }

    private void commitHex() {
        hexFocus = false;
        try {
            if (hexText.length() == 6) {
                int rgb = Integer.parseInt(hexText, 16);
                setRgb(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255);
            }
        } catch (NumberFormatException ignored) { }
        hexText = hex(picker.argb());
        ConfigManager.save();
    }
}
