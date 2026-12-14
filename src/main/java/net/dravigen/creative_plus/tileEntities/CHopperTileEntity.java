package net.dravigen.creative_plus.tileEntities;

import api.entity.mob.possession.PossessionSource;
import api.inventory.InventoryUtils;
import api.item.util.ItemUtils;
import api.world.WorldUtils;
import btw.block.BTWBlocks;
import btw.block.blocks.HopperBlock;
import btw.block.tileentity.HopperTileEntity;
import btw.item.BTWItems;
import net.dravigen.creative_plus.interfaces.ICreativeInventory;
import net.minecraft.src.*;

import java.util.List;

public class CHopperTileEntity extends HopperTileEntity implements ICreativeInventory {
	@Override
	public void updateEntity() {
		if (this.worldObj.isRemote) {
			return;
		}
		boolean bHopperOn = ((HopperBlock) BTWBlocks.hopper).isBlockOn(this.worldObj,
																	   this.xCoord,
																	   this.yCoord,
																	   this.zCoord);
		if (bHopperOn) {
			this.mechanicalPowerIndicator = 1;
			this.attemptToEjectXPFromInv();
			if (!this.outputBlocked) {
				++this.ejectCounter;
				if (this.ejectCounter >= 3) {
					this.attemptToEjectStackFromInv();
					this.ejectCounter = 0;
				}
			}
			else {
				this.ejectCounter = 0;
			}
		}
		else {
			this.mechanicalPowerIndicator = 0;
			this.ejectCounter = 0;
			this.hopperXPDropDelayCount = 0;
		}
		if (this.containedSoulCount > 0 && this.filterItemID == Block.slowSand.blockID) {
			int iBlockBelowID = this.worldObj.getBlockId(this.xCoord, this.yCoord - 1, this.zCoord);
			int iBlockBelowMetaData = this.worldObj.getBlockMetadata(this.xCoord, this.yCoord - 1, this.zCoord);
			if (bHopperOn && (iBlockBelowID != BTWBlocks.aestheticNonOpaque.blockID || iBlockBelowMetaData != 0)) {
				for (int i = 0; i < this.containedSoulCount; ++i) {
					if (this.worldObj.rand.nextInt(8) != 0) continue;
					EntityCreature.attemptToPossessCreaturesAroundBlock(this.worldObj,
																		this.xCoord,
																		this.yCoord,
																		this.zCoord,
																		1,
																		16,
																		new PossessionSource.HopperFiltering());
				}
			}
			if (this.containedSoulCount > 0) {
				if (bHopperOn && iBlockBelowID == BTWBlocks.aestheticNonOpaque.blockID && iBlockBelowMetaData == 0) {
					this.worldObj.setBlockWithNotify(this.xCoord, this.yCoord - 1, this.zCoord, 0);
					ItemStack newItemStack = new ItemStack(BTWItems.soulUrn.itemID, 1, 0);
					ItemUtils.ejectStackWithRandomOffset(this.worldObj,
														 this.xCoord,
														 this.yCoord - 1,
														 this.zCoord,
														 newItemStack);
				}
			}
		}
	}
	
	@Override
	public void attemptToEjectXPFromInv() {
		boolean bShouldResetEjectCount = true;
		if (this.filterItemID == Block.slowSand.blockID && this.containedXPCount > 0) {
			int iTargetI = this.xCoord;
			int iTargetJ = this.yCoord - 1;
			int iTargetK = this.zCoord;
			boolean bCanEjectIntoWorld = false;
			if (this.worldObj.isAirBlock(iTargetI, iTargetJ, iTargetK)) {
				bCanEjectIntoWorld = true;
			}
			else {
				int iTargetBlockID = this.worldObj.getBlockId(iTargetI, iTargetJ, iTargetK);
				if (iTargetBlockID == BTWBlocks.hopper.blockID) {
					bShouldResetEjectCount = this.attemptToEjectXPIntoHopper(iTargetI, iTargetJ, iTargetK);
				}
				else if (iTargetBlockID == BTWBlocks.dragonVessel.blockID) {
					bShouldResetEjectCount = this.attemptToEjectXPIntoArcaneVessel(iTargetI, iTargetJ, iTargetK);
				}
				else if (WorldUtils.isReplaceableBlock(this.worldObj, iTargetI, iTargetJ, iTargetK)) {
					bCanEjectIntoWorld = true;
				}
				else {
					Block targetBlock = Block.blocksList[iTargetBlockID];
					if (!targetBlock.blockMaterial.isSolid()) {
						bCanEjectIntoWorld = true;
					}
				}
			}
			if (bCanEjectIntoWorld) {
				if (this.hopperXPDropDelayCount <= 0) {
					this.ejectXPOrb(20);
				}
				else {
					bShouldResetEjectCount = false;
				}
			}
		}
		if (bShouldResetEjectCount) {
			this.resetXPEjectCount();
		}
		else {
			--this.hopperXPDropDelayCount;
		}
	}
	
