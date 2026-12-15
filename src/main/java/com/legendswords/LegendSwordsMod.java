package com.legendswords;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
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
        bus.addListener(this::addCreative);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ModItems.FLAME_BLADE);
            event.accept(ModItems.FROST_FANG);
            event.accept(ModItems.THUNDER_CALL);
            event.accept(ModItems.VENOM_MAW);
            event.accept(ModItems.BLOODLEECH);
            event.accept(ModItems.STONE_WARDEN);
            event.accept(ModItems.SHADOW_REAPER);
            event.accept(ModItems.HOLY_BLADE);
        }
    }
}
