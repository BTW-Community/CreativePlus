package net.dravigen.creative_plus.tileEntities;

import api.item.util.ItemUtils;
import api.world.BlockPos;
import btw.block.BTWBlocks;
import btw.block.tileentity.LoomTileEntity;
import btw.crafting.manager.LoomCraftingManager;
import btw.util.BTWSounds;
import net.dravigen.creative_plus.api.CreativePlusAdditions;
import net.dravigen.creative_plus.interfaces.ICreativeInventory;
import net.minecraft.src.Direction;
import net.minecraft.src.Facing;
import net.minecraft.src.ItemStack;
import net.minecraft.src.TileEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CLoomTileEntity extends LoomTileEntity implements ICreativeInventory {
	@Override
	public void updateEntity() {
		if (this.worldObj.isRemote) {
			return;
		}
		
		if (!this.isMechPowerOn()) {
			return;
		}
		
		if (this.getController() != this) {
			return;
		}
		
		Optional<List<ItemStack>> result = this.getProcessingResult();
		boolean wasProcessing = this.isProcessing;
		
		if (result.isEmpty()) {
			this.isProcessing = false;
			
			if (wasProcessing) {
				this.updateConnectedLooms();
			}
			
			return;
		}
		
		this.isProcessing = true;
		
		if (!wasProcessing) {
			this.updateConnectedLooms();
		}
		
		if (this.processCounter < 200) {
			if (this.processCounter % 25 == 0) {
				this.worldObj.playSoundEffect((double) this.xCoord + 0.5,
											  (double) this.yCoord + 0.5,
											  (double) this.zCoord + 0.5,
											  BTWSounds.LOOM_WORKING.sound(),
											  0.15f,
											  this.worldObj.rand.nextFloat() * 0.2f + 0.4f);
				this.updateConnectedLooms();
			}
			
			++this.processCounter;
			
			return;
		}
		
		int metadata = this.worldObj.getBlockMetadata(this.xCoord, this.yCoord, this.zCoord);
		int facing = BTWBlocks.loom.getFacing(metadata);
		
		for (ItemStack stack : result.get()) {
			int index = this.worldObj.rand.nextInt(this.getConnectedLooms().size());
			CLoomTileEntity loom2 = this.getConnectedLooms().get(index);
			ItemUtils.ejectStackFromBlockTowardsFacing(this.worldObj,
													   loom2.xCoord,
													   loom2.yCoord,
													   loom2.zCoord,
													   stack.copy(),
													   Facing.oppositeSide[facing]);
		}
		
		int index = this.getConnectedLooms().size() / 2;
		CLoomTileEntity loom3 = this.getConnectedLooms().get(index);
		this.worldObj.playSoundEffect((double) loom3.xCoord + 0.5,
									  (double) loom3.yCoord + 0.5,
									  (double) loom3.zCoord + 0.5,
									  BTWSounds.LOOM_FINISHED.sound(),
									  0.5f,
									  1.0f);
		this.processCounter = 0;
	}
	
	public Optional<List<ItemStack>> getProcessingResult() {
		LoomCraftingManager manager = LoomCraftingManager.getInstance();
		ArrayList<CLoomTileEntity> connectedLooms = this.getConnectedLooms();
		List<ItemStack> ingredientsList = connectedLooms.stream().map(loom -> loom.inventory).toList();
		ItemStack[] ingredients = ingredientsList.toArray(new ItemStack[0]);
		List<ItemStack> result = manager.getCraftingResult(ingredients);
		
		return Optional.ofNullable(result);
	}
	
	@Override
	public boolean isConnectedLeft() {
		int facing = BTWBlocks.loom.getFacing(this.worldObj.getBlockMetadata(this.xCoord, this.yCoord, this.zCoord));
		int direction = Direction.facingToDirection[facing];
		direction = Direction.rotateLeft[direction];
		return this.isConnectedToDirection(direction);
	}
	
	@Override
	public boolean isConnectedRight() {
		int facing = BTWBlocks.loom.getFacing(this.worldObj.getBlockMetadata(this.xCoord, this.yCoord, this.zCoord));
		int direction = Direction.facingToDirection[facing];
		direction = Direction.rotateRight[direction];
		return this.isConnectedToDirection(direction);
	}
	
	private void updateConnectedLooms() {
		for (CLoomTileEntity loom : this.getConnectedLooms()) {
			loom.isProcessing = this.isProcessing;
			loom.processCounter = this.processCounter;
			this.worldObj.scheduleBlockUpdate(loom.xCoord,
											  loom.yCoord,
											  loom.zCoord,
											  CreativePlusAdditions.cLoomBlock.blockID,
											  1);
		}
	}
	
	private boolean isConnectedToDirection(int direction) {
		BlockPos pos = new BlockPos(this.xCoord, this.yCoord, this.zCoord);
		int facing = Direction.directionToFacing[direction];
		pos.addFacingAsOffset(facing);
		TileEntity other = this.worldObj.getBlockTileEntity(pos.x, pos.y, pos.z);
		
		if (other instanceof CLoomTileEntity otherLoom) {
			return this.getConnectedLooms()
					.stream()
					.anyMatch(loom -> loom.xCoord == otherLoom.xCoord &&
							loom.yCoord == otherLoom.yCoord &&
							loom.zCoord == otherLoom.zCoord);
		}
		
		return false;
	}
	
	private ArrayList<CLoomTileEntity> getConnectedLooms() {
		ArrayList<CLoomTileEntity> loomList = new ArrayList<>();
		CLoomTileEntity controller = this.getController();
		
		if (controller == null) return loomList;
		
		loomList.add(controller);
		BlockPos controllerPos = new BlockPos(controller.xCoord, controller.yCoord, controller.zCoord);
		int facing = BTWBlocks.loom.getFacing(this.worldObj.getBlockMetadata(controllerPos.x,
																			 controllerPos.y,
																			 controllerPos.z));
		boolean isZ = facing == 2 || facing == 3;
		int offsetFacing = isZ ? 5 : 3;
		BlockPos newPos = controllerPos.copy();
		newPos.addFacingAsOffset(offsetFacing);
		int loomLength = 0;
		
		while (this.worldObj.getBlockId(newPos.x, newPos.y, newPos.z) == CreativePlusAdditions.cLoomBlock.blockID &&
				(this.worldObj.getBlockTileEntity(newPos.x,
												  newPos.y,
												  newPos.z)) instanceof CLoomTileEntity connectedLoom) {
			int newFacing = BTWBlocks.loom.getFacing(this.worldObj.getBlockMetadata(newPos.x, newPos.y, newPos.z));
			
			if (newFacing != facing || !connectedLoom.isMechPowerOn()) break;
			loomList.add(connectedLoom);
			
			if (++loomLength >= 16) break;
			
			newPos.addFacingAsOffset(offsetFacing);
		}
		
		return loomList;
	}
	
	private CLoomTileEntity getController() {
		BlockPos controllerPos = new BlockPos(this.xCoord, this.yCoord, this.zCoord);
		int facing = BTWBlocks.loom.getFacing(this.worldObj.getBlockMetadata(this.xCoord, this.yCoord, this.zCoord));
		boolean isZ = facing == 2 || facing == 3;
		int offsetFacing = isZ ? 4 : 2;
		BlockPos newPos = controllerPos.copy();
		newPos.addFacingAsOffset(offsetFacing);
		int loomLength = 0;
		
		while (this.worldObj.getBlockId(newPos.x, newPos.y, newPos.z) == CreativePlusAdditions.cLoomBlock.blockID &&
				(this.worldObj.getBlockTileEntity(newPos.x, newPos.y, newPos.z)) instanceof CLoomTileEntity newLoom) {
			int newFacing = BTWBlocks.loom.getFacing(this.worldObj.getBlockMetadata(newPos.x, newPos.y, newPos.z));
			if (newFacing != facing || !newLoom.isMechPowerOn()) break;
			controllerPos = newPos.copy();
			if (++loomLength >= 16) break;
			newPos.addFacingAsOffset(offsetFacing);
		}
		
		return this.worldObj.getBlockTileEntity(controllerPos.x,
												controllerPos.y,
												controllerPos.z) instanceof CLoomTileEntity cLoom ? cLoom : null;
	}
}