	@Override
	public void incrementContainedSoulCount(int iNumSouls) {
		this.containedSoulCount = 1;
	}
	
	@Override
	public boolean attemptToSwallowXPOrb(World world, int i, int j, int k, EntityXPOrb entityXPOrb) {
		this.containedXPCount = 100;
		entityXPOrb.setDead();
		
		return true;
	}
	
	private void attemptToEjectStackFromInv() {
		int iStackIndex = InventoryUtils.getRandomOccupiedStackInRange(this, this.worldObj.rand, 0, 17);
		if (iStackIndex >= 0 && iStackIndex <= 17) {
			List list;
			int iNumItemsStored;
			ItemStack invStack = this.getStackInSlot(iStackIndex);
			int iEjectStackSize = 8 > invStack.stackSize ? invStack.stackSize : 8;
			ItemStack ejectStack = new ItemStack(invStack.itemID, iEjectStackSize, invStack.getItemDamage());
			InventoryUtils.copyEnchantments(ejectStack, invStack);
			int iTargetI = this.xCoord;
			int iTargetJ = this.yCoord - 1;
			int iTargetK = this.zCoord;
			boolean bEjectIntoWorld = false;
			if (this.worldObj.isAirBlock(iTargetI, iTargetJ, iTargetK)) {
				bEjectIntoWorld = true;
			}
			else if (WorldUtils.isReplaceableBlock(this.worldObj, iTargetI, iTargetJ, iTargetK)) {
				bEjectIntoWorld = true;
			}
			else {
				int iTargetBlockID = this.worldObj.getBlockId(iTargetI, iTargetJ, iTargetK);
				Block targetBlock = Block.blocksList[iTargetBlockID];
				if (targetBlock == null ||
						!targetBlock.doesBlockHopperEject(this.worldObj, iTargetI, iTargetJ, iTargetK)) {
					bEjectIntoWorld = true;
				}
				else if (targetBlock.doesBlockHopperInsert(this.worldObj, iTargetI, iTargetJ, iTargetK)) {
					this.outputBlocked = true;
				}
				else {
					TileEntity targetTileEntity = this.worldObj.getBlockTileEntity(iTargetI, iTargetJ, iTargetK);
					iNumItemsStored = 0;
					if (targetTileEntity != null && targetTileEntity instanceof IInventory) {
						int iMinSlotToAddTo = 0;
						int iMaxSlotToAddTo = ((IInventory) targetTileEntity).getSizeInventory() - 1;
						boolean canProcessStack = true;
						if (iTargetBlockID == Block.furnaceIdle.blockID ||
								iTargetBlockID == Block.furnaceBurning.blockID) {
							iMaxSlotToAddTo = 0;
						}
						else if (iTargetBlockID == BTWBlocks.crucible.blockID ||
								iTargetBlockID == BTWBlocks.cauldron.blockID) {
							iMaxSlotToAddTo = 8;
						}
						else if (iTargetBlockID == BTWBlocks.hopper.blockID) {
							iMaxSlotToAddTo = 8;
							int iTargetFilterID = ((HopperTileEntity) targetTileEntity).getFilterItem().itemID;
							if (iTargetFilterID > 0) {
								canProcessStack = false;
							}
						}
						if (canProcessStack) {
							boolean bFullStackDeposited = iTargetBlockID != Block.chest.blockID &&
																  iTargetBlockID != BTWBlocks.chest.blockID
														  ? InventoryUtils.addItemStackToInventoryInSlotRange((IInventory) targetTileEntity,
																											  ejectStack,
																											  iMinSlotToAddTo,
																											  iMaxSlotToAddTo)
														  : InventoryUtils.addItemStackToChest((TileEntityChest) targetTileEntity,
																							   ejectStack);
							iNumItemsStored = !bFullStackDeposited
											  ? iEjectStackSize - ejectStack.stackSize
											  : iEjectStackSize;
							if (iNumItemsStored > 0) {
								this.worldObj.playAuxSFX(2231, this.xCoord, this.yCoord, this.zCoord, 0);
							}
						}
						else {
							this.outputBlocked = true;
						}
					}
					else {
						this.outputBlocked = true;
					}
				}
			}
			if (bEjectIntoWorld &&
					(list = this.worldObj.getEntitiesWithinAABB(EntityMinecart.class,
																AxisAlignedBB.getAABBPool()
																		.getAABB((float) this.xCoord + 0.4f,
																				 (float) this.yCoord - 0.5f,
																				 (float) this.zCoord + 0.4f,
																				 (float) this.xCoord + 0.6f,
																				 this.yCoord,
																				 (float) this.zCoord + 0.6f))) !=
							null &&
					list.size() > 0) {
				for (Object o : list) {
					EntityMinecart minecartEntity = (EntityMinecart) o;
					if (minecartEntity.getMinecartType() != 1 ||
							!minecartEntity.boundingBox.intersectsWith(AxisAlignedBB.getAABBPool()
																			   .getAABB(this.xCoord,
																						(float) this.yCoord - 0.5f,
																						this.zCoord,
																						(float) this.xCoord + 0.25f,
																						this.yCoord,
																						(float) this.zCoord + 1.0f)) ||
							!minecartEntity.boundingBox.intersectsWith(AxisAlignedBB.getAABBPool()
																			   .getAABB((float) this.xCoord + 0.75f,
																						(float) this.yCoord - 0.5f,
																						this.zCoord,
																						(float) this.xCoord + 1.0f,
																						this.yCoord,
																						(float) this.zCoord + 1.0f)) ||
							!minecartEntity.boundingBox.intersectsWith(AxisAlignedBB.getAABBPool()
																			   .getAABB(this.xCoord,
																						(float) this.yCoord - 0.5f,
																						this.zCoord,
																						(float) this.xCoord + 1.0f,
																						this.yCoord,
																						(float) this.zCoord + 0.25f)) ||
							!minecartEntity.boundingBox.intersectsWith(AxisAlignedBB.getAABBPool()
																			   .getAABB(this.xCoord,
																						(float) this.yCoord - 0.5f,
																						(float) this.zCoord + 0.75f,
																						(float) this.xCoord + 1.0f,
																						this.yCoord,
																						(float) this.zCoord + 1.0f)))
						continue;
					iNumItemsStored = InventoryUtils.addItemStackToInventory((IInventory) minecartEntity, ejectStack)
									  ? iEjectStackSize
									  : iEjectStackSize - ejectStack.stackSize;
					if (iNumItemsStored > 0) {
						this.worldObj.playAuxSFX(2231, this.xCoord, this.yCoord, this.zCoord, 0);
					}
					bEjectIntoWorld = false;
					break;
				}
			}
			if (bEjectIntoWorld) {
				this.ejectStack(ejectStack);
			}
		}
	}
	
