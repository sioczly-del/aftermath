package com.aftermath;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Hitscan gun. All logic runs on the server. Item damage = rounds used, so the bar shows ammo. */
public class GunItem extends Item {
    private final Supplier<? extends Item> ammo;
    private final float damage;
    private final int pellets, cooldown;
    private final double spread, range;

    public GunItem(Properties props, Supplier<? extends Item> ammo, float damage, int pellets,
                   int cooldown, double spread, double range) {
        super(props);
        this.ammo = ammo;
        this.damage = damage;
        this.pellets = pellets;
        this.cooldown = cooldown;
        this.spread = spread;
        this.range = range;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack gun = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(gun)) return InteractionResult.FAIL;
        if (!(level instanceof ServerLevel server)) return InteractionResult.CONSUME;

        boolean empty = gun.getDamageValue() >= gun.getMaxDamage();
        // Sneak + use, or an empty magazine, reloads.
        if (empty || (player.isShiftKeyDown() && gun.getDamageValue() > 0)) {
            int loaded = reload(player, gun);
            sound(server, player, loaded > 0 ? SoundEvents.IRON_TRAPDOOR_CLOSE : SoundEvents.DISPENSER_FAIL);
            player.getCooldowns().addCooldown(gun, loaded > 0 ? 30 : 10);
            return InteractionResult.CONSUME;
        }

        fire(server, player);
        if (!player.hasInfiniteMaterials()) gun.setDamageValue(gun.getDamageValue() + 1);
        player.getCooldowns().addCooldown(gun, cooldown);
        return InteractionResult.CONSUME;
    }

    private int reload(Player player, ItemStack gun) {
        int needed = gun.getDamageValue();
        int loaded = 0;
        for (int i = 0; i < player.getInventory().getContainerSize() && loaded < needed; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.getItem() == ammo.get()) {
                int take = Math.min(stack.getCount(), needed - loaded);
                stack.shrink(take);
                loaded += take;
            }
        }
        gun.setDamageValue(needed - loaded);
        return loaded;
    }

    private void fire(ServerLevel level, Player player) {
        Vec3 start = player.getEyePosition();
        Map<LivingEntity, Float> hits = new HashMap<>();
        for (int p = 0; p < pellets; p++) {
            var r = player.getRandom();
            Vec3 dir = player.getViewVector(1.0F)
                    .add(r.nextGaussian() * spread, r.nextGaussian() * spread, r.nextGaussian() * spread)
                    .normalize();
            HitResult wall = level.clip(new ClipContext(start, start.add(dir.scale(range)),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            Vec3 end = wall.getLocation();
            LivingEntity target = null;
            double best = start.distanceToSqr(end);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(start, end).inflate(1),
                    e -> e != player && e.isAlive() && !e.isSpectator())) {
                var point = e.getBoundingBox().inflate(0.1).clip(start, end);
                if (point.isPresent() && start.distanceToSqr(point.get()) < best) {
                    best = start.distanceToSqr(point.get());
                    target = e;
                }
            }
            if (target != null) hits.merge(target, damage, Float::sum);
            Vec3 impact = target != null ? start.add(dir.scale(Math.sqrt(best))) : end;
            level.sendParticles(ParticleTypes.SMOKE, impact.x, impact.y, impact.z, 2, 0.02, 0.02, 0.02, 0.0);
        }
        // Add up shotgun pellets so invulnerability frames don't discard them.
        hits.forEach((e, total) -> e.hurtServer(level, level.damageSources().playerAttack(player), total));
        sound(level, player, SoundEvents.FIREWORK_ROCKET_BLAST);
    }

    private static void sound(ServerLevel level, Player player, net.minecraft.sounds.SoundEvent sound) {
        level.playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);
    }
}
