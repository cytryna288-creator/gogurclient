package pl.gogur.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class Config {
    public static final String[] MODS = {"FPS", "CPS", "Ping", "Coords", "Direction", "Zegar", "Totemy", "Mikstury",
            "Keystrokes", "Pancerz", "ToggleSprint", "Fullbright", "Zoom"};
    public static final int[] ACCENTS = {0xFF55FFFF, 0xFFFF5555, 0xFF55FF55, 0xFFFFAA00, 0xFFFF55FF, 0xFFFFFFFF};
    public static final String[] ACCENT_NAMES = {"Cyjan", "Czerwony", "Zielony", "Pomaranczowy", "Rozowy", "Bialy"};

    static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("gogurclient.json");
    public static Config I = new Config();

    public Map<String, Boolean> modules = new LinkedHashMap<>();
    public List<String> alts = new ArrayList<>();
    public List<String> autoMessages = new ArrayList<>();
    public boolean autoEnabled = false;
    public int autoIntervalSec = 30;
    public int hudScale = 100;
    public int accent = 0;

    public static boolean on(String m) { return I.modules.getOrDefault(m, false); }

    public static int accentColor() { return ACCENTS[Math.floorMod(I.accent, ACCENTS.length)]; }

    public static void load() {
        try {
            if (Files.exists(FILE)) I = GSON.fromJson(Files.readString(FILE), Config.class);
        } catch (Exception ignored) { }
        if (I == null) I = new Config();
        for (String m : MODS) I.modules.putIfAbsent(m, !m.equals("Fullbright"));
        while (I.autoMessages.size() < 4) I.autoMessages.add("");
        save();
    }

    public static void save() {
        try { Files.writeString(FILE, GSON.toJson(I)); } catch (Exception ignored) { }
    }
}
