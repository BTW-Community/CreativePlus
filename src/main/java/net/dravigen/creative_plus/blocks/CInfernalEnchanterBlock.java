package net.dravigen.creative_plus.blocks;

import btw.block.blocks.InfernalEnchanterBlock;
import net.dravigen.creative_plus.api.CreativePlusAdditions;
import net.minecraft.src.IBlockAccess;

public class CInfernalEnchanterBlock extends InfernalEnchanterBlock {
	public CInfernalEnchanterBlock(int iBlockID) {
		super(iBlockID);
		this.setUnlocalizedName("cInfernalEnchanterBlock");
	}
	
	@Override
	public int colorMultiplier(IBlockAccess par1IBlockAccess, int par2, int par3, int par4) {
		return CreativePlusAdditions.COLOR_TINT;
	}
}
