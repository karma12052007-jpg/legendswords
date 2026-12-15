package com.legendswords;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.List;
import java.util.Random;

public final class SwordSkills {

    private SwordSkills() {}

    private static final Random RAND = new Random();

    private static final DustParticleOptions BLOOD_DUST =
            new DustParticleOptions(new Vector3f(0.6f, 0.0f, 0.0f), 1.2f);
    private static final DustParticleOptions STONE_DUST =
            new DustParticleOptions(new Vector3f(0.45f, 0.4f, 0.35f), 1.5f);

    // ---------- вспомогательные ----------

    private static void schedule(Level level, int delay, Runnable task) {
        MinecraftServer server = level.getServer();
        if (server != null) server.tell(new TickTask(server.getTickCount() + delay, task));
    }

    private static void strike(ServerLevel level, Vec3 pos) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(pos.x, pos.y, pos.z);
            level.addFreshEntity(bolt);
        }
    }

    private static Vec3 aimedPoint(Player player) {
        HitResult hit = player.pick(24, 1.0f, false);
        if (hit.getType() != HitResult.Type.MISS) return hit.getLocation();
        return player.position().add(player.getLookAngle().scale(16));
    }

    private static Vec3 rotateY(Vec3 v, double rad) {
        double c = Math.cos(rad), s = Math.sin(rad);
        return new Vec3(v.x * c + v.z * s, v.y, -v.x * s + v.z * c);
    }

    private static void ringParticles(ServerLevel level, ParticleOptions options, Vec3 center,
                                      double radius, int count, double y) {
        for (int a = 0; a < count; a++) {
            double ang = a * 2 * Math.PI / count;
            level.sendParticles(options,
                    center.x + Math.cos(ang) * radius, center.y + y, center.z + Math.sin(ang) * radius,
                    1, 0, 0.05, 0, 0);
        }
    }

    private static List<LivingEntity> targetsAround(ServerLevel level, Player player, Vec3 center, double r) {
        List<LivingEntity> out = level.getEntitiesOfClass(LivingEntity.class,
                new AABB(center.x - r, center.y - r, center.z - r, center.x + r, center.y + r, center.z + r));
        return out;
    }

    // ---------- ГЛАВНЫЙ ВЫЗОВ ----------

    public static int cast(SwordAbility ability, int skill, ServerLevel level, Player player) {
        switch (ability) {
            case FLAME -> {
                if (skill == 1) { flameTornado(level, player); return 300; }
                if (skill == 2) { flameWall(level, player); return 300; }
                flameMeteor(level, player); return 400;
            }
            case FROST -> {
                if (skill == 1) { frostWave(level, player); return 250; }
                if (skill == 2) { frostSpikes(level, player); return 200; }
                frostField(level, player); return 400;
            }
            case THUNDER -> {
                if (skill == 1) { chainLightning(level, player); return 200; }
                if (skill == 2) { thunderStorm(level, player); return 500; }
                discharge(level, player); return 250;
            }
            case VENOM -> {
                if (skill == 1) { poisonCloud(level, player); return 300; }
                if (skill == 2) { poisonBolt(level, player); return 200; }
                poisonGround(level, player); return 400;
            }
            case BLOOD -> {
                if (skill == 1) { bloodStrike(level, player); return 200; }
                if (skill == 2) { bloodVortex(level, player); return 300; }
                bloodFrenzy(level, player); return 350;
            }
            case STONE -> {
                if (skill == 1) { stoneSpikes(level, player); return 200; }
                if (skill == 2) { earthquake(level, player); return 350; }
                stoneArmor(level, player); return 400;
            }
            case SHADOW -> {
                if (skill == 1) { shadowBlades(level, player); return 300; }
                if (skill == 2) { shadowFan(level, player); return 250; }
                shadowStep(level, player); return 150;
            }
            case HOLY -> {
                if (skill == 1) { holyBeam(level, player); return 250; }
                if (skill == 2) { lightWave(level, player); return 250; }
                consecration(level, player); return 400;
            }
        }
        return 200;
    }

    // ---------- ОГОНЬ ----------

    // 1. Огненный вихрь: крутящееся пламя летит вперёд
    private static void flameTornado(ServerLevel level, Player player) {
        final Vec3 dir = player.getLookAngle().normalize();
        final Vec3 start = player.position().add(0, 1, 0).add(dir.scale(2));
        level.playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1f, 0.6f);
        for (int i = 0; i < 60; i++) {
            final int step = i;
            schedule(level, i * 2, () -> {
                final Vec3 p = start.add(dir.scale(step * 0.3));
                for (int a = 0; a < 8; a++) {
                    double ang = a * Math.PI / 4 + step * 0.5;
                    double r = 1.6 + Math.sin(step * 0.4) * 0.4;
                    level.sendParticles(ParticleTypes.FLAME,
                            p.x + Math.cos(ang) * r, p.y + (step % 7) * 0.25, p.z + Math.sin(ang) * r,
                            2, 0.05, 0.15, 0.05, 0.01);
                }
                for (LivingEntity e : targetsAround(level, player, p, 2.5)) {
                    if (e == player) continue;
                    e.setSecondsOnFire(3);
                    e.hurt(player.damageSources().playerAttack(player), 2f);
                }
            });
        }
    }

    // 2. Стена огня: полоса пламени перед игроком
    private static void flameWall(ServerLevel level, Player player) {
        final Vec3 dir = player.getLookAngle().normalize();
        final Vec3 right = new Vec3(-dir.z, 0, dir.x).normalize();
        final Vec3 base = player.position().add(dir.scale(3)).add(0, 0.2, 0);
        level.playSound(null, player.blockPosition(), SoundEvents.FIRE_IGNITE, SoundSource.PLAYERS, 1f, 0.8f);
        for (int t = 0; t < 20; t++) {
            schedule(level, t * 4, () -> {
                for (int k = -2; k <= 2; k++) {
                    final Vec3 p = base.add(right.scale(k * 1.2));
                    for (int h = 0; h < 3; h++) {
                        level.sendParticles(ParticleTypes.FLAME, p.x, p.y + h * 0.6, p.z, 3, 0.15, 0.2, 0.15, 0.01);
                    }
                    for (LivingEntity e : targetsAround(level, player, p, 1.2)) {
                        if (e == player) continue;
                        e.setSecondsOnFire(4);
                        e.hurt(player.damageSources().playerAttack(player), 2f);
                    }
                }
            });
        }
    }

    // 3. Метеор: падает с неба в точку прицела и взрывается
    private static void flameMeteor(ServerLevel level, Player player) {
        final Vec3 target = aimedPoint(player);
        level.playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1f, 0.4f);
        for (int i = 0; i < 12; i++) {
            final int step = i;
            schedule(level, i * 2, () -> {
                double t = step / 11.0;
                double y = target.y + 14 * (1 - t);
                level.sendParticles(ParticleTypes.FLAME, target.x, y, target.z, 12, 0.4, 0.3, 0.4, 0.02);
                level.sendParticles(ParticleTypes.LAVA, target.x, y, target.z, 4, 0.2, 0.2, 0.2, 0);
            });
        }
        schedule(level, 26, () -> {
            level.explode(null, target.x, target.y, target.z, 3.5f, Level.ExplosionInteraction.NONE);
            level.sendParticles(ParticleTypes.EXPLOSION, target.x, target.y + 0.5, target.z, 4, 0.5, 0.5, 0.5, 0);
            level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1f, 0.7f);
        });
    }

    // ---------- ЛЁД ----------

    // 1. Ледяная волна: расходящееся кольцо мороза
    private static void frostWave(ServerLevel level, Player player) {
        final Vec3 center = player.position();
        level.playSound(null, player.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1f, 0.7f);
        for (int i = 0; i < 14; i++) {
            final int step = i;
            schedule(level, i * 2, () -> {
                double r = 0.8 + step * 0.55;
                ringParticles(level, ParticleTypes.SNOWFLAKE, center, r, 14, 0.6);
                for (LivingEntity e : targetsAround(level, player, center, r)) {
                    if (e == player) continue;
                    if (e.distanceToSqr(center.x, center.y, center.z) <= (r * r) && e.distanceToSqr(center.x, center.y, center.z) > (r - 1.3) * (r - 1.3)) {
                        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 3));
                        e.hurt(player.damageSources().freeze(), 3f);
                    }
                }
            });
        }
    }

    // 2. Ледяные шипы: вырываются из земли перед игроком
    private static void frostSpikes(ServerLevel level, Player player) {
        final Vec3 target = aimedPoint(player);
        level.playSound(null, player.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1f, 1.2f);
        for (int i = 0; i < 10; i++) {
            schedule(level, i * 2, () -> {
                level.sendParticles(ParticleTypes.SNOWFLAKE, target.x, target.y, target.z, 20, 0.8, 1.0, 0.8, 0.15);
                for (LivingEntity e : targetsAround(level, player, target, 2.0)) {
                    if (e == player) continue;
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 2));
                    e.hurt(player.damageSources().freeze(), 5f);
                }
            });
        }
    }

    // 3. Стужа: зона заморозки вокруг игрока
    private static void frostField(ServerLevel level, Player player) {
        level.playSound(null, player.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1f, 0.5f);
        for (int t = 0; t < 16; t++) {
            schedule(level, t * 10, () -> {
                Vec3 center = player.position();
                ringParticles(level, ParticleTypes.SNOWFLAKE, center, 5.5, 20, 0.8);
                for (LivingEntity e : targetsAround(level, player, center, 6)) {
                    if (e == player) continue;
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 3));
                    e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0));
                    e.hurt(player.damageSources().freeze(), 1f);
                }
            });
        }
    }

    // ---------- ГРОМ ----------

    // 1. Цепная молния: бьёт по цели и перескакивает
    private static void chainLightning(ServerLevel level, Player player) {
        List<LivingEntity> near = level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(10));
        LivingEntity first = null;
        double best = 4;
        Vec3 look = player.getLookAngle();
        for (LivingEntity e : near) {
            if (e == player || e instanceof Player) continue;
            Vec3 to = e.position().subtract(player.position());
            if (to.lengthSqr() > 100) continue;
            if (to.normalize().dot(look) < 0.4) continue;
            if (to.lengthSqr() < best) { best = to.lengthSqr(); first = e; }
        }
        final Vec3 firstPos = first != null ? first.position() : aimedPoint(player);
        strike(level, firstPos);
        level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 1f, 1f);
        for (int j = 1; j <= 3; j++) {
            schedule(level, j * 5, () -> {
                List<LivingEntity> around = level.getEntitiesOfClass(LivingEntity.class,
                        new AABB(firstPos.x - 6, firstPos.y - 3, firstPos.z - 6,
                                 firstPos.x + 6, firstPos.y + 3, firstPos.z + 6));
                int hits = 0;
                for (LivingEntity e : around) {
                    if (e == player || e instanceof Player || hits >= 3) continue;
                    strike(level, e.position());
                    hits++;
                }
            });
        }
    }

    // 2. Грозовой шторм: серия молний вокруг игрока
    private static void thunderStorm(ServerLevel level, Player player) {
        level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.6f, 0.5f);
        for (int t = 0; t < 10; t++) {
            schedule(level, t * 8, () -> {
                double ang = RAND.nextDouble() * 2 * Math.PI;
                double r = 2 + RAND.nextDouble() * 7;
                strike(level, player.position().add(Math.cos(ang) * r, 0, Math.sin(ang) * r));
            });
        }
    }

    // 3. Разряд: электрический удар во все стороны
    private static void discharge(ServerLevel level, Player player) {
        Vec3 center = player.position();
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y + 1, center.z, 80, 4, 1, 4, 0.4);
        level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 1f, 1.2f);
        for (LivingEntity e : targetsAround(level, player, center, 5)) {
            if (e == player) continue;
            e.hurt(player.damageSources().lightningBolt(), 4f);
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1));
        }
    }

    // ---------- ЯД ----------

    // 1. Ядовитое облако: туман, травящий всех внутри
    private static void poisonCloud(ServerLevel level, Player player) {
        final Vec3 target = aimedPoint(player);
        level.playSound(null, player.blockPosition(), SoundEvents.SPLASH_POTION_THROW, SoundSource.PLAYERS, 1f, 1f);
        for (int t = 0; t < 20; t++) {
            schedule(level, t * 8, () -> {
                level.sendParticles(ParticleTypes.CLOUD, target.x, target.y + 1, target.z, 25, 2.2, 1.2, 2.2, 0.01);
                level.sendParticles(ParticleTypes.POOF, target.x, target.y + 0.5, target.z, 10, 1.5, 0.8, 1.5, 0.005);
                for (LivingEntity e : targetsAround(level, player, target, 3)) {
                    if (e == player) continue;
                    e.addEffect(new MobEffectInstance(MobEffects.POISON, 140, 1));
                }
            });
        }
    }

    // 2. Ядовитый шип: летящий снаряд-отрава
    private static void poisonBolt(ServerLevel level, Player player) {
        final Vec3 dir = player.getLookAngle().normalize();
        final Vec3 start = player.position().add(0, 1.4, 0).add(dir.scale(1.5));
        level.playSound(null, player.blockPosition(), SoundEvents.SPLASH_POTION_THROW, SoundSource.PLAYERS, 1f, 1.3f);
        final boolean[] hit = {false};
        for (int i = 0; i < 20; i++) {
            final int step = i;
            schedule(level, i * 2, () -> {
                if (hit[0]) return;
                final Vec3 p = start.add(dir.scale(step * 0.8));
                level.sendParticles(ParticleTypes.CLOUD, p.x, p.y, p.z, 4, 0.1, 0.1, 0.1, 0.01);
                for (LivingEntity e : targetsAround(level, player, p, 1.3)) {
                    if (e == player) continue;
                    hit[0] = true;
                    e.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 2));
                    e.hurt(player.damageSources().playerAttack(player), 3f);
                    level.sendParticles(ParticleTypes.POOF, p.x, p.y, p.z, 20, 0.5, 0.5, 0.5, 0.05);
                    return;
                }
            });
        }
    }

    // 3. Гниение земли: ядовитая зона
    private static void poisonGround(ServerLevel level, Player player) {
        final Vec3 target = aimedPoint(player);
        level.playSound(null, player.blockPosition(), SoundEvents.SPLASH_POTION_THROW, SoundSource.PLAYERS, 1f, 0.6f);
        for (int t = 0; t < 20; t++) {
            schedule(level, t * 10, () -> {
                level.sendParticles(ParticleTypes.CLOUD, target.x, target.y + 0.3, target.z, 20, 2.5, 0.2, 2.5, 0.005);
                for (LivingEntity e : targetsAround(level, player, target, 4)) {
                    if (e == player) continue;
                    e.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
                    e.hurt(player.damageSources().magic(), 1f);
                }
            });
        }
    }

    // ---------- КРОВЬ ----------

    // 1. Кровавый удар: рвёт здоровье с группы мобов
    private static void bloodStrike(ServerLevel level, Player player) {
        Vec3 center = player.position().add(player.getLookAngle().scale(3));
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1f, 0.6f);
        level.sendParticles(BLOOD_DUST, center.x, center.y + 1, center.z, 30, 1.5, 0.8, 1.5, 0.05);
        int drained = 0;
        for (LivingEntity e : targetsAround(level, player, center, 3.5)) {
            if (e == player || drained >= 3) continue;
            e.hurt(player.damageSources().playerAttack(player), 8f);
            drained++;
        }
        player.heal(drained * 3f);
    }

    // 2. Кровавый вихрь: вытягивает здоровье из окружения
    private static void bloodVortex(ServerLevel level, Player player) {
        Vec3 center = player.position();
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1f, 1.2f);
        int drained = 0;
        for (LivingEntity e : targetsAround(level, player, center, 6)) {
            if (e == player) continue;
            e.hurt(player.damageSources().magic(), 4f);
            drained++;
            Vec3 toPlayer = center.subtract(e.position()).normalize();
            for (int k = 1; k <= 6; k++) {
                Vec3 p = e.position().add(0, 1, 0).add(toPlayer.scale(k * 0.6));
                level.sendParticles(BLOOD_DUST, p.x, p.y, p.z, 2, 0.05, 0.05, 0.05, 0);
            }
        }
        player.heal(drained * 1.5f);
    }

    // 3. Жажда крови: ярость и вампиризм
    private static void bloodFrenzy(ServerLevel level, Player player) {
        level.playSound(null, player.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 1f, 1.1f);
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 1));
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
        level.sendParticles(BLOOD_DUST, player.getX(), player.getY() + 1, player.getZ(), 60, 0.5, 1, 0.5, 0.2);
    }

    // ---------- КАМЕНЬ ----------

    // 1. Каменный шип: ряд шипов перед игроком
    private static void stoneSpikes(ServerLevel level, Player player) {
        final Vec3 dir = player.getLookAngle().normalize();
        level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.6f, 0.7f);
        for (int k = 1; k <= 5; k++) {
            final int idx = k;
            schedule(level, k * 4, () -> {
                final Vec3 p = player.position().add(dir.scale(idx * 1.6));
                level.sendParticles(STONE_DUST, p.x, p.y + 0.5, p.z, 25, 0.4, 0.8, 0.4, 0.05);
                for (LivingEntity e : targetsAround(level, player, p, 1.6)) {
                    if (e == player) continue;
                    e.hurt(player.damageSources().playerAttack(player), 4f);
                    e.knockback(0.8, dir.x, dir.z);
                }
            });
        }
    }

    // 2. Землетрясение: волна отталкивает и бьёт
    private static void earthquake(ServerLevel level, Player player) {
        Vec3 center = player.position();
        level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1f, 0.5f);
        level.sendParticles(STONE_DUST, center.x, center.y, center.z, 120, 6, 0.5, 6, 0.1);
        for (LivingEntity e : targetsAround(level, player, center, 7)) {
            if (e == player) continue;
            e.hurt(player.damageSources().playerAttack(player), 6f);
            e.knockback(1.6, center.x - e.position().x, center.z - e.position().z);
        }
    }

    // 3. Каменная броня: щит
    private static void stoneArmor(ServerLevel level, Player player) {
        level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 1f, 1.2f);
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 2));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 0));
        level.sendParticles(STONE_DUST, player.getX(), player.getY() + 1, player.getZ(), 40, 0.4, 1, 0.4, 0.02);
    }

    // ---------- ТЕНЬ ----------

    // 1. Теневые клинки: кружат вокруг и режут мобов
    private static void shadowBlades(ServerLevel level, Player player) {
        level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1f, 0.7f);
        for (int t = 0; t < 20; t++) {
            final int step = t;
            schedule(level, t * 10, () -> {
                Vec3 center = player.position().add(0, 1, 0);
                for (int a = 0; a < 5; a++) {
                    double ang = a * 2 * Math.PI / 5 + step * 1.2;
                    level.sendParticles(ParticleTypes.ASH,
                            center.x + Math.cos(ang) * 1.8, center.y, center.z + Math.sin(ang) * 1.8,
                            3, 0.05, 0.05, 0.05, 0);
                }
                for (LivingEntity e : targetsAround(level, player, center, 4)) {
                    if (e == player) continue;
                    e.hurt(player.damageSources().magic(), 2f);
                    e.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0));
                }
            });
        }
    }

    // 2. Теневой сноп: веер тёмных снарядов
    private static void shadowFan(ServerLevel level, Player player) {
        final Vec3 look = player.getLookAngle().normalize();
        double[] angles = {-0.5, -0.25, 0, 0.25, 0.5};
        level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1f, 1.4f);
        for (double ang : angles) {
            final Vec3 dir = rotateY(look, ang);
            final Vec3 start = player.position().add(0, 1.4, 0);
            final boolean[] hit = {false};
            for (int i = 0; i < 20; i++) {
                final int step = i;
                schedule(level, i * 2, () -> {
                    if (hit[0]) return;
                    final Vec3 p = start.add(dir.scale(step * 0.75));
                    level.sendParticles(ParticleTypes.SMOKE, p.x, p.y, p.z, 4, 0.05, 0.05, 0.05, 0.01);
                    for (LivingEntity e : targetsAround(level, player, p, 1.2)) {
                        if (e == player) continue;
                        hit[0] = true;
                        e.hurt(player.damageSources().magic(), 4f);
                        e.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0));
                        level.sendParticles(ParticleTypes.LARGE_SMOKE, p.x, p.y, p.z, 20, 0.4, 0.4, 0.4, 0.05);
                        return;
                    }
                });
            }
        }
    }

    // 3. Прыжок тени: телепорт за спину моба
    private static void shadowStep(ServerLevel level, Player player) {
        List<LivingEntity> near = level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(12));
        LivingEntity best = null;
        double bestDist = 999;
        for (LivingEntity e : near) {
            if (e == player || e instanceof Player) continue;
            double d = e.distanceToSqr(player);
            if (d < bestDist) { bestDist = d; best = e; }
        }
        level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1f, 1f);
        level.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1, player.getZ(), 30, 0.4, 1, 0.4, 0.2);
        if (best != null) {
            Vec3 behind = best.position().subtract(best.getLookAngle().scale(1.5));
            player.teleportTo(behind.x, behind.y, behind.z);
            best.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
            level.sendParticles(ParticleTypes.PORTAL, behind.x, behind.y + 1, behind.z, 30, 0.4, 1, 0.4, 0.2);
        }
    }

    // ---------- СВЕТ ----------

    // 1. Луч света: столб света в точке прицела
    private static void holyBeam(ServerLevel level, Player player) {
        final Vec3 target = aimedPoint(player);
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1f, 1f);
        for (int t = 0; t < 8; t++) {
            schedule(level, t * 3, () -> {
                for (int h = 0; h < 6; h++) {
                    level.sendParticles(ParticleTypes.END_ROD, target.x, target.y + h, target.z, 8, 0.25, 0.2, 0.25, 0.01);
                }
                for (LivingEntity e : targetsAround(level, player, target, 2.2)) {
                    if (e == player) continue;
                    if (e.getType().is(EntityTypeTags.UNDEAD)) {
                        e.hurt(player.damageSources().magic(), 10f);
                        e.setSecondsOnFire(3);
                    } else if (e instanceof Monster) {
                        e.hurt(player.damageSources().magic(), 4f);
                    }
                }
            });
        }
    }

    // 2. Волна света: лечит и отталкивает монстров
    private static void lightWave(ServerLevel level, Player player) {
        Vec3 center = player.position();
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1f, 1.4f);
        ringParticles(level, ParticleTypes.END_ROD, center, 4, 24, 1);
        player.heal(8f);
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 1));
        for (LivingEntity e : targetsAround(level, player, center, 5)) {
            if (e == player) continue;
            e.knockback(1.3, center.x - e.position().x, center.z - e.position().z);
        }
    }

    // 3. Освящение: зона, где нежить горит
    private static void consecration(ServerLevel level, Player player) {
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1f, 0.8f);
        for (int t = 0; t < 16; t++) {
            schedule(level, t * 10, () -> {
                Vec3 center = player.position();
                ringParticles(level, ParticleTypes.END_ROD, center, 5, 20, 0.5);
                for (LivingEntity e : targetsAround(level, player, center, 5.5)) {
                    if (e == player) continue;
                    if (e.getType().is(EntityTypeTags.UNDEAD)) {
                        e.setSecondsOnFire(2);
                        e.hurt(player.damageSources().magic(), 2f);
                    }
                }
            });
        }
    }
}
