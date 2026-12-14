package net.dravigen.creative_plus.mixin;

import btw.block.blocks.BlockDispenserBlock;
import net.dravigen.creative_plus.blocks.CBlockDispenserBlock;
import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;
import net.minecraft.src.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Item.class)
public abstract class ItemMx {
	@Redirect(method = "onItemUsedByBlockDispenser", at = @At(value = "INVOKE", target = "Lbtw/block/blocks/BlockDispenserBlock;spitOutItem(Lnet/minecraft/src/World;IIILnet/minecraft/src/ItemStack;)V"))
	private void replaceDispenserSpitByCustom(BlockDispenserBlock instance, World world, int i, int j, int k,
			ItemStack itemstack) {
		if (instance instanceof CBlockDispenserBlock dispenserBlock) {
			dispenserBlock.spitOutInventoryItem(world, i, j, k, itemstack);
		}
		else {
			instance.spitOutItem(world, i, j, k, itemstack);
		}
	}
}
