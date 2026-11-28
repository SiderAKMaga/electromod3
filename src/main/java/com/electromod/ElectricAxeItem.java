package com.electromod;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;

public class ElectricAxeItem extends AxeItem {
    public ElectricAxeItem(ToolMaterial material, Item.Settings settings) {
        super(material, settings);
    }

    @Override
    public boolean postMine(ItemStack stack, World world, BlockState state, BlockPos pos, LivingEntity miner) {
        boolean result = super.postMine(stack, world, state, pos, miner);
        // Бонус к дереву: 50% шанс получить ещё одно бревно
        if (!world.isClient && state.isIn(BlockTags.LOGS) && world.random.nextFloat() < 0.5F) {
            Block.dropStack(world, pos, new ItemStack(state.getBlock()));
        }
        return result;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("item.electromod.electric_axe.tooltip").formatted(Formatting.DARK_PURPLE));
        super.appendTooltip(stack, context, tooltip, type);
    }
}
