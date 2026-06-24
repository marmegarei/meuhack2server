package com.meuhack.server;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = MeuHackServer.MODID)
public class ServerEvents {

    // Contador de ticks por jogador para o ritmo da cura.
    private static final Map<UUID, Integer> timers = new ConcurrentHashMap<>();

    // /regen on <1.0..2.0> | /regen off — visível/usável só por UUIDs na whitelist.
    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("regen")
                .requires(src -> src.getEntity() instanceof ServerPlayer sp && RegenServer.isWhitelisted(sp.getUUID()))
                .then(Commands.literal("on")
                    .then(Commands.argument("mult", FloatArgumentType.floatArg(1.0f, 2.0f))
                        .then(Commands.argument("minFood", IntegerArgumentType.integer(0, 20))
                            .executes(ctx -> {
                                ServerPlayer p = ctx.getSource().getPlayerOrException();
                                float m = FloatArgumentType.getFloat(ctx, "mult");
                                int mf = IntegerArgumentType.getInteger(ctx, "minFood");
                                RegenServer.setActive(p.getUUID(), m, mf);
                                ctx.getSource().sendSuccess(() -> Component.literal("Regen ligado (" + m + "x, minFood " + mf + ")"), false);
                                return 1;
                            }))))
                .then(Commands.literal("off")
                    .executes(ctx -> {
                        ServerPlayer p = ctx.getSource().getPlayerOrException();
                        RegenServer.clear(p.getUUID());
                        timers.remove(p.getUUID());
                        ctx.getSource().sendSuccess(() -> Component.literal("Regen desligado"), false);
                        return 1;
                    }))
        );
    }

    // Cura server-side acelerada: 1 HP a cada base/mult ticks, food-gated, com custo de
    // fome. Invisível (sem efeito/ícone). Só para UUIDs ativos (whitelisted + /regen on).
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        UUID u = player.getUUID();
        if (!RegenServer.isActive(u)) { timers.remove(u); return; }
        if (!player.level().getGameRules().getBoolean(GameRules.RULE_NATURAL_REGENERATION)) return;
        if (player.getHealth() >= player.getMaxHealth()) return;
        if (player.getFoodData().getFoodLevel() < RegenServer.getMinFood(u)) return;

        int interval = Math.max(1, Math.round(RegenServer.baseIntervalTicks() / (float) RegenServer.getMultiplier(u)));
        int t = timers.merge(u, 1, Integer::sum);
        if (t >= interval) {
            player.heal(1.0f);
            player.causeFoodExhaustion(RegenServer.exhaustion());
            timers.put(u, 0);
        }
    }
}
