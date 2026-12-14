package net.dravigen.creative_plus.blocks;

import net.dravigen.creative_plus.api.CreativePlusAdditions;
import net.dravigen.creative_plus.tileEntities.CDispenserTileEntity;
import net.minecraft.src.*;

public class CDispenserBlock extends BlockDispenser {
	public CDispenserBlock(int par1) {
		super(par1);
		this.setUnlocalizedName("cBlockDispenser");
	}
	
	@Override
	protected void dispense(World par1World, int par2, int par3, int par4) {
		BlockSourceImpl var5 = new BlockSourceImpl(par1World, par2, par3, par4);
		TileEntityDispenser var6 = (TileEntityDispenser) var5.getBlockTileEntity();
		
		if (var6 != null) {
			int var7 = var6.getRandomStackFromInventory();
			if (var7 < 0) {
				par1World.playAuxSFX(1001, par2, par3, par4, 0);
			}
			else {
				ItemStack var8 = var6.getStackInSlot(var7);
				ItemStack tempStack = var8.copy();
				IBehaviorDispenseItem var9 = this.getBehaviorForItemStack(var8);
				
				if (var9 != IBehaviorDispenseItem.itemDispenseBehaviorProvider) {
					var9.dispense(var5, var8);
					var6.setInventorySlotContents(var7, tempStack);
				}
			}
		}
	}
	
	@Override
	public TileEntity createNewTileEntity(World par1World) {
		return new CDispenserTileEntity();
	}
	
	@Override
	public void breakBlock(World world, int i, int j, int k, int blockID, int metadata) {
		if (world.getBlockTileEntity(i, j, k) != null) {
			world.func_96440_m(i, j, k, blockID);
			world.removeBlockTileEntity(i, j, k);
		}
	}
	
	@Override
	public int colorMultiplier(IBlockAccess par1IBlockAccess, int par2, int par3, int par4) {
		return CreativePlusAdditions.COLOR_TINT;
	}
}
