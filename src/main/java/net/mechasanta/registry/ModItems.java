package net.mechasanta.registry;

import java.util.function.Function;

import net.mechasanta.MechaSantaMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

public final class ModItems {
    private ModItems() {}

    /** Предметы-«скины» снарядов: ими рисуются летящие пули и ракеты. */
    public static final Item MECHA_BULLET = register(
            "mecha_bullet", Item::new, new Item.Properties().stacksTo(64));
    public static final Item MECHA_ROCKET = register(
            "mecha_rocket", Item::new, new Item.Properties().stacksTo(16));

    /** Награда за босса: маленькая статуэтка Мехосанты. */
    public static final Item MECHA_SANTA_FIGURINE = register(
            "mecha_santa_figurine", Item::new, new Item.Properties().stacksTo(1));

    public static final Item MECHA_SANTA_SPAWN_EGG = register(
            "mecha_santa_spawn_egg", SpawnEggItem::new,
            new Item.Properties().spawnEgg(ModEntities.MECHA_SANTA));

    private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, MechaSantaMod.id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
    }

    public static void init() {}
}
