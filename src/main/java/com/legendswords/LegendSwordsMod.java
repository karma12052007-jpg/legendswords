package com.legendswords;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(LegendSwordsMod.MODID)
public class LegendSwordsMod {
    public static final String MODID = "legendswords";

    public LegendSwordsMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(bus);
        ModSounds.SOUNDS.register(bus);
    }
}