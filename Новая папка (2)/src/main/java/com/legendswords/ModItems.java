package com.legendswords;

import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, LegendSwordsMod.MODID);

    public static final RegistryObject<Item> FLAME_BLADE = ITEMS.register("flame_blade",
            () -> new SwordItemBase(ModTiers.FLAME, 4, -2.4F, SwordAbility.FLAME));

    public static final RegistryObject<Item> FROST_FANG = ITEMS.register("frost_fang",
            () -> new SwordItemBase(ModTiers.FROST, 4, -2.4F, SwordAbility.FROST));

    public static final RegistryObject<Item> THUNDER_CALL = ITEMS.register("thunder_call",
            () -> new SwordItemBase(ModTiers.THUNDER, 4, -2.4F, SwordAbility.THUNDER));

    public static final RegistryObject<Item> VENOM_MAW = ITEMS.register("venom_maw",
            () -> new SwordItemBase(ModTiers.VENOM, 4, -2.4F, SwordAbility.VENOM));

    public static final RegistryObject<Item> BLOODLEECH = ITEMS.register("bloodleech",
            () -> new SwordItemBase(ModTiers.BLOOD, 4, -2.4F, SwordAbility.BLOOD));

    public static final RegistryObject<Item> STONE_WARDEN = ITEMS.register("stone_warden",
            () -> new SwordItemBase(ModTiers.STONE, 5, -2.6F, SwordAbility.STONE));

    public static final RegistryObject<Item> SHADOW_REAPER = ITEMS.register("shadow_reaper",
            () -> new SwordItemBase(ModTiers.SHADOW, 4, -2.2F, SwordAbility.SHADOW));

    public static final RegistryObject<Item> HOLY_BLADE = ITEMS.register("holy_blade",
            () -> new SwordItemBase(ModTiers.HOLY, 4, -2.4F, SwordAbility.HOLY));
}