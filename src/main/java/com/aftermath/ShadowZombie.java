package com.aftermath;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.Level;

/** Will not attack anyone standing in light, and drops its target while lit itself. */
public class ShadowZombie extends Zombie {
    private static final int SAFE_LIGHT = 8;

    public ShadowZombie(EntityType<? extends ShadowZombie> type, Level level) {
        super(type, level);
    }

    private boolean lit(LivingEntity e) {
        return e.level().getMaxLocalRawBrightness(e.blockPosition()) >= SAFE_LIGHT;
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return !lit(this) && !lit(target) && super.canAttack(target);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        LivingEntity target = getTarget();
        if (target != null && tickCount % 5 == 0 && (lit(this) || lit(target))) {
            setTarget(null);
            getNavigation().stop();
        }
    }
}
