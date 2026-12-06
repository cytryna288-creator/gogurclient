package pl.gogur.client;

import net.minecraft.client.MinecraftClient;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;

/** Zmiana nicku (offline / non-premium). Dziala na serwerach z online-mode=false. Robione refleksja, zeby nie zalezec od mapowan. */
public class Alts {
    public static boolean valid(String n) { return n != null && n.matches("[A-Za-z0-9_]{3,16}"); }

    public static String current() {
        return MinecraftClient.getInstance().getSession().getUsername();
    }

    public static boolean use(String name) {
        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            Object old = mc.getSession();
            Class<?> sc = old.getClass();
            Constructor<?> best = null;
            for (Constructor<?> k : sc.getDeclaredConstructors())
                if (best == null || k.getParameterCount() > best.getParameterCount()) best = k;
            best.setAccessible(true);
            Class<?>[] pt = best.getParameterTypes();
            Object[] a = new Object[pt.length];
            int strings = 0;
            UUID id = UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
            for (int i = 0; i < pt.length; i++) {
                if (pt[i] == String.class) a[i] = (strings++ == 0) ? name : "0";
                else if (pt[i] == UUID.class) a[i] = id;
                else if (pt[i] == Optional.class) a[i] = Optional.empty();
                else if (pt[i].isEnum()) {
                    Object[] e = pt[i].getEnumConstants();
                    Object pick = e[0];
                    for (Object o : e) if (o.toString().equals("LEGACY")) pick = o;
                    a[i] = pick;
                }
            }
            Object ns = best.newInstance(a);
            for (Field f : MinecraftClient.class.getDeclaredFields()) {
                if (f.getType() == sc) { f.setAccessible(true); f.set(mc, ns); }
            }
            return true;
        } catch (Throwable t) {
            t.printStackTrace();
            return false;
        }
    }
}
