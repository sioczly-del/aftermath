package com.aftermath;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Aftermath.ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Aftermath.ID);

    public static final DeferredItem<Item> AMMO_9MM = ITEMS.registerItem("ammo_9mm", Item::new);
    public static final DeferredItem<Item> AMMO_556 = ITEMS.registerItem("ammo_556", Item::new);
    public static final DeferredItem<Item> AMMO_308 = ITEMS.registerItem("ammo_308", Item::new);
    public static final DeferredItem<Item> SHELL = ITEMS.registerItem("shotgun_shell", Item::new);

    // magazine size, damage per pellet, pellets, cooldown ticks, spread, range
    public static final DeferredItem<GunItem> PISTOL = ITEMS.registerItem("pistol",
            p -> new GunItem(p.durability(12), AMMO_9MM, 6, 1, 8, 0.015, 48));
    public static final DeferredItem<GunItem> SMG = ITEMS.registerItem("smg",
            p -> new GunItem(p.durability(30), AMMO_9MM, 4, 1, 3, 0.05, 40));
    public static final DeferredItem<GunItem> ASSAULT_RIFLE = ITEMS.registerItem("assault_rifle",
            p -> new GunItem(p.durability(30), AMMO_556, 7, 1, 4, 0.025, 64));
    public static final DeferredItem<GunItem> SHOTGUN = ITEMS.registerItem("shotgun",
            p -> new GunItem(p.durability(6), SHELL, 3, 8, 22, 0.09, 24));
    public static final DeferredItem<GunItem> RIFLE = ITEMS.registerItem("rifle",
            p -> new GunItem(p.durability(5), AMMO_308, 18, 1, 30, 0.002, 96));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.aftermath"))
                    .icon(() -> new ItemStack(PISTOL.get()))
                    .displayItems((params, output) -> ITEMS.getEntries().forEach(e -> output.accept(e.get())))
                    .build());
}
