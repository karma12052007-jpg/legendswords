package com.legendswords;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SwordItemBase extends SwordItem {
    private final SwordAbility ability;

    private static final Style ICON_FONT =
            Style.EMPTY.withFont(new ResourceLocation(LegendSwordsMod.MODID, "legend_icons"));
    private static final Style TEXT_FONT =
            Style.EMPTY.withFont(new ResourceLocation("minecraft", "default"));

    // кулдауны считаем сами: у каждого игрока — своя тройка таймеров (по одному на скил)
    private static final Map<UUID, long[]> COOLDOWNS = new ConcurrentHashMap<>();

    // названия скилов: строка = меч (в порядке SwordAbility), столбец = скил 1/2/3
    private static final String[][] SKILLS = {
            {"Огненный вихрь", "Стена огня", "Метеор"},
            {"Ледяная волна", "Ледяные шипы", "Стужа"},
            {"Цепная молния", "Грозовой шторм", "Разряд"},
            {"Ядовитое облако", "Ядовитый шип", "Гниение земли"},
            {"Кровавый удар", "Кровавый вихрь", "Жажда крови"},
            {"Каменный шип", "Землетрясение", "Каменная броня"},
            {"Теневые клинки", "Теневой сноп", "Прыжок тени"},
            {"Луч света", "Волна света", "Освящение"}
    };

    public SwordItemBase(Tier tier, int dmg, float speed, SwordAbility ability) {
        super(tier, dmg, speed, new Item.Properties());
        this.ability = ability;
    }

    // ---------- подсказка при наведении ----------

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        String key = "tooltip.legendswords." + ability.name().toLowerCase() + ".";
        char icon = (char) (0xE000 + ability.ordinal());
        ChatFormatting color = colorOf(ability);
        String[] names = SKILLS[ability.ordinal()];

        MutableComponent title = Component.translatable(key + "title")
                .withStyle(TEXT_FONT.withColor(color).withBold(true));
        tooltip.add(Component.literal(String.valueOf(icon)).withStyle(ICON_FONT).append(" ").append(title));

        tooltip.add(Component.translatable(key + "passive").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal(names[0]).withStyle(color).append(" — ПКМ").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal(names[1]).withStyle(color).append(" — Shift + ПКМ").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal(names[2]).withStyle(color).append(" — Бег + ПКМ").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.legendswords.hint").withStyle(ChatFormatting.DARK_GRAY));
    }

    private static ChatFormatting colorOf(SwordAbility a) {
        return switch (a) {
            case FLAME -> ChatFormatting.GOLD;
            case FROST -> ChatFormatting.AQUA;
            case THUNDER -> ChatFormatting.YELLOW;
            case VENOM -> ChatFormatting.GREEN;
            case BLOOD -> ChatFormatting.DARK_RED;
            case STONE -> ChatFormatting.GRAY;
            case SHADOW -> ChatFormatting.DARK_PURPLE;
            case HOLY -> ChatFormatting.YELLOW;
        };
    }

    // ---------- пассивка при ударе ----------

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

    // ---------- пассивка в руке ----------

    @Override
    public void inventoryTick(ItemStack stack, Level level, net.minecraft.world.entity.Entity entity, int slot, boolean selected) {
        if (!selected || !(entity instanceof LivingEntity holder)) return;

        switch (ability) {
            case FLAME -> holder.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 220, 0, true, false));
            case FROST, THUNDER -> holder.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 220, 0, true, false));
            case VENOM, STONE -> holder.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 220, 0, true, false));
            case BLOOD -> {
                if (holder.getHealth() < holder.getMaxHealth() * 0.4f) {
                    holder.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0, true, false));
                }
            }
            case SHADOW -> holder.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 240, 0, true, false));
            case HOLY -> holder.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 220, 0, true, false));
        }
    }

    // ---------- активные скилы ----------

    private static int cooldownTicks(SwordAbility a, int skill) {
        return switch (a) {
            case FLAME -> skill == 3 ? 400 : 300;
            case FROST -> skill == 2 ? 200 : skill == 3 ? 400 : 250;
            case THUNDER -> skill == 2 ? 500 : skill == 3 ? 250 : 200;
            case VENOM -> skill == 2 ? 200 : skill == 3 ? 400 : 300;
            case BLOOD -> skill == 2 ? 300 : skill == 3 ? 350 : 200;
            case STONE -> skill == 2 ? 350 : skill == 3 ? 400 : 200;
            case SHADOW -> skill == 2 ? 250 : skill == 3 ? 150 : 300;
            case HOLY -> skill == 3 ? 400 : 250;
        };
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        int skill;
        if (player.isShiftKeyDown()) skill = 2;      // Shift + ПКМ
        else if (player.isSprinting()) skill = 3;    // Бег + ПКМ
        else skill = 1;                              // просто ПКМ

        long[] arr = COOLDOWNS.computeIfAbsent(player.getUUID(), k -> new long[3]);
        long now = System.currentTimeMillis();

        if (arr[skill - 1] > now) {
            long left = (arr[skill - 1] - now + 999) / 1000;
            player.displayClientMessage(Component.literal(
                    "Скил на перезарядке: " + left + " с"), true);
            return InteractionResultHolder.pass(stack);
        }

        int ticks = cooldownTicks(ability, skill);
        arr[skill - 1] = now + ticks * 50L;

               if (level instanceof ServerLevel server) {
            try {
                SwordSkills.cast(ability, skill, server, player);
            } catch (Exception ex) {
                ex.printStackTrace();
                player.displayClientMessage(
                        Component.literal("Ошибка скила: " + ex), false);
            }
        }


        player.displayClientMessage(
                Component.literal("✦ " + SKILLS[ability.ordinal()][skill - 1]).withStyle(colorOf(ability)), true);
        level.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.4f, 1.5f);

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
