package pl.gogur.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.text.Text;

import java.util.Random;

public class GogurScreen extends Screen {
    static final int[] SCALES = {70, 85, 100, 120, 140};
    static final int[] INTERVALS = {5, 10, 15, 30, 60, 120, 300};
    final Screen parent;
    int tab;
    TextFieldWidget altField;

    public GogurScreen(Screen parent, int tab) {
        super(Text.literal("GOGURCLIENT"));
        this.parent = parent;
        this.tab = tab;
    }

    @Override public boolean shouldPause() { return false; }

    @Override public void close() { MinecraftClient.getInstance().setScreen(parent); }

    @Override
    protected void init() {
        int cx = width / 2, top = height / 2 - 110;
        String[] tabs = {"Moduly", "Auto Message", "Alty", "Optymalizacja"};
        for (int i = 0; i < 4; i++) {
            final int t = i;
            addDrawableChild(ButtonWidget.builder(Text.literal((tab == i ? "> " : "") + tabs[i]),
                    b -> { tab = t; clearAndInit(); }).dimensions(cx - 172 + i * 87, top, 83, 20).build());
        }
        switch (tab) {
            case 0 -> modulesTab(cx, top);
            case 1 -> autoTab(cx, top);
            case 2 -> altsTab(cx, top);
            default -> optTab(cx, top);
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Zamknij"), b -> close())
                .dimensions(cx - 40, top + 212, 80, 20).build());
    }

    static Text modLabel(String m) { return Text.literal(m + ": " + (Config.on(m) ? "ON" : "OFF")); }

