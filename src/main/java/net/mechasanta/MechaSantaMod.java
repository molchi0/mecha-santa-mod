package net.mechasanta;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.mechasanta.entity.MechaSanta;
import net.mechasanta.registry.ModEntities;
import net.mechasanta.registry.ModItems;
import net.minecraft.resources.Identifier;

public class MechaSantaMod implements ModInitializer {
    public static final String MOD_ID = "mecha_santa";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        // Порядок важен: предметы ссылаются на сущности.
        ModEntities.init();
        ModItems.init();

        FabricDefaultAttributeRegistry.register(ModEntities.MECHA_SANTA, MechaSanta.createAttributes());

        // Босс сам не появляется: спавна по биомам нет. Только /summon или яйцо призыва.
    }
}
