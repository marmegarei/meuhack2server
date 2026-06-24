package com.meuhack.server;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

// Estado + config do regen server-side.
//  - whitelist: quem PODE usar o /regen (só o utilizador).
//  - active: quem TEM o regen ligado agora (UUID -> multiplicador 1.0..2.0).
//  - config editável em config/meuhack2server.json (sem rebuild).
public final class RegenServer {

    // Estado por jogador: multiplicador de velocidade + limiar de fome (sliders do cliente).
    public record State(double multiplier, int minFood) {}

    private static final Map<UUID, State> active = new ConcurrentHashMap<>();
    private static final Set<UUID> whitelist = ConcurrentHashMap.newKeySet();

    private static volatile int baseIntervalTicks = 10;  // 1x = 1 HP / 10 ticks (regen rápida do vanilla)
    private static volatile int minFood = 18;            // food-gated, como o vanilla
    private static volatile float exhaustion = 6.0f;     // custo de fome por cura (estilo vanilla)

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    // A whitelist começa vazia: o operador do servidor adiciona os UUIDs autorizados
    // em config/meuhack2server.json (ver writeDefaults) ou via comando in-game.

    private RegenServer() {}

    public static boolean isWhitelisted(UUID u) { return whitelist.contains(u); }
    public static boolean isActive(UUID u)      { return active.containsKey(u); }
    public static double getMultiplier(UUID u)  { State s = active.get(u); return s != null ? s.multiplier() : 1.0; }
    public static int getMinFood(UUID u)        { State s = active.get(u); return s != null ? s.minFood() : minFood; }
    public static void setActive(UUID u, double m, int mf) {
        active.put(u, new State(Math.max(1.0, Math.min(2.0, m)), Math.max(0, Math.min(20, mf))));
    }
    public static void clear(UUID u)            { active.remove(u); }
    public static int baseIntervalTicks()       { return baseIntervalTicks; }
    public static int defaultMinFood()          { return minFood; }
    public static float exhaustion()            { return exhaustion; }

    public static void load() {
        Path file = FMLPaths.CONFIGDIR.get().resolve("meuhack2server.json");
        try {
            if (!Files.exists(file)) writeDefaults(file);
            JsonObject root = JsonParser.parseString(Files.readString(file)).getAsJsonObject();

            whitelist.clear();
            if (root.has("whitelist")) {
                for (JsonElement e : root.getAsJsonArray("whitelist")) {
                    try { whitelist.add(UUID.fromString(e.getAsString())); } catch (Exception ignored) {}
                }
            }
            if (root.has("baseIntervalTicks")) baseIntervalTicks = Math.max(1, root.get("baseIntervalTicks").getAsInt());
            if (root.has("minFood"))           minFood = root.get("minFood").getAsInt();
            if (root.has("exhaustion"))        exhaustion = root.get("exhaustion").getAsFloat();
        } catch (Exception e) {
            // Em caso de erro de leitura, a whitelist fica vazia (ninguém autorizado por defeito).
        }
    }

    private static void writeDefaults(Path file) throws IOException {
        JsonObject root = new JsonObject();
        // Whitelist vazia por defeito; adicionar aqui os UUIDs autorizados.
        JsonArray wl = new JsonArray();
        root.add("whitelist", wl);
        root.addProperty("baseIntervalTicks", 10);
        root.addProperty("minFood", 18);
        root.addProperty("exhaustion", 6.0);
        Files.createDirectories(file.getParent());
        Files.writeString(file, GSON.toJson(root));
    }
}