    void modulesTab(int cx, int top) {
        int i = 0;
        for (String m : Config.MODS) {
            int x = (i % 2 == 0) ? cx - 125 : cx + 5, y = top + 30 + (i / 2) * 22;
            addDrawableChild(ButtonWidget.builder(modLabel(m), b -> {
                Config.I.modules.put(m, !Config.on(m));
                b.setMessage(modLabel(m));
                Config.save();
            }).dimensions(x, y, 120, 20).build());
            i++;
        }
        int y = top + 30 + 7 * 22;
        addDrawableChild(ButtonWidget.builder(Text.literal("Skala HUD: " + Config.I.hudScale + "%"), b -> {
            int idx = 0;
            for (int k = 0; k < SCALES.length; k++) if (SCALES[k] == Config.I.hudScale) idx = k;
            Config.I.hudScale = SCALES[(idx + 1) % SCALES.length];
            b.setMessage(Text.literal("Skala HUD: " + Config.I.hudScale + "%"));
            Config.save();
        }).dimensions(cx - 125, y, 120, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Kolor: " + Config.ACCENT_NAMES[Math.floorMod(Config.I.accent, Config.ACCENTS.length)]), b -> {
            Config.I.accent = (Config.I.accent + 1) % Config.ACCENTS.length;
            b.setMessage(Text.literal("Kolor: " + Config.ACCENT_NAMES[Config.I.accent]));
            Config.save();
        }).dimensions(cx + 5, y, 120, 20).build());
    }

    void autoTab(int cx, int top) {
        addDrawableChild(ButtonWidget.builder(Text.literal("Auto Message: " + (Config.I.autoEnabled ? "ON" : "OFF")), b -> {
            Config.I.autoEnabled = !Config.I.autoEnabled;
            b.setMessage(Text.literal("Auto Message: " + (Config.I.autoEnabled ? "ON" : "OFF")));
            Config.save();
        }).dimensions(cx - 125, top + 30, 250, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Odstep: " + Config.I.autoIntervalSec + " s"), b -> {
            int idx = 0;
            for (int k = 0; k < INTERVALS.length; k++) if (INTERVALS[k] == Config.I.autoIntervalSec) idx = k;
            Config.I.autoIntervalSec = INTERVALS[(idx + 1) % INTERVALS.length];
            b.setMessage(Text.literal("Odstep: " + Config.I.autoIntervalSec + " s"));
            Config.save();
        }).dimensions(cx - 125, top + 54, 250, 20).build());
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            TextFieldWidget f = new TextFieldWidget(textRenderer, cx - 125, top + 84 + i * 26, 250, 20, Text.literal("msg"));
            f.setMaxLength(256);
            f.setPlaceholder(Text.literal("Wiadomosc " + (i + 1) + " (zaczynaj od / dla komendy)"));
            f.setText(Config.I.autoMessages.get(i));
            f.setChangedListener(s -> { Config.I.autoMessages.set(idx, s); Config.save(); });
            addDrawableChild(f);
        }
    }

    void altsTab(int cx, int top) {
        altField = new TextFieldWidget(textRenderer, cx - 125, top + 30, 150, 20, Text.literal("nick"));
        altField.setMaxLength(16);
        altField.setPlaceholder(Text.literal("nick (3-16 znakow)"));
        addDrawableChild(altField);
        addDrawableChild(ButtonWidget.builder(Text.literal("Dodaj i uzyj"), b -> {
            String n = altField.getText().trim();
            if (Alts.valid(n)) {
                if (!Config.I.alts.contains(n)) Config.I.alts.add(n);
                Alts.use(n);
                Config.save();
                clearAndInit();
            }
        }).dimensions(cx + 30, top + 30, 95, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Losowy alt"), b -> {
            String n = "Gogur" + (1000 + new Random().nextInt(9000));
            Config.I.alts.add(n);
            Alts.use(n);
            Config.save();
            clearAndInit();
        }).dimensions(cx - 125, top + 54, 120, 20).build());
        for (int i = 0; i < Math.min(6, Config.I.alts.size()); i++) {
            final String n = Config.I.alts.get(i);
            int y = top + 90 + i * 22;
            addDrawableChild(ButtonWidget.builder(Text.literal(n), b -> { Alts.use(n); clearAndInit(); })
                    .dimensions(cx - 125, y, 200, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Usun"), b -> {
                Config.I.alts.remove(n); Config.save(); clearAndInit();
            }).dimensions(cx + 80, y, 45, 20).build());
        }
    }

    void optTab(int cx, int top) {
        addDrawableChild(ButtonWidget.builder(Text.literal("TRYB FPS - zastosuj ustawienia"), b -> {
            var o = MinecraftClient.getInstance().options;
            o.getParticles().setValue(ParticlesMode.MINIMAL);
            o.getEntityShadows().setValue(false);
            o.getViewDistance().setValue(8);
            o.getSimulationDistance().setValue(8);
            o.getEnableVsync().setValue(false);
            o.getBobView().setValue(false);
            o.getGraphicsMode().setValue(GraphicsMode.FAST);
            o.write();
            b.setMessage(Text.literal("Zastosowano!"));
        }).dimensions(cx - 125, top + 30, 250, 20).build());
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        super.renderBackground(ctx, mx, my, delta);
        int cx = width / 2, top = height / 2 - 110;
        ctx.fill(cx - 180, top - 18, cx + 180, top + 238, 0xE0101018);
        ctx.fill(cx - 180, top - 18, cx + 180, top - 16, Config.accentColor());
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        int cx = width / 2, top = height / 2 - 110;
        ctx.drawCenteredTextWithShadow(textRenderer, "GOGURCLIENT 1.0 | 1.21.11", cx, top - 12, Config.accentColor());
        switch (tab) {
            case 1 -> ctx.drawCenteredTextWithShadow(textRenderer,
                    "Uwaga: spam na serwerach konczy sie banem. Wiadomosci ida po kolei.", cx, top + 190, 0xFFFFAA00);
            case 2 -> {
                ctx.drawTextWithShadow(textRenderer, "Aktualne konto: " + Alts.current(), cx - 125, top + 78, 0xFFFFFFFF);
                if (Config.I.alts.isEmpty())
                    ctx.drawTextWithShadow(textRenderer, "Alty offline - tylko serwery non-premium", cx - 125, top + 94, 0xFFAAAAAA);
            }
            case 3 -> {
                String[] info = {
                        "Tryb FPS: minimalne czasteczki, brak cieni, render 8,",
                        "bez vsync, fast graphics, bez bobbingu.",
                        "",
                        "Dla duzo wiekszego FPS wrzuc do mods/:",
                        "Sodium, Lithium, FerriteCore, ImmediatelyFast,",
                        "EntityCulling, Fabric API (kazdy pod 1.21.11)."};
                for (int i = 0; i < info.length; i++)
                    ctx.drawTextWithShadow(textRenderer, info[i], cx - 125, top + 62 + i * 12, 0xFFDDDDDD);
            }
            default -> { }
        }
    }
}
