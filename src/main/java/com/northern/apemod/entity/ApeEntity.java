package com.northern.apemod.entity;

import com.northern.apemod.ApeMod;
import net.minecraft.block.BlockState;
import net.minecraft.block.LeavesBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

public class ApeEntity extends PathAwareEntity implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private BlockPos targetTree = null;
    private int searchCooldown = 0;
    private boolean isClimbingTree = false;
    private Entity attacker = null;
    private int fleeTicks = 0;

    public ApeEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
        super(entityType, world);
    }

    public static DefaultAttributeContainer.Builder createApeAttributes() {
        return MobEntity.createMobAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3)
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 4.0)
            .add(EntityAttributes.GENERIC_FALL_DAMAGE_MULTIPLIER, 0.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(4, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
        this.goalSelector.add(5, new LookAroundGoal(this));
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean damaged = super.damage(source, amount);
        if (damaged && !this.getWorld().isClient && source.getAttacker() != null) {
            this.attacker = source.getAttacker();
            this.fleeTicks = 120;
            // Jump away if on tree
            if (isClimbingTree) {
                double dx = this.getX() - attacker.getX();
                double dz = this.getZ() - attacker.getZ();
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist > 0) { dx /= dist; dz /= dist; }
                this.setVelocity(dx * 0.7, 0.5, dz * 0.7);
                isClimbingTree = false;
                targetTree = null;
            }
        }
        return damaged;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) return;

        BlockPos pos = this.getBlockPos();

        // FLEE MODE
        if (fleeTicks > 0) {
            fleeTicks--;
            if (attacker != null && attacker.isAlive() && this.isOnGround()) {
                double dx = this.getX() - attacker.getX();
                double dz = this.getZ() - attacker.getZ();
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist > 0) { dx /= dist; dz /= dist; }
                this.getNavigation().startMovingTo(this.getX() + dx * 20, this.getY(), this.getZ() + dz * 20, 1.4);
            }
            if (fleeTicks == 0) {
                attacker = null;
                targetTree = null;
            }
            return;
        }

        // Check if touching a log block - if so, ALWAYS climb
        boolean touchingLog = isNextToLog(pos);

        if (touchingLog) {
            // CLIMB MODE - stop pathfinding and go up
            isClimbingTree = true;
            this.getNavigation().stop();

            // Break leaves above
            breakLeavesAround(pos);

            // Check if there's more tree above
            boolean hasLogAbove = hasLogAbove(pos);

            if (hasLogAbove) {
                // Keep climbing UP - find the log and move toward it
                BlockPos logAbove = getLogAbove(pos);
                if (logAbove != null) {
                    double dx = (logAbove.getX() + 0.5) - this.getX();
                    double dz = (logAbove.getZ() + 0.5) - this.getZ();
                    double dist = Math.sqrt(dx * dx + dz * dz);
                    double moveX = 0, moveZ = 0;
                    if (dist > 0.1) {
                        moveX = (dx / dist) * 0.15;
                        moveZ = (dz / dist) * 0.15;
                    }
                    this.setVelocity(moveX, 0.25, moveZ);
                } else {
                    this.setVelocity(0, 0.25, 0);
                }
            } else {
                // At the top - stay for a bit then jump off
                this.setVelocity(0, 0, 0);
                if (this.random.nextInt(80) < 2) {
                    // Jump off
                    double angle = this.random.nextDouble() * Math.PI * 2;
                    this.setVelocity(Math.cos(angle) * 0.6, 0.5, Math.sin(angle) * 0.6);
                    isClimbingTree = false;
                    targetTree = null;
                }
            }
            return;
        }

        // NOT CLIMBING - look for trees or walk to one
        isClimbingTree = false;

        // Search for tree
        if (searchCooldown > 0) {
            searchCooldown--;
        } else {
            targetTree = findNearbyLog();
            searchCooldown = 40;
        }

        // Walk toward tree
        if (targetTree != null) {
            double distSq = this.squaredDistanceTo(targetTree.getX() + 0.5, this.getY(), targetTree.getZ() + 0.5);
            if (distSq > 2.5) {
                if (this.getNavigation().isIdle()) {
                    this.getNavigation().startMovingTo(targetTree.getX() + 0.5, targetTree.getY(), targetTree.getZ() + 0.5, 1.0);
                }
            }
        } else {
            // Wander randomly
            if (this.getNavigation().isIdle() && this.random.nextInt(60) == 0) {
                double x = this.getX() + (this.random.nextDouble() - 0.5) * 16;
                double z = this.getZ() + (this.random.nextDouble() - 0.5) * 16;
                this.getNavigation().startMovingTo(x, this.getY(), z, 0.8);
            }
        }
    }

    private boolean isNextToLog(BlockPos pos) {
        return isLogBlock(pos.north()) || isLogBlock(pos.south()) ||
               isLogBlock(pos.east()) || isLogBlock(pos.west()) ||
               isLogBlock(pos.down().north()) || isLogBlock(pos.down().south()) ||
               isLogBlock(pos.down().east()) || isLogBlock(pos.down().west());
    }

    private boolean hasLogAbove(BlockPos pos) {
        return getLogAbove(pos) != null;
    }

    private BlockPos getLogAbove(BlockPos pos) {
        for (int y = 1; y <= 3; y++) {
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    BlockPos check = pos.add(x, y, z);
                    if (isLogBlock(check)) return check;
                }
            }
        }
        return null;
    }

    private BlockPos findNearbyLog() {
        BlockPos myPos = this.getBlockPos();
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;

        for (int x = -16; x <= 16; x++) {
            for (int z = -16; z <= 16; z++) {
                for (int y = -2; y <= 6; y++) {
                    BlockPos check = myPos.add(x, y, z);
                    if (isLogBlock(check)) {
                        double dist = myPos.getSquaredDistance(check);
                        if (dist > 4 && dist < bestDist) {
                            bestDist = dist;
                            best = check;
                        }
                    }
                }
            }
        }
        return best;
    }

    private boolean isLogBlock(BlockPos pos) {
        return this.getWorld().getBlockState(pos).isIn(BlockTags.LOGS);
    }

    private void breakLeavesAround(BlockPos pos) {
        for (int x = -1; x <= 1; x++) {
            for (int y = 0; y <= 2; y++) {
                for (int z = -1; z <= 1; z++) {
                    BlockPos check = pos.add(x, y, z);
                    BlockState state = this.getWorld().getBlockState(check);
                    if (state.getBlock() instanceof LeavesBlock || state.isIn(BlockTags.LEAVES)) {
                        this.getWorld().breakBlock(check, true, this);
                    }
                }
            }
        }
    }

    @Override
    public boolean isClimbing() {
        return isClimbingTree;
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
        return false;
    }

    @Override
    protected int computeFallDamage(float fallDistance, float damageMultiplier) {
        return 0;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 10, this::predicate));
    }

    private PlayState predicate(AnimationState<ApeEntity> state) {
        if (isClimbingTree || fleeTicks > 0 || state.isMoving()) {
            state.getController().setAnimation(RawAnimation.begin().then("animation.ape.walk", Animation.LoopType.LOOP));
            return PlayState.CONTINUE;
        }
        state.getController().setAnimation(RawAnimation.begin().then("animation.ape.idle", Animation.LoopType.LOOP));
        return PlayState.CONTINUE;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    protected void dropLoot(DamageSource damageSource, boolean causedByPlayer) {
        super.dropLoot(damageSource, causedByPlayer);

        // Drop 1-3 ape claws
        if (!this.getWorld().isClient) {
            int count = 1 + this.random.nextInt(3);
            ItemStack claws = new ItemStack(ApeMod.APE_CLAW, count);
            this.dropStack(claws);
        }
    }
}
