package com.electromod;

import net.minecraft.block.Block;
import net.minecraft.item.ToolMaterial;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;

public enum ModToolMaterial implements ToolMaterial {
    INSTANCE;

    @Override public int getDurability() { return 1800; }
    @Override public float getMiningSpeedMultiplier() { return 8.0F; }
    // Итоговый урон = 1 (рука) + 1 (кирка) + 3 = 5
    @Override public float getAttackDamage() { return 3.0F; }
    @Override public TagKey<Block> getInverseTag() { return BlockTags.INCORRECT_FOR_DIAMOND_TOOL; }
    @Override public int getEnchantability() { return 18; }
    @Override public Ingredient getRepairIngredient() { return Ingredient.ofItems(ModItems.ELECTRO_INGOT); }
}
