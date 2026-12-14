package net.dravigen.creative_plus.blocks;

import btw.block.blocks.HopperBlock;
import net.dravigen.creative_plus.api.CreativePlusAdditions;
import net.dravigen.creative_plus.tileEntities.CHopperTileEntity;
import net.minecraft.src.IBlockAccess;
import net.minecraft.src.TileEntity;
import net.minecraft.src.World;

public class CHopperBlock extends HopperBlock {
	public CHopperBlock(int par1) {
		super(par1);
		this.setUnlocalizedName("cHopperBlock");
	}
	
	@Override
	public TileEntity createNewTileEntity(World par1World) {
		return new CHopperTileEntity();
	}
	
	@Override
	public int colorMultiplier(IBlockAccess par1IBlockAccess, int par2, int par3, int par4) {
		return CreativePlusAdditions.COLOR_TINT;
	}
}
