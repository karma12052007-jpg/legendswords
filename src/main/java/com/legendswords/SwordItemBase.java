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
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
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

    // подсказка при наведении: иконка + название + пассивка + три скила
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
        tooltip.add(Component.translatable(key + "skill1").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(key + "skill2").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(key + "skill3").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.legendswords.hint").withStyle(ChatFormatting.DARK_GRAY));
    }

    // пассивная при ударе
    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        Level level = attacker.level();

        switch (ability) {
            case FLAME -> target.setSecondsOnFire(5);
            case FROST -> target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
            case THUNDER -> {
                if (level instanceof ServerLevel server && level.random.nextFloat() < 0.15f) {
                    LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(server);
                    if (bolt != null) {
                        bolt.moveTo(target.position());
                        server.addFreshEntity(bolt);
                    }
                }
            }
            case VENOM -> target.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
            case BLOOD -> attacker.heal(2f);
            case STONE -> {
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0));
                target.knockback(0.6, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
            }
            case SHADOW -> {
                target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0));
                target.hurt(attacker.damageSources().magic(), 3f);
            }
            case HOLY -> {
                if (target instanceof Monster) {
                    target.hurt(attacker.damageSources().magic(), 5f);
                }
            }
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    // пассивная в руке
    @Override
    public void inventoryTick(ItemStack stack, Level level, net.minecraft.world.entity.Entity entity, int slot, boolean selected) {
        if (!selected || !(entity instanceof LivingEntity holder)) return;

        switch (ability) {
            case FLAME -> holder.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 220, 0, true, false));
            case FROST -> holder.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 220, 0, true, false));
            case THUNDER -> holder.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 220, 0, true, false));
            case VENOM -> holder.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 220, 0, true, false));
            case BLOOD -> {
                if (holder.getHealth() < holder.getMaxHealth() * 0.4f) {
                    holder.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0, true, false));
                }
            }
            case STONE -> holder.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 220, 0, true, false));
            case SHADOW -> holder.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 240, 0, true, false));
            case HOLY -> holder.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 220, 0, true, false));
        }
    }

    // ПКМ: выбираем скил по модификаторам
    // обычный ПКМ - скил 1, Shift+ПКМ - скил 2, Ctrl+ПКМ (во время бега) - скил 3
    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(
            net.minecraft.world.level.Level level,
            net.minecraft.world.entity.player.Player player,
            net.minecraft.world.InteractionHand hand) {

        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            ServerLevel server = (ServerLevel) level;
            int skill;
            if (player.isShiftKeyDown()) {
                skill = 2;
            } else if (player.isSprinting()) {
                skill = 3;
            } else {
                skill = 1;
            }

            int cd = SwordSkills.cast(this.ability, skill, server, player);
            if (cd < 10) cd = 10;
            player.getCooldowns().addCooldown(stack.getItem(), cd);
        }
        return net.minecraft.world.InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
