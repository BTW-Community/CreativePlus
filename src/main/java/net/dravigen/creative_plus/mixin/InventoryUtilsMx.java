package net.dravigen.creative_plus.mixin;

import api.inventory.InventoryUtils;
import net.dravigen.creative_plus.interfaces.ICreativeInventory;
import net.minecraft.src.IInventory;
import net.minecraft.src.ItemStack;
import net.minecraft.src.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InventoryUtils.class)
public abstract class InventoryUtilsMx {
	@Inject(method = "attemptToPlaceInEmptySlotInSlotRange", at = @At("HEAD"), cancellable = true)
	private static void preventInputStackForCreativeInventory(IInventory inventory, ItemStack stack, int iMinSlotIndex,
			int iMaxSlotIndex, CallbackInfoReturnable<Boolean> cir) {
		if (inventory instanceof ICreativeInventory creativeInventory) {
			cir.setReturnValue(creativeInventory.deleteInputItem());
		}
	}
	
	@Inject(method = "ejectInventoryContents", at = @At("HEAD"), cancellable = true)
	private static void preventInventoryContentsEjection(World world, int i, int j, int k, IInventory inventory,
			CallbackInfo ci) {
		if (inventory instanceof ICreativeInventory) {
			ci.cancel();
		}
	}
}
