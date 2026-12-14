package net.dravigen.creative_plus.mixin;

import btw.block.blocks.StokedFireBlock;
import net.dravigen.creative_plus.api.CreativePlusAdditions;
import net.minecraft.src.Block;
import net.minecraft.src.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(StokedFireBlock.class)
public abstract class StokedFireBlockMx {
	@Redirect(method = "updateTick", at = @At(value = "INVOKE", target = "Lbtw/block/blocks/StokedFireBlock;validateState(Lnet/minecraft/src/World;III)Z"))
	private boolean validateState(StokedFireBlock instance, World world, int i, int j, int k) {
		if (world.getBlockId(i, j - 1, k) == CreativePlusAdditions.cHibachiBlock.blockID) {
			if (world.getBlockId(i, j + 1, k) != Block.fire.blockID &&
					(world.isAirBlock(i, j + 1, k) || this.canIncinerateBlock(world, i, j + 1, k))) {
				world.playSoundEffect((double) i + 0.5,
									  (double) j + 0.5,
									  (double) k + 0.5,
									  "mob.ghast.fireball",
									  1.0f,
									  world.rand.nextFloat() * 0.4f + 1.0f);
				world.setBlockWithNotify(i, j + 1, k, Block.fire.blockID);
			}
			
			return true;
		}
		
		return instance.validateState(world, i, j, k);
	}
	
	@Redirect(method = "updateTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/World;setBlockMetadata(IIII)Z"))
	private boolean preventHigherMetaForStokedFire(World world, int i, int j, int k, int iMetadata) {
		if (world.getBlockId(i, j - 1, k) == CreativePlusAdditions.cHibachiBlock.blockID) {
			return false;
		}
		
		return world.setBlockMetadata(i, j, k, iMetadata);
	}
	
	@Unique
	private boolean canIncinerateBlock(World world, int i, int j, int k) {
		Block targetBlock = Block.blocksList[world.getBlockId(i, j, k)];
		return targetBlock == null || targetBlock.getCanBlockBeIncinerated(world, i, j, k);
	}
}
