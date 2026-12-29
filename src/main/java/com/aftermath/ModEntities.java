package com.aftermath;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(Aftermath.ID);

    public static final DeferredHolder<EntityType<?>, EntityType<Zombie>> NORMAL_ZOMBIE =
            ENTITIES.registerEntityType("normal_zombie", Zombie::new, MobCategory.MONSTER,
                    b -> b.sized(0.6F, 1.95F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<ShadowZombie>> SHADOW_ZOMBIE =
            ENTITIES.registerEntityType("shadow_zombie", ShadowZombie::new, MobCategory.MONSTER,
                    b -> b.sized(0.6F, 1.95F).clientTrackingRange(8));

    static void attributes(EntityAttributeCreationEvent event) {
        event.put(NORMAL_ZOMBIE.get(), Zombie.createAttributes().build());
        event.put(SHADOW_ZOMBIE.get(), Zombie.createAttributes()
                .add(Attributes.MAX_HEALTH, 30).add(Attributes.MOVEMENT_SPEED, 0.28).build());
    }

    static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        // Normal: common in the dark, about 1 in 20 attempts succeed in light.
        event.register(NORMAL_ZOMBIE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) ->
                        (level.getMaxLocalRawBrightness(pos) < 8 || random.nextInt(20) == 0)
                                && Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random),
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        // Shadow: dark places only.
        event.register(SHADOW_ZOMBIE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) ->
                        level.getMaxLocalRawBrightness(pos) < 5
                                && Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random),
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
}
