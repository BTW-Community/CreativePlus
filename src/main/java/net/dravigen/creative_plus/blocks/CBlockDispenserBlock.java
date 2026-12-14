package net.dravigen.creative_plus.blocks;

import api.world.BlockPos;
import btw.block.blocks.BlockDispenserBlock;
import net.dravigen.creative_plus.api.CreativePlusAdditions;
import net.dravigen.creative_plus.tileEntities.CBlockDispenserTileEntity;
import net.minecraft.src.*;

import java.util.Random;

public class CBlockDispenserBlock extends BlockDispenserBlock {
	public static Icon overlay;
	
	public CBlockDispenserBlock(int iBlockID) {
		super(iBlockID);
		this.setUnlocalizedName("cBlockDispenserBlock");
	}
	
	@Override
	public TileEntity createNewTileEntity(World world) {
		return new CBlockDispenserTileEntity();
	}
	
	@Override
	public void updateTick(World world, int i, int j, int k, Random random) {
		this.validateBlockDispenser(world, i, j, k);
		boolean bIsPowered = this.isReceivingRedstonePower(world, i, j, k);
		if (bIsPowered) {
			if (!this.isRedstoneOn(world, i, j, k)) {
				this.setRedstoneOn(world, i, j, k, true);
				this.dispenseBlockOrItem(world, i, j, k);
			}
		}
		else if (this.isRedstoneOn(world, i, j, k)) {
			this.setRedstoneOn(world, i, j, k, false);
			this.consumeFacingBlock(world, i, j, k);
		}
	}
	
	@Override
	public void spitOutItem(World world, int i, int j, int k, ItemStack itemstack) {
	}
	
	@Override
	public void registerIcons(IconRegister register) {
		overlay = register.registerIcon("creative_plus:" + "overlay");
		
		super.registerIcons(register);
	}
	
	private void consumeFacingBlock(World world, int i, int j, int k) {
		Block targetBlock;
		int iFacingDirection = this.getFacing(world, i, j, k);
		BlockPos targetPos = new BlockPos(i, j, k);
		targetPos.addFacingAsOffset(iFacingDirection);
		
		if (!this.consumeEntityAtTargetLoc(world, i, j, k, targetPos.x, targetPos.y, targetPos.z) &&
				!world.isAirBlock(targetPos.x, targetPos.y, targetPos.z) &&
				(targetBlock = Block.blocksList[world.getBlockId(targetPos.x, targetPos.y, targetPos.z)]) != null) {
			int iTargetMetadata = world.getBlockMetadata(targetPos.x, targetPos.y, targetPos.z);
			this.validateBlockDispenser(world, i, j, k);
			ItemStack stack = targetBlock.getStackRetrievedByBlockDispenser(world,
																			targetPos.x,
																			targetPos.y,
																			targetPos.z);
			
			if (stack != null || targetBlock.isBlockDestroyedByBlockDispenser(iTargetMetadata)) {
				targetBlock.onRemovedByBlockDispenser(world, targetPos.x, targetPos.y, targetPos.z);
			}
		}
	}
	
	public void spitOutInventoryItem(World world, int i, int j, int k, ItemStack itemstack) {
		int iFacing = this.getFacing(world, i, j, k);
		BlockPos offsetPos = new BlockPos(0, 0, 0, iFacing);
		double dXPos = (double) i + (double) offsetPos.x * 0.5 + 0.5;
		double dYPos = (double) (j + offsetPos.y) + 0.2;
		double dZPos = (double) k + (double) offsetPos.z * 0.5 + 0.5;
		double dYHeading = iFacing > 2 ? 0.1 : (double) offsetPos.y;
		EntityItem entityitem = new EntityItem(world, dXPos, dYPos, dZPos, itemstack);
		double dRandVel = world.rand.nextDouble() * 0.1 + 0.2;
		entityitem.motionX = (double) offsetPos.x * dRandVel;
		entityitem.motionY = dYHeading * dRandVel + 0.2;
		entityitem.motionZ = (double) offsetPos.z * dRandVel;
		entityitem.motionX += world.rand.nextGaussian() * 0.0075 * 6.0;
		entityitem.motionY += world.rand.nextGaussian() * 0.0075 * 6.0;
		entityitem.motionZ += world.rand.nextGaussian() * 0.0075 * 6.0;
		world.spawnEntityInWorld(entityitem);
	}
	
	@Override
	public int colorMultiplier(IBlockAccess par1IBlockAccess, int par2, int par3, int par4) {
		return CreativePlusAdditions.COLOR_TINT;
	}
}

