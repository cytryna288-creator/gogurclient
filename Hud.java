package pl.gogur.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Hud {
    static final List<Long> LEFT = new ArrayList<>(), RIGHT = new ArrayList<>();
    static boolean lastL, lastR;
    static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    /** CPS liczone z naciskniec przyciskow (max 20/s - tick). */
    public static void tick(MinecraftClient mc) {
        boolean l = mc.options.attackKey.isPressed(), r = mc.options.useKey.isPressed();
        long n = System.currentTimeMillis();
        if (l && !lastL) LEFT.add(n);
        if (r && !lastR) RIGHT.add(n);
        lastL = l; lastR = r;
        LEFT.removeIf(t -> n - t > 1000);
        RIGHT.removeIf(t -> n - t > 1000);
    }

    static int count(MinecraftClient mc, net.minecraft.item.Item item) {
        int c = 0;
        var inv = mc.player.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack s = inv.getStack(i);
            if (s.isOf(item)) c += s.getCount();
        }
        return c;
    }

    public static void render(DrawContext ctx, RenderTickCounter tc) {
        MinecraftClient mc = MinecraftClient.getInstance();
        var p = mc.player;
        if (p == null || mc.options.hudHidden) return;
        TextRenderer tr = mc.textRenderer;
        Config c = Config.I;
        int acc = Config.accentColor();

        List<String[]> lines = new ArrayList<>();
        if (Config.on("FPS")) lines.add(new String[]{"FPS", String.valueOf(mc.getCurrentFps())});
        if (Config.on("CPS")) lines.add(new String[]{"CPS", LEFT.size() + " | " + RIGHT.size()});
        if (Config.on("Ping")) {
            int ping = 0;
            if (mc.getNetworkHandler() != null) {
                PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(p.getUuid());
                if (e != null) ping = e.getLatency();
            }
            lines.add(new String[]{"PING", ping + " ms"});
        }
        if (Config.on("Coords"))
            lines.add(new String[]{"XYZ", p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ()});
        if (Config.on("Direction"))
            lines.add(new String[]{"DIR", p.getHorizontalFacing().asString().toUpperCase()});
        if (Config.on("Zegar")) lines.add(new String[]{"CZAS", LocalTime.now().format(TIME)});
        if (Config.on("Totemy")) lines.add(new String[]{"TOTEMY", String.valueOf(count(mc, Items.TOTEM_OF_UNDYING))});
        if (Config.on("Mikstury")) lines.add(new String[]{"POTY", String.valueOf(count(mc, Items.SPLASH_POTION))});

        if (!lines.isEmpty()) {
            float s = c.hudScale / 100f;
            ctx.getMatrices().pushMatrix();
            ctx.getMatrices().scale(s, s);
            int lw = 0, vw = 0;
            for (String[] l : lines) { lw = Math.max(lw, tr.getWidth(l[0])); vw = Math.max(vw, tr.getWidth(l[1])); }
            int x = 6, y = 6, w = lw + vw + 20, h = lines.size() * 11 + 6;
            ctx.fill(x, y, x + w, y + h, 0x99101018);
            ctx.fill(x, y, x + 2, y + h, acc);
            int ty = y + 4;
            for (String[] l : lines) {
                ctx.drawTextWithShadow(tr, l[0], x + 7, ty, acc);
                ctx.drawTextWithShadow(tr, l[1], x + 7 + lw + 6, ty, 0xFFFFFFFF);
                ty += 11;
            }
            ctx.getMatrices().popMatrix();
        }

        int sw = mc.getWindow().getScaledWidth(), sh = mc.getWindow().getScaledHeight();

        if (Config.on("Keystrokes")) {
            int bx = sw - 66, by = sh - 84;
            key(ctx, tr, "W", bx + 20, by, 18, 18, mc.options.forwardKey.isPressed());
            key(ctx, tr, "A", bx, by + 20, 18, 18, mc.options.leftKey.isPressed());
            key(ctx, tr, "S", bx + 20, by + 20, 18, 18, mc.options.backKey.isPressed());
            key(ctx, tr, "D", bx + 40, by + 20, 18, 18, mc.options.rightKey.isPressed());
            key(ctx, tr, "SPACE", bx, by + 40, 58, 12, mc.options.jumpKey.isPressed());
            key(ctx, tr, "L " + LEFT.size(), bx, by + 54, 28, 16, mc.options.attackKey.isPressed());
            key(ctx, tr, "R " + RIGHT.size(), bx + 30, by + 54, 28, 16, mc.options.useKey.isPressed());
        }

        if (Config.on("Pancerz")) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            int ax = sw - 22, ay = sh / 2 - 34;
            for (int i = 0; i < 4; i++) {
                ItemStack st = p.getEquippedStack(slots[i]);
                if (st.isEmpty()) continue;
                ctx.drawItem(st, ax, ay + i * 18);
                ctx.drawStackOverlay(tr, st, ax, ay + i * 18);
            }
        }
    }

    static void key(DrawContext ctx, TextRenderer tr, String t, int x, int y, int w, int h, boolean down) {
        ctx.fill(x, y, x + w, y + h, down ? 0xCCFFFFFF : 0x99101018);
        ctx.drawCenteredTextWithShadow(tr, t, x + w / 2, y + (h - 8) / 2, down ? 0xFF000000 : 0xFFFFFFFF);
    }
}
