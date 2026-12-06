package pl.gogur.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class GogurClient implements ClientModInitializer {
    public static KeyBinding openKey, zoomKey;
    static boolean zooming, fbApplied;
    static int oldFov, autoTicks, autoIdx;

    @Override
    public void onInitializeClient() {
        Config.load();

        KeyBinding.Category cat = KeyBinding.Category.create(Identifier.of("gogurclient", "main"));
        openKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.gogurclient.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, cat));
        zoomKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.gogurclient.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, cat));

        HudElementRegistry.attachElementAfter(VanillaHudElements.MISC_OVERLAYS,
                Identifier.of("gogurclient", "hud"), Hud::render);

        ClientTickEvents.END_CLIENT_TICK.register(GogurClient::tick);

        // przycisk Alt Managera na ekranie glownym
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof TitleScreen) {
                Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("GOGUR Alty / Menu"),
                        b -> client.setScreen(new GogurScreen(screen, 2))).dimensions(4, 4, 110, 20).build());
            }
        });
    }

    static void tick(MinecraftClient mc) {
        while (openKey.wasPressed()) mc.setScreen(new GogurScreen(null, 0));

        // ZOOM
        var fov = mc.options.getFov();
        boolean z = zoomKey.isPressed() && Config.on("Zoom") && mc.currentScreen == null;
        if (z && !zooming) { oldFov = fov.getValue(); fov.setValue(30); zooming = true; }
        else if (!z && zooming) { fov.setValue(oldFov); zooming = false; }

        var p = mc.player;
        if (p == null) return;

        Hud.tick(mc);

        // TOGGLE SPRINT
        if (Config.on("ToggleSprint") && mc.options.forwardKey.isPressed() && !p.isSneaking()
                && !p.horizontalCollision && p.getHungerManager().getFoodLevel() > 6) {
            p.setSprinting(true);
        }

        // FULLBRIGHT (efekt night vision tylko po stronie klienta)
        if (Config.on("Fullbright")) {
            if (!p.hasStatusEffect(StatusEffects.NIGHT_VISION))
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 1000, 0, false, false, false));
            fbApplied = true;
        } else if (fbApplied) {
            p.removeStatusEffect(StatusEffects.NIGHT_VISION);
            fbApplied = false;
        }

        // AUTO MESSAGE
        if (Config.I.autoEnabled && p.networkHandler != null) {
            if (++autoTicks >= Math.max(3, Config.I.autoIntervalSec) * 20) {
                autoTicks = 0;
                List<String> ms = new ArrayList<>();
                for (String s : Config.I.autoMessages) if (s != null && !s.isBlank()) ms.add(s.trim());
                if (!ms.isEmpty()) {
                    String m = ms.get(autoIdx++ % ms.size());
                    if (m.startsWith("/")) p.networkHandler.sendChatCommand(m.substring(1));
                    else p.networkHandler.sendChatMessage(m);
                }
            }
        } else autoTicks = 0;
    }
}
