package net.dravigen.creative_plus.mixin;

import net.dravigen.creative_plus.api.CreativePlusAdditions;
import net.minecraft.src.MobSpawnerBaseLogic;
import net.minecraft.src.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobSpawnerBaseLogic.class)
public abstract class MobSpawnerBaseLogicMx {
	@Shadow
	public abstract World getSpawnerWorld();
	
	@Shadow
	public abstract int getSpawnerX();
	
	@Shadow
	public abstract int getSpawnerY();
	
	@Shadow
	public abstract int getSpawnerZ();
	
	@Inject(method = "hasReachedSpawnCap", at = @At("HEAD"), cancellable = true)
	private void preventDecayForCreativeSpawner(CallbackInfoReturnable<Boolean> cir) {
		if (this.getSpawnerWorld().getBlockId(this.getSpawnerX(), this.getSpawnerY(), this.getSpawnerZ()) ==
				CreativePlusAdditions.cSpawnerBlock.blockID) {
			cir.setReturnValue(false);
		}
	}
	
	@Inject(method = "canRun", at = @At("HEAD"), cancellable = true)
	private void stopWhenPowered(CallbackInfoReturnable<Boolean> cir) {
		if (this.getSpawnerWorld().getBlockId(this.getSpawnerX(), this.getSpawnerY(), this.getSpawnerZ()) ==
				CreativePlusAdditions.cSpawnerBlock.blockID) {
			if (getSpawnerWorld().isBlockGettingPowered(this.getSpawnerX(), this.getSpawnerY(), this.getSpawnerZ())) {
				cir.setReturnValue(false);
			}
		}
	}
}
