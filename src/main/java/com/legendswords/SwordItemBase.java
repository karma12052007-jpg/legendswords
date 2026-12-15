package com.legendswords;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;

import javax.annotation.Nullable;
import java.util.List;

public class SwordItemBase extends SwordItem {
    private final SwordAbility ability;

    private static final Style ICON_FONT =
            Style.EMPTY.withFont(new ResourceLocation(LegendSwordsMod.MODID, "legend_icons"));
    private static final Style TEXT_FONT =
            Style.EMPTY.withFont(new ResourceLocation("minecraft", "default"));

    public SwordItemBase(Tier tier, int dmg, float speed, SwordAbility ability) {
        super(tier, dmg, speed, new Item.Properties());
        this.ability = ability;
    }

    // подсказка при наведении: иконка + название + способности + управление
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        String key = "tooltip.legendswords." + ability.name().toLowerCase() + ".";
        char icon = (char) (0xE000 + ability.ordinal());

        ChatFormatting color = switch (ability) {
            case FLAME -> ChatFormatting.GOLD;
            case FROST -> ChatFormatting.AQUA;
            case THUNDER -> ChatFormatting.YELLOW;
            case VENOM -> ChatFormatting.GREEN;
            case BLOOD -> ChatFormatting.DARK_RED;
            case STONE -> ChatFormatting.GRAY;
            case SHADOW -> ChatFormatting.DARK_PURPLE;
            case HOLY -> ChatFormatting.YELLOW;
        };

        MutableComponent title = Component.translatable(key + "title")
                .withStyle(TEXT_FONT.withColor(color).withBold(true));
        tooltip.add(Component.literal(String.valueOf(icon)).withStyle(ICON_FONT).append(" ").append(title));

        tooltip.add(Component.translatable(key + "passive").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(key + "active").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.legendswords.hint").withStyle(ChatFormatting.DARK_GRAY));
    }

    // пассивная при ударе
    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity
