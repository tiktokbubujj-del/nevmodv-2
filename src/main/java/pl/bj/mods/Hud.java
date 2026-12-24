package pl.bj.mods;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class Hud extends Screen {
    private static final int W = 240, H = 176;
    private static final int INK = 0xFF2B3A55, PINK = 0xFFFFB3D9;
    // litery B J M o d s
    private static final String[][] LOGO = {
        {"1110","1001","1001","1110","1001","1001","1110"},
        {"0111","0010","0010","0010","0010","1010","0100"},
        {"00","00","00","00","00","00","00"},
        {"10001","11011","10101","10101","10001","10001","10001"},
        {"0000","0000","0110","1001","1001","1001","0110"},
        {"0001","0001","0111","1001","1001","1001","0111"},
        {"0000","0000","0111","1000","0110","0001","1110"}
    };

    public Hud() { super(Text.literal("BJ Mods")); }

    @Override
    protected void init() {
        int x = (width - W) / 2 + 16, y = (height - H) / 2 + 48;
        addDrawableChild(new Slider(x, y, BjMods.blur / 0.9,
                v -> BjMods.blur = (float) (v * 0.9),
                v -> "Motion blur: " + Math.round(v * 100) + "%"));
        addDrawableChild(new Slider(x, y + 40, BjMods.distance / 128.0,
                v -> { BjMods.distance = (int) Math.round(v * 128); BjMods.culling = BjMods.distance > 0; },
                v -> v * 128 < 0.5 ? "Optymalizacja: wył." : "Optymalizacja: " + Math.round(v * 128) + " kratek"));
        addDrawableChild(new Slider(x, y + 80, BjMods.saturation / 2.0,
                v -> BjMods.saturation = (float) (v * 2),
                v -> "Nasycenie kolorów: " + Math.round(v * 200) + "%"));
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        int x = (width - W) / 2, y = (height - H) / 2;
        round(ctx, x + 3, y + 4, W, H, 14, 0x50000000);    // cień
        round(ctx, x - 2, y - 2, W + 4, H + 4, 16, 0xFFFFFFFF);
        round(ctx, x, y, W, H, 14, 0xFFBDE6FF);
        logo(ctx, x + 12, y + 9);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (BjMods.menuKey.matchesKey(key, scan)) { close(); return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void removed() { BjMods.save(); }

    @Override
    public boolean shouldPause() { return false; }

    // graffiti: pochylone litery, gruby obrys, połysk i zacieki
    private void logo(DrawContext ctx, int x, int y) {
        ctx.getMatrices().push();
        ctx.getMatrices().translate(x, y, 0);
        ctx.getMatrices().scale(0.5f, 0.5f, 1f);
        for (int pass = 0; pass < 3; pass++) {
            int cx = 4;
            for (int i = 0; i < LOGO.length; i++) {
                int tilt = i % 2 == 0 ? 0 : 3;
                for (int r = 0; r < 7; r++) {
                    for (int c = 0; c < LOGO[i][r].length(); c++) {
                        if (LOGO[i][r].charAt(c) != '1') continue;
                        int px = cx + c * 6 + (6 - r) * 2, py = 4 + tilt + r * 6;
                        int drip = r == 6 && c == 1 ? 9 : 0;
                        if (pass == 0) round(ctx, px - 3, py - 3, 15, 15 + drip, 6, INK);
                        else if (pass == 1) {
                            round(ctx, px - 1, py - 1, 11, 11, 4, PINK);
                            if (drip > 0) round(ctx, px + 2, py + 5, 5, 5 + drip, 2, PINK);
                        } else if (r < 3) round(ctx, px + 1, py + 1, 4, 2, 1, 0xE0FFFFFF);
                    }
                }
                cx += LOGO[i][0].length() * 6 + 8;
            }
        }
        ctx.getMatrices().pop();
    }

    static void round(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        for (int row = 0; row < h; row++) {
            double d = row < r ? r - row - 0.5 : row >= h - r ? row - (h - r) + 0.5 : 0;
            int inset = (int) Math.round(r - Math.sqrt(Math.max(0, r * r - d * d)));
            ctx.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
        }
    }

    private class Slider extends SliderWidget {
        private final DoubleConsumer apply;
        private final DoubleFunction<String> label;

        Slider(int x, int y, double start, DoubleConsumer apply, DoubleFunction<String> label) {
            super(x, y, W - 32, 30, Text.empty(), Math.max(0, Math.min(1, start)));
            this.apply = apply;
            this.label = label;
            updateMessage();
        }

        @Override protected void updateMessage() { setMessage(Text.literal(label.apply(value))); }
        @Override protected void applyValue() { apply.accept(value); }

        @Override
        public void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
            int x = getX(), y = getY(), w = getWidth();
            ctx.drawText(textRenderer, getMessage(), x, y + 3, INK, false);
            round(ctx, x, y + 18, w, 8, 4, 0xFFFFFFFF);
            int knob = x + (int) (value * (w - 14));
            round(ctx, x, y + 18, knob - x + 8, 8, 4, 0xFFFF9FCF);
            round(ctx, knob, y + 15, 14, 14, 7, INK);
            round(ctx, knob + 2, y + 17, 10, 10, 5, isHovered() ? 0xFFFFD6EB : PINK);
        }
    }
}
