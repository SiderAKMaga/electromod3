package com.electromod;

import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

import java.util.List;

public class ElectricGunItem extends Item {
    private static final double RANGE = 64.0;
    private static final float EXPLOSION_RADIUS = 7.0F;
    private static final float DIRECT_DAMAGE = 100.0F;

    public ElectricGunItem(Item.Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack gun = player.getStackInHand(hand);
        if (world.isClient) return TypedActionResult.success(gun);

        ItemStack cell = ItemStack.EMPTY;
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack s = player.getInventory().getStack(i);
            if (s.isOf(ModItems.ENERGY_CELL)) { cell = s; break; }
        }
        if (!player.isCreative() && cell.isEmpty()) {
            player.sendMessage(Text.translatable("item.electromod.electric_gun.no_energy"), true);
            return TypedActionResult.fail(gun);
        }

        ServerWorld sw = (ServerWorld) world;
        Vec3d start = player.getEyePos();
        Vec3d end = start.add(player.getRotationVec(1.0F).multiply(RANGE));
        BlockHitResult bh = world.raycast(new RaycastContext(start, end,
                RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, player));
        Vec3d hitPos = bh.getType() == HitResult.Type.MISS ? end : bh.getPos();

        EntityHitResult eh = ProjectileUtil.raycast(player, start, hitPos,
                new Box(start, hitPos).expand(1.0), e -> !e.isSpectator() && e.canHit(),
                start.squaredDistanceTo(hitPos));
        if (eh != null) {
            hitPos = eh.getPos();
            Entity target = eh.getEntity();
            target.damage(world.getDamageSources().playerAttack(player), DIRECT_DAMAGE);
        }

        // Луч
        Vec3d dir = hitPos.subtract(start);
        double len = dir.length();
        Vec3d step = dir.normalize().multiply(0.6);
        Vec3d p = start.add(step);
        for (double d = 0.6; d < len; d += 0.6) {
            sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 2, 0.05, 0.05, 0.05, 0.1);
            p = p.add(step);
        }

        world.createExplosion(player, hitPos.x, hitPos.y, hitPos.z, EXPLOSION_RADIUS, World.ExplosionSourceType.TNT);
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER,
                SoundCategory.PLAYERS, 1.0F, 1.6F);

        if (!player.isCreative()) cell.decrement(1);
        player.getItemCooldownManager().set(this, 80);
        return TypedActionResult.success(gun);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("item.electromod.electric_gun.tooltip").formatted(Formatting.DARK_PURPLE));
        tooltip.add(Text.translatable("item.electromod.electric_gun.tooltip2").formatted(Formatting.GRAY));
        super.appendTooltip(stack, context, tooltip, type);
    }
}
