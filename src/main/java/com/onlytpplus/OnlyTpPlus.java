package com.onlytpplus;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;

@Mod(OnlyTpPlus.MODID)
public class OnlyTpPlus {
    public static final String MODID = "otpp";

    public OnlyTpPlus(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.SERVER, OnlyTpPlusConfig.SPEC, "oply_tp_plus.toml");
        NeoForge.EVENT_BUS.addListener(OnlyTpPlusCommands::register);
    }
}
