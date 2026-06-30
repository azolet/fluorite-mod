package it.argo.mc.mixin;

import it.argo.mc.ai.FluoriteAttractionGoal;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobEntity.class)
public abstract class HostileEntityMixin {

    @Shadow
    protected GoalSelector goalSelector;

    @Inject(method = "<init>", at = @At("TAIL"))
    protected void onInit(EntityType<? extends MobEntity> entityType, World world, CallbackInfo ci) {
        if ((Object) this instanceof HostileEntity) {
            // High priority goal (0 or 1) so it overrides following players
            this.goalSelector.add(1, new FluoriteAttractionGoal((HostileEntity) (Object) this, 1.2, 32));
        }
    }
}
