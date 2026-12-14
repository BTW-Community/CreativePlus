package net.dravigen.creative_plus.tileEntities;

import btw.block.tileentity.dispenser.BlockDispenserTileEntity;
import net.dravigen.creative_plus.interfaces.ICreativeInventory;

public class CBlockDispenserTileEntity extends BlockDispenserTileEntity implements ICreativeInventory {
	@Override
	public void onDispenseCurrentSlot() {
		int iTempSlot = this.findNextValidSlotIndex(this.nextSlotIndexToDispense);
		this.nextSlotIndexToDispense = Math.max(iTempSlot, 0);
	}
}
