package com.legendswords;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.ForgeTier;

public class ModTiers {
    public static final Tier FLAME = new ForgeTier(3, 1600, 8f, 4f, 12,
            () -> Ingredient.of(net.minecraft.world.item.Items.BLAZE_ROD), null);
    public static final Tier FROST = new ForgeTier(3, 1600, 8f, 4f, 12,
            () -> Ingredient.of(net.minecraft.world.item.Items.PACKED_ICE), null);
    public static final Tier THUNDER = new ForgeTier(3, 1600, 8f, 4f, 12,
            () -> Ingredient.of(net.minecraft.world.item.Items.LIGHTNING_ROD), null);
    public static final Tier VENOM = new ForgeTier(3, 1600, 8f, 4f, 12,
            () -> Ingredient.of(net.minecraft.world.item.Items.SPIDER_EYE), null);
    public static final Tier BLOOD = new ForgeTier(3, 1600, 8f, 4f, 12,
            () -> Ingredient.of(net.minecraft.world.item.Items.REDSTONE), null);
    public static final Tier STONE = new ForgeTier(3, 1800, 9f, 4f, 12,
            () -> Ingredient.of(net.minecraft.world.item.Items.OBSIDIAN), null);
    public static final Tier SHADOW = new ForgeTier(4, 2000, 9f, 4f, 15,
            () -> Ingredient.of(net.minecraft.world.item.Items.ENDER_PEARL), null);
    public static final Tier HOLY = new ForgeTier(3, 1600, 8f, 4f, 12,
            () -> Ingredient.of(net.minecraft.world.item.Items.GLOWSTONE_DUST), null);
}