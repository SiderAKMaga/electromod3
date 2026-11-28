package com.electromod;

import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public final class AreaMining {
    private static boolean harvesting = false;

    private AreaMining() {}

    /** Ломает плоскость 3x3 вокруг сломанного блока. Shift - только один блок. */
    public static void mineArea(ItemStack stack, World world, BlockPos pos, LivingEntity miner) {
        if (world.isClient || harvesting || !(miner instanceof ServerPlayerEntity player) || player.isSneaking()) {
            return;
        }
        Direction.Axis axis;
        float pitch = player.getPitch();
        if (pitch > 55 || pitch < -55) axis = Direction.Axis.Y;
        else axis = player.getHorizontalFacing().getAxis();

        harvesting = true;
        try {
            for (int a = -1; a <= 1; a++) {
                for (int b = -1; b <= 1; b++) {
                    if (a == 0 && b == 0) continue;
                    if (stack.isEmpty()) return;
                    BlockPos target = switch (axis) {
                        case Y -> pos.add(a, 0, b);
                        case X -> pos.add(0, a, b);
                        case Z -> pos.add(a, b, 0);
                    };
                    BlockState s = world.getBlockState(target);
                    if (s.isAir() || s.getHardness(world, target) < 0) continue;
                    if (!stack.isSuitableFor(s)) continue;
                    player.interactionManager.tryBreakBlock(target);
                }
            }
        } finally {
            harvesting = false;
        }
    }
}
