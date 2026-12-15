package com.legendswords;

import java.util.function.Supplier;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.ForgeTier;

public final class ModTiers {

    public static final Tier FLAME = new ForgeTier(3, 1600, 8f, 4f, 12,
            BlockTags.NEEDS_IRON_TOOL, () -> Ingredient.of(Items.BLAZE_ROD));

    public static final Tier FROST = new ForgeTier(3, 1600, 8f, 4f, 12,
            BlockTags.NEEDS_IRON_TOOL, () -> Ingredient.of(Items.PRISMARINE_CRYSTALS));

    public static final Tier THUNDER = new ForgeTier(3, 1600, 8f, 4f, 12,
            BlockTags.NEEDS_IRON_TOOL, () -> Ingredient.of(Items.LIGHTNING_ROD));

    public static final Tier VENOM = new ForgeTier(3, 1600, 8f, 4f, 12,
            BlockTags.NEEDS_IRON_TOOL, () -> Ingredient.of(Items.SPIDER_EYE));

    public static final Tier BLOOD = new ForgeTier(3, 1600, 8f, 4f, 12,
            BlockTags.NEEDS_IRON_TOOL, () -> Ingredient.of(Items.GHAST_TEAR));

    public static final Tier STONE = new ForgeTier(3, 1800, 9f, 4f, 12,
            BlockTags.NEEDS_IRON_TOOL, () -> Ingredient.of(Items.OBSIDIAN));

    public static final Tier SHADOW = new ForgeTier(4, 2000, 9f, 4f, 15,
            BlockTags.NEEDS_DIAMOND_TOOL, () -> Ingredient.of(Items.ENDER_EYE));

    public static final Tier HOLY = new ForgeTier(3, 1600, 8f, 4f, 12,
            BlockTags.NEEDS_IRON_TOOL, () -> Ingredient.of(Items.GOLD_INGOT));

    private ModTiers() {}
}
