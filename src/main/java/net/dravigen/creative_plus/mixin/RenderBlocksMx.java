package net.dravigen.creative_plus.mixin;

import net.dravigen.creative_plus.blocks.CDispenserBlock;
import net.minecraft.src.Block;
import net.minecraft.src.RenderBlocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(RenderBlocks.class)
public abstract class RenderBlocksMx {
	@ModifyVariable(method = "renderBlockAsItemVanilla", at = @At("HEAD"), argsOnly = true)
	private int injected(int par2, Block block) {
		if (block instanceof CDispenserBlock) {
			return 3;
		}
		else return par2;
	}
}
