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

    // активная ПКМ + пассивная в руке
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

    // ПКМ
    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(
            net.minecraft.world.level.Level level,
            net.minecraft.world.entity.player.Player player,
            net.minecraft.world.InteractionHand hand) {

        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            ServerLevel server = (ServerLevel) level;
            switch (ability) {
                case FLAME -> {
                    level.playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1f, 1f);
                    server.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY(), player.getZ(), 40, 2, 0.5, 2, 0.05);
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(4))) {
                        if (e != player) e.setSecondsOnFire(8);
                    }
                }
                case FROST -> {
                    level.playSound(null, player.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1f, 1f);
                    server.sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY(), player.getZ(), 40, 2, 0.5, 2, 0.05);
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(4))) {
                        if (e != player) {
                            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 2));
                            e.hurt(player.damageSources().freeze(), 3f);
                        }
                    }
                }
                case THUNDER -> {
                    level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 1f, 1f);
                    LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(server);
                    if (bolt != null) {
                        bolt.moveTo(player.position());
                        server.addFreshEntity(bolt);
                        player.hurt(player.damageSources().lightningBolt(), 0f);
                    }
                }
                case VENOM -> {
                    level.playSound(null, player.blockPosition(), SoundEvents.SPLASH_POTION_THROW, SoundSource.PLAYERS, 1f, 1f);
                    server.sendParticles(ParticleTypes.EFFECT, player.getX(), player.getY(), player.getZ(), 40, 2, 0.5, 2, 0.05);
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(4))) {
                        if (e != player) e.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 1));
                    }
                }
                case BLOOD -> {
                    level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1f, 1f);
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 400, 1));
                }
                case STONE -> {
                    level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1f, 1f);
                    server.sendParticles(ParticleTypes.EXPLOSION, player.getX(), player.getY(), player.getZ(), 10, 1, 1, 1, 0);
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(5))) {
                        if (e != player) {
                            e.knockback(1.5, player.getX() - e.getX(), player.getZ() - e.getZ());
                            e.hurt(player.damageSources().playerAttack(player), 4f);
                        }
                    }
                }
                case SHADOW -> {
                    level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1f, 1f);
                    server.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY(), player.getZ(), 40, 1, 1, 1, 0.2);
                    var look = player.getLookAngle().normalize();
                    var dest = player.position().add(look.scale(8));
                    player.teleportTo(dest.x, dest.y, dest.z);
                    server.sendParticles(ParticleTypes.PORTAL, dest.x, dest.y, dest.z, 40, 1, 1, 1, 0.2);
                }
                case HOLY -> {
                    level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1f, 1f);
                    server.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY(), player.getZ(), 40, 1, 1, 1, 0.05);
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(4))) {
                        if (e instanceof Monster) e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 0));
                    }
                    player.heal(4f);
                }
            }
            player.getCooldowns().addCooldown(stack.getItem(), 60);
        }
        return net.minecraft.world.InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
