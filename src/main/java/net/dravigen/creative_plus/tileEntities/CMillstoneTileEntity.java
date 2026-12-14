package net.dravigen.creative_plus.tileEntities;

import btw.block.BTWBlocks;
import btw.block.blocks.MillstoneBlock;
import btw.block.tileentity.MillstoneTileEntity;
import btw.crafting.manager.MillStoneCraftingManager;
import net.dravigen.creative_plus.interfaces.ICreativeInventory;
import net.minecraft.src.Block;
import net.minecraft.src.ItemStack;

import java.util.List;

public class CMillstoneTileEntity extends MillstoneTileEntity implements ICreativeInventory {
	@Override
	public void updateEntity() {
		if (!this.worldObj.isRemote) {
			int iBlockID = this.worldObj.getBlockId(this.xCoord, this.yCoord, this.zCoord);
			MillstoneBlock millStoneBlock = (MillstoneBlock) Block.blocksList[iBlockID];
			
			if (this.validateContentsOnUpdate) {
				this.validateContentsForGrinding(millStoneBlock);
			}
			
			if (this.containsIngredientsToGrind &&
					millStoneBlock.getIsMechanicalOn(this.worldObj, this.xCoord, this.yCoord, this.zCoord)) {
				++this.grindCounter;
				
				if (this.grindCounter >= 200) {
					this.grindContents();
					this.grindCounter = 0;
					this.validateContentsOnUpdate = true;
				}
				
				this.checkForNauseateNearbyPlayers(millStoneBlock);
			}
		}
	}
	
	private void grindContents() {
		List<ItemStack> outputList;
		
		if (this.stackMilling != null &&
				MillStoneCraftingManager.getInstance().hasRecipeForSingleIngredient(this.stackMilling) &&
				(outputList = MillStoneCraftingManager.getInstance().getCraftingResult(this.stackMilling)) != null) {
			if (this.stackMilling.itemID == BTWBlocks.companionCube.blockID && this.stackMilling.getItemDamage() == 0) {
				this.worldObj.playAuxSFX(2242, this.xCoord, this.yCoord, this.zCoord, 0);
			}
			
			for (ItemStack stack : outputList) {
				ItemStack groundStack = stack.copy();
				this.ejectStackOnMilled(groundStack);
			}
		}
	}
}
