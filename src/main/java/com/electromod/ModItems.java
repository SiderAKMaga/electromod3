package com.electromod;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public class ModItems {
    private static final ModToolMaterial MAT = ModToolMaterial.INSTANCE;

    public static final Item ELECTRO_INGOT = registerItem("electro_ingot", new Item(new Item.Settings()));
    public static final Item ELECTRO_CRYSTAL = registerItem("electro_crystal", new Item(new Item.Settings()));
    public static final Item MICROCHIP = registerItem("microchip", new Item(new Item.Settings()));
    public static final Item WIRE = registerItem("wire", new Item(new Item.Settings()));
    public static final Item RESISTOR = registerItem("resistor", new Item(new Item.Settings()));
    public static final Item TRANSISTOR = registerItem("transistor", new Item(new Item.Settings()));
    public static final Item ENERGY_CELL = registerItem("energy_cell", new Item(new Item.Settings()));
    public static final Item STABILIZER = registerItem("stabilizer", new Item(new Item.Settings()));
    public static final Item PLASMA_CRYSTAL = registerItem("plasma_crystal", new Item(new Item.Settings().rarity(Rarity.RARE)));
    public static final Item COCKROACH = registerItem("cockroach", new Item(new Item.Settings()));

    public static final Item ELECTRIC_PICKAXE = registerItem("electric_pickaxe",
            new ElectricPickaxeItem(MAT, new Item.Settings()
                    .attributeModifiers(PickaxeItem.createAttributeModifiers(MAT, 1.0F, -2.8F))));
    public static final Item ELECTRIC_SHOVEL = registerItem("electric_shovel",
            new ElectricShovelItem(MAT, new Item.Settings()
                    .attributeModifiers(ShovelItem.createAttributeModifiers(MAT, 1.5F, -3.0F))));
    public static final Item ELECTRIC_AXE = registerItem("electric_axe",
            new ElectricAxeItem(MAT, new Item.Settings()
                    .attributeModifiers(AxeItem.createAttributeModifiers(MAT, 5.0F, -3.0F))));
    // Алмазный меч = 7 урона, наш = 10.5 (+50%)
    public static final Item ELECTRIC_SWORD = registerItem("electric_sword",
            new ElectricSwordItem(MAT, new Item.Settings()
                    .attributeModifiers(SwordItem.createAttributeModifiers(MAT, 6.5F, -2.4F))));
    public static final Item ELECTRIC_GUN = registerItem("electric_gun",
            new ElectricGunItem(new Item.Settings().maxCount(1).rarity(Rarity.EPIC)));

    public static final Item COCKROACH_SPAWN_EGG = registerItem("cockroach_spawn_egg",
            new SpawnEggItem(ModEntities.COCKROACH, 0x5A3418, 0x1A1A1A, new Item.Settings()));

    private static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(ElectroMod.MOD_ID, name), item);
    }

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(e -> {
            e.add(ELECTRO_INGOT); e.add(ELECTRO_CRYSTAL); e.add(MICROCHIP); e.add(WIRE);
            e.add(RESISTOR); e.add(TRANSISTOR); e.add(ENERGY_CELL); e.add(STABILIZER);
            e.add(PLASMA_CRYSTAL); e.add(COCKROACH);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(e -> {
            e.add(ELECTRIC_PICKAXE); e.add(ELECTRIC_SHOVEL); e.add(ELECTRIC_AXE);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(e -> {
            e.add(ELECTRIC_SWORD); e.add(ELECTRIC_GUN);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.NATURAL).register(e -> e.add(ModBlocks.ELECTRO_ORE));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(e -> e.add(COCKROACH_SPAWN_EGG));
    }
}
