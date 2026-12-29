package com.aftermath;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Aftermath.ID)
public class Aftermath {
    public static final String ID = "aftermath";

    public Aftermath(IEventBus bus) {
        ModItems.ITEMS.register(bus);
        ModItems.TABS.register(bus);
        ModEntities.ENTITIES.register(bus);
        bus.addListener(ModEntities::attributes);
        bus.addListener(ModEntities::spawnPlacements);
    }
}