	private void ejectStack(ItemStack stack) {
		float xOffset = this.worldObj.rand.nextFloat() * 0.1f + 0.45f;
		float yOffset = -0.35f;
		float zOffset = this.worldObj.rand.nextFloat() * 0.1f + 0.45f;
		EntityItem entityitem = new EntityItem(this.worldObj,
											   (float) this.xCoord + xOffset,
											   (float) this.yCoord + yOffset,
											   (float) this.zCoord + zOffset,
											   stack);
		entityitem.motionX = 0.0;
		entityitem.motionY = -0.01f;
		entityitem.motionZ = 0.0;
		entityitem.delayBeforeCanPickup = 10;
		this.worldObj.spawnEntityInWorld(entityitem);
	}
	
	private void ejectXPOrb(int iXPValue) {
		double xOffset = this.worldObj.rand.nextDouble() * 0.1 + 0.45;
		double yOffset = -0.2;
		double zOffset = this.worldObj.rand.nextDouble() * 0.1 + 0.45;
		EntityXPOrb xpOrb = new EntityXPOrb(this.worldObj,
											(double) this.xCoord + xOffset,
											(double) this.yCoord + yOffset,
											(double) this.zCoord + zOffset,
											iXPValue);
		xpOrb.motionX = 0.0;
		xpOrb.motionY = 0.0;
		xpOrb.motionZ = 0.0;
		this.worldObj.spawnEntityInWorld(xpOrb);
		this.worldObj.playAuxSFX(2230, this.xCoord, this.yCoord, this.zCoord, 0);
	}
	
	@Override
	public boolean deleteInputItem() {
		return true;
	}
}
