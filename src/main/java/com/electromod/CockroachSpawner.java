package com.electromod;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.Map;

/** Если еда лежит в сундуке дольше 10 игровых дней, рядом с сундуком появляются тараканы. */
public class CockroachSpawner {
    // 24000 тиков = 1 игровой день. Для проверки можно временно поставить маленькое число, например 600L
    private static final long FOOD_TIME = 10L * 24000L;
    private static final Map<String, Long> SINCE = new HashMap<>();

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(CockroachSpawner::tick);
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 200 != 0) return;
        for (ServerPlayerEntity player : world.getPlayers()) {
            BlockPos c = player.getBlockPos();
            for (BlockPos pos : BlockPos.iterate(c.add(-12, -6, -12), c.add(12, 6, 12))) {
                if (!world.getChunkManager().isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4)) continue;
                BlockState st = world.getBlockState(pos);
                if (!(st.getBlock() instanceof ChestBlock)) continue;
                if (!(world.getBlockEntity(pos) instanceof ChestBlockEntity chest)) continue;

                boolean food = false;
                for (int i = 0; i < chest.size(); i++) {
                    if (chest.getStack(i).contains(DataComponentTypes.FOOD)) { food = true; break; }
                }
                String key = world.getRegistryKey().getValue() + "@" + pos.asLong();
                if (!food) { SINCE.remove(key); continue; }

                long now = world.getTime();
                Long since = SINCE.putIfAbsent(key, now);
                if (since == null) continue;
                if (now - since >= FOOD_TIME) {
                    SINCE.put(key, now);
                    int count = 2 + world.random.nextInt(2);
                    for (int i = 0; i < count; i++) {
                        CockroachEntity r = ModEntities.COCKROACH.create(world);
                        if (r == null) continue;
                        r.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5,
                                world.random.nextFloat() * 360F, 0F);
                        world.spawnEntity(r);
                    }
                }
            }
        }
    }
}
