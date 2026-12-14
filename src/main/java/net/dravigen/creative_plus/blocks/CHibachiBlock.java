package net.dravigen.creative_plus.blocks;

import btw.block.BTWBlocks;
import btw.block.blocks.HibachiBlock;
import net.dravigen.creative_plus.api.CreativePlusAdditions;
import net.minecraft.src.Block;
import net.minecraft.src.IBlockAccess;
import net.minecraft.src.World;

import java.util.Random;

public class CHibachiBlock extends HibachiBlock {
	public CHibachiBlock(int iBlockID) {
		super(iBlockID);
		this.setUnlocalizedName("cHibachiBlock");
	}
	
	@Override
	public void updateTick(World world, int i, int j, int k, Random random) {
		boolean bPowered = this.isGettingPowered(world, i, j, k);
		
		if (bPowered) {
			if (world.getBlockId(i, j + 1, k) != BTWBlocks.stokedFire.blockID) {
				this.ignite(world, i, j, k);
			}
		}
		else if (this.isLit(world, i, j, k)) {
			this.extinguish(world, i, j, k);
		}
		else {
			int iBlockAboveID = world.getBlockId(i, j + 1, k);
			if (iBlockAboveID == Block.fire.blockID || iBlockAboveID == BTWBlocks.stokedFire.blockID) {
				world.setBlockWithNotify(i, j + 1, k, 0);
			}
		}
	}
	
	private void ignite(World world, int i, int j, int k) {
		this.setLitFlag(world, i, j, k);
		world.playSoundEffect((double) i + 0.5,
							  (double) j + 0.5,
							  (double) k + 0.5,
							  "mob.ghast.fireball",
							  1.0f,
							  world.rand.nextFloat() * 0.4f + 1.0f);
		
		if (this.shouldIgniteAbove(world, i, j, k)) {
			world.setBlockWithNotify(i, j + 1, k, BTWBlocks.stokedFire.blockID);
			
			if (this.shouldIgniteAbove(world, i, j + 1, k)) {
				world.setBlockWithNotify(i, j + 2, k, Block.fire.blockID);
			}
		}
	}
	
	@Override
	public int colorMultiplier(IBlockAccess par1IBlockAccess, int par2, int par3, int par4) {
		return CreativePlusAdditions.COLOR_TINT;
	}
}
