package com.meuhack.server;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;

// Backend server-side do MeuHack. Só comando + eventos + config (sem mixins, sem
// payloads sincronizados) → clientes vanilla conseguem ligar-se sem este mod.
@Mod(MeuHackServer.MODID)
public class MeuHackServer {
    public static final String MODID = "meuhack2server";
    private static final Logger LOGGER = LogUtils.getLogger();

    public MeuHackServer(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::setup);
    }

    private void setup(FMLCommonSetupEvent event) {
        RegenServer.load();
        LOGGER.info("MeuHack2 Server carregado (regen server-side por whitelist de UUID)");
    }
}
