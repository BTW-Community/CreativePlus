package net.dravigen.creative_plus.blocks;

import btw.block.blocks.MillstoneBlock;
import net.dravigen.creative_plus.api.CreativePlusAdditions;
import net.dravigen.creative_plus.tileEntities.CMillstoneTileEntity;
import net.minecraft.src.IBlockAccess;
import net.minecraft.src.TileEntity;
import net.minecraft.src.World;

public class CMillstoneBlock extends MillstoneBlock {
	public CMillstoneBlock(int iBlockID) {
		super(iBlockID);
		this.setUnlocalizedName("cMillstoneBlock");
	}
	
	@Override
	public TileEntity createNewTileEntity(World world) {
		return new CMillstoneTileEntity();
	}
	
	@Override
	public int colorMultiplier(IBlockAccess par1IBlockAccess, int par2, int par3, int par4) {
		return CreativePlusAdditions.COLOR_TINT;
	}
}
