package net.mechasanta.registry;

import net.mechasanta.MechaSantaMod;
import net.mechasanta.entity.MechaBullet;
import net.mechasanta.entity.MechaRocket;
import net.mechasanta.entity.MechaSanta;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
    private ModEntities() {}

    public static final EntityType<MechaSanta> MECHA_SANTA = register(
            "mecha_santa",
            EntityType.Builder.<MechaSanta>of(MechaSanta::new, MobCategory.MONSTER)
                    // Большой: 2.2 x 3.4 блока (визер 0.9 x 3.5).
                    .sized(2.2F, 3.4F)
                    .clientTrackingRange(10)
    );

    public static final EntityType<MechaBullet> MECHA_BULLET = register(
            "mecha_bullet",
            EntityType.Builder.<MechaBullet>of(MechaBullet::new, MobCategory.MISC)
                    .sized(0.2F, 0.2F)
                    .clientTrackingRange(4)
                    .updateInterval(2)
    );

    public static final EntityType<MechaRocket> MECHA_ROCKET = register(
            "mecha_rocket",
            EntityType.Builder.<MechaRocket>of(MechaRocket::new, MobCategory.MISC)
                    .sized(0.35F, 0.35F)
                    .clientTrackingRange(6)
                    .updateInterval(2)
    );

    private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, MechaSantaMod.id(name));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }

    /** Вызов нужен, чтобы статические поля инициализировались в нужный момент. */
    public static void init() {}
}
