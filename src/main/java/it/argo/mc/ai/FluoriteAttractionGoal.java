package it.argo.mc.ai;

import it.argo.mc.FluoriteMod;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.math.BlockPos;

import java.util.EnumSet;

public class FluoriteAttractionGoal extends Goal {
    private final HostileEntity mob;
    private final double speed;
    private final int searchRange;
    private BlockPos targetBlock = null;
    private int searchCooldown = 0;

    public FluoriteAttractionGoal(HostileEntity mob, double speed, int searchRange) {
        this.mob = mob;
        this.speed = speed;
        this.searchRange = searchRange;
        this.setControls(EnumSet.of(Goal.Control.MOVE, Goal.Control.LOOK));
    }

    @Override
    public boolean canStart() {
        if (this.searchCooldown > 0) {
            this.searchCooldown--;
            return false;
        }
        // Search every 2-3 seconds to reduce lag
        this.searchCooldown = 40 + this.mob.getRandom().nextInt(20);

        this.targetBlock = this.findFluoriteBlock(); System.out.println("Fluorite Goal canStart checked. targetBlock = " + this.targetBlock);
        return this.targetBlock != null;
    }

    @Override
    public boolean shouldContinue() {
        return this.targetBlock != null 
            && this.mob.getEntityWorld().getBlockState(this.targetBlock).isOf(FluoriteMod.PURE_FLUORITE_BLOCK) 
            && this.mob.squaredDistanceTo(this.targetBlock.toCenterPos()) < (this.searchRange * this.searchRange);
    }

    @Override
    public void start() {
        this.mob.setTarget(null);
        this.mob.getNavigation().startMovingTo(this.targetBlock.getX() + 0.5, this.targetBlock.getY() + 1.0, this.targetBlock.getZ() + 0.5, this.speed);
    }

    @Override
    public void tick() {
        if (this.targetBlock == null) return;

        // Clear player target so they don't get angry
        if (this.mob.getTarget() != null) {
            this.mob.setTarget(null);
        }

        double sqDist = this.mob.squaredDistanceTo(this.targetBlock.toCenterPos());
        if (sqDist > 4.0) {
            // Keep navigating to it
            if (this.mob.getNavigation().isIdle() || this.mob.age % 20 == 0) {
                this.mob.getNavigation().startMovingTo(this.targetBlock.getX() + 0.5, this.targetBlock.getY() + 1.0, this.targetBlock.getZ() + 0.5, this.speed);
            }
        } else {
            // Reached - stop and stare
            this.mob.getNavigation().stop();
            this.mob.getLookControl().lookAt(this.targetBlock.getX() + 0.5, this.targetBlock.getY() + 0.5, this.targetBlock.getZ() + 0.5, 10.0F, (float)this.mob.getMaxLookPitchChange());
        }
    }

    @Override
    public void stop() {
        this.targetBlock = null;
        this.mob.getNavigation().stop();
    }

    private BlockPos findFluoriteBlock() {
        BlockPos mobPos = this.mob.getBlockPos();
        // Limit search to a 16 radius area for performance
        int r = Math.min(this.searchRange, 16); 
        
        BlockPos closestPos = null;
        double closestDist = Double.MAX_VALUE;

        for (BlockPos pos : BlockPos.iterate(mobPos.add(-r, -r, -r), mobPos.add(r, r, r))) {
            if (this.mob.getEntityWorld().getBlockState(pos).isOf(FluoriteMod.PURE_FLUORITE_BLOCK)) {
                double dist = pos.getSquaredDistance(mobPos);
                if (dist < closestDist) {
                    closestDist = dist;
                    closestPos = pos.toImmutable();
                }
            }
        }
        return closestPos;
    }
}

