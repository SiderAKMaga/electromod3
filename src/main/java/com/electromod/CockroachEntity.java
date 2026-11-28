package com.electromod;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class CockroachEntity extends PathAwareEntity {
    private static final int[] MELODY = {12, 16, 19, 16, 14, 17, 21, 17, 12, 16, 19, 24, 21, 19, 16, 14};
    private int danceTicks = 0;

    public CockroachEntity(EntityType<? extends CockroachEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return PathAwareEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 6.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.32);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new WanderAroundFarGoal(this, 1.0));
        this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.add(4, new LookAroundGoal(this));
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (stack.contains(DataComponentTypes.FOOD)) {
            if (!getWorld().isClient) {
                if (!player.isCreative()) stack.decrement(1);
                danceTicks = 240;
            }
            return ActionResult.success(getWorld().isClient);
        }
        return super.interactMob(player, hand);
    }

    @Override
    public void tick() {
        super.tick();
        if (danceTicks > 0) {
            danceTicks--;
            getNavigation().stop();
            setYaw(getYaw() + 25.0F);
            setBodyYaw(getYaw());
            setHeadYaw(getYaw());
            if (!getWorld().isClient) {
                if (isOnGround() && danceTicks % 12 == 0) jump();
                if (danceTicks % 6 == 0) {
                    float pitch = (float) Math.pow(2.0, (MELODY[(danceTicks / 6) % MELODY.length] - 12) / 12.0);
                    getWorld().playSound(null, getBlockPos(), SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(),
                            SoundCategory.NEUTRAL, 1.0F, pitch);
                }
                if (danceTicks % 10 == 0) {
                    ((ServerWorld) getWorld()).spawnParticles(ParticleTypes.NOTE,
                            getX(), getY() + 0.6, getZ(), 1, 0.2, 0.2, 0.2, 1.0);
                }
            }
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_SILVERFISH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_SILVERFISH_DEATH;
    }
}
