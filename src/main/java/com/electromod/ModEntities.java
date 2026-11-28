package com.electromod;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModEntities {
    public static final EntityType<CockroachEntity> COCKROACH = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(ElectroMod.MOD_ID, "cockroach"),
            EntityType.Builder.create(CockroachEntity::new, SpawnGroup.CREATURE)
                    .dimensions(0.5F, 0.3F)
                    .build("cockroach"));

    public static void register() {
        FabricDefaultAttributeRegistry.register(COCKROACH, CockroachEntity.createAttributes());
    }
}
