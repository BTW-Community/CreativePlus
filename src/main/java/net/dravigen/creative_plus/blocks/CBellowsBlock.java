package net.dravigen.creative_plus.blocks;

import api.block.util.MechPowerUtils;
import btw.block.blocks.BellowsBlock;
import net.dravigen.creative_plus.api.CreativePlusAdditions;
import net.minecraft.src.IBlockAccess;
import net.minecraft.src.World;

import java.util.Random;

public class CBellowsBlock extends BellowsBlock {
	public CBellowsBlock(int iBlockID) {
		super(iBlockID);
		this.setUnlocalizedName("cBellowsBlock");
	}
	
	@Override
	public void updateTick(World world, int i, int j, int k, Random random) {
		boolean bReceivingMechanicalPower = this.isInputtingMechanicalPower(world, i, j, k);
		boolean bMechanicalOn = this.isBlockMechanicalOn(world, i, j, k);
		boolean bContinuousChange = this.isContinuousMechanicalStateChange(world, i, j, k);
		
		if (bMechanicalOn != bReceivingMechanicalPower) {
			if (bContinuousChange) {
				this.setIsContinuousMechanicalStateChange(world, i, j, k, false);
				this.setBlockMechanicalOn(world, i, j, k, bReceivingMechanicalPower);
				
				if (bReceivingMechanicalPower) {
					this.blow(world, i, j, k);
				}
				else {
					this.liftCollidingEntities(world, i, j, k);
				}
			}
			else {
				this.setIsContinuousMechanicalStateChange(world, i, j, k, true);
			}
		}
		else if (bContinuousChange) {
			this.setIsContinuousMechanicalStateChange(world, i, j, k, false);
		}
		
		world.scheduleBlockUpdate(i, j, k, this.blockID, 20);
	}
	
	public boolean isInputtingMechanicalPower(World world, int i, int j, int k) {
		return (world.getBlockMetadata(i, j, k) & 4) == 0 &&
				(MechPowerUtils.isBlockPoweredByAxle(world, i, j, k, this) ||
						MechPowerUtils.isBlockPoweredByHandCrank(world, i, j, k));
	}
	
	@Override
	public int colorMultiplier(IBlockAccess par1IBlockAccess, int par2, int par3, int par4) {
		return CreativePlusAdditions.COLOR_TINT;
	}
}
