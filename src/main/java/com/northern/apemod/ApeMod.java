package com.northern.apemod;

import com.northern.apemod.entity.ApeEntity;
import com.northern.apemod.item.PrimalAxeItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ApeMod implements ModInitializer {
    public static final String MOD_ID = "apemod";

    public static final EntityType<ApeEntity> APE = Registry.register(
        Registries.ENTITY_TYPE,
        Identifier.of(MOD_ID, "ape"),
        EntityType.Builder.create(ApeEntity::new, SpawnGroup.CREATURE)
            .dimensions(1.0f, 1.8f)
            .build("ape")
    );

    public static final Item APE_SPAWN_EGG = Registry.register(
        Registries.ITEM,
        Identifier.of(MOD_ID, "ape_spawn_egg"),
        new SpawnEggItem(APE, 0x5C4033, 0xFFD700, new Item.Settings())
    );

    public static final Item APE_CLAW = Registry.register(
        Registries.ITEM,
        Identifier.of(MOD_ID, "ape_claw"),
        new Item(new Item.Settings())
    );

    public static final Item PRIMAL_AXE = Registry.register(
        Registries.ITEM,
        Identifier.of(MOD_ID, "primal_axe"),
        new PrimalAxeItem(new Item.Settings())
    );

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(APE, ApeEntity.createApeAttributes());
    }
}
