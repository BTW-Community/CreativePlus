package net.dravigen.creative_plus.blocks;

import api.world.BlockPos;
import btw.block.BTWBlocks;
import btw.block.blocks.SawBlock;
import btw.util.BTWDamageSources;
import net.dravigen.creative_plus.api.CreativePlusAdditions;
import net.minecraft.src.*;

import java.util.List;

public class CSawBlock extends SawBlock {
	public CSawBlock(int iBlockID) {
		super(iBlockID);
		this.setUnlocalizedName("cSawBlock");
	}
	
	@Override
	public void onEntityCollidedWithBlock(World world, int i, int j, int k, Entity entity) {
		if (world.isRemote) {
			return;
		}
		
		if (this.isBlockOn(world, i, j, k) && entity instanceof EntityLivingBase) {
			int iFacing = this.getFacing(world, i, j, k);
			float fHalfLength = 0.3125f;
			float fHalfWidth = 0.0078125f;
			float fBlockHeight = 0.25f;
			AxisAlignedBB sawBox = switch (iFacing) {
				case 0 -> AxisAlignedBB.getAABBPool()
						.getAABB(0.5f - fHalfLength,
								 0.0,
								 0.5f - fHalfWidth,
								 0.5f + fHalfLength,
								 fBlockHeight,
								 0.5f + fHalfWidth);
				case 1 -> AxisAlignedBB.getAABBPool()
						.getAABB(0.5f - fHalfLength,
								 1.0f - fBlockHeight,
								 0.5f - fHalfWidth,
								 0.5f + fHalfLength,
								 1.0,
								 0.5f + fHalfWidth);
				case 2 -> AxisAlignedBB.getAABBPool()
						.getAABB(0.5f - fHalfLength,
								 0.5f - fHalfWidth,
								 0.0,
								 0.5f + fHalfLength,
								 0.5f + fHalfWidth,
								 fBlockHeight);
				case 3 -> AxisAlignedBB.getAABBPool()
						.getAABB(0.5f - fHalfLength,
								 0.5f - fHalfWidth,
								 1.0f - fBlockHeight,
								 0.5f + fHalfLength,
								 0.5f + fHalfWidth,
								 1.0);
				case 4 -> AxisAlignedBB.getAABBPool()
						.getAABB(0.0,
								 0.5f - fHalfWidth,
								 0.5f - fHalfLength,
								 fBlockHeight,
								 0.5f + fHalfWidth,
								 0.5f + fHalfLength);
				default -> AxisAlignedBB.getAABBPool()
						.getAABB(1.0f - fBlockHeight,
								 0.5f - fHalfWidth,
								 0.5f - fHalfLength,
								 1.0,
								 0.5f + fHalfWidth,
								 0.5f + fHalfLength);
			};
			sawBox = sawBox.getOffsetBoundingBox(i, j, k);
			List<EntityLivingBase> collisionList = world.getEntitiesWithinAABB(EntityLivingBase.class, sawBox);
			
			if (collisionList != null && collisionList.size() > 0) {
				DamageSource source = BTWDamageSources.damageSourceSaw;
				BlockPos targetPos = new BlockPos(i, j, k);
				targetPos.addFacingAsOffset(iFacing);
				int iTargetBlockID = world.getBlockId(targetPos.x, targetPos.y, targetPos.z);
				int iTargetMetadata = world.getBlockMetadata(targetPos.x, targetPos.y, targetPos.z);
				
				if (iTargetBlockID == BTWBlocks.aestheticOpaque.blockID &&
						(iTargetMetadata == 13 || iTargetMetadata == 12)) {
					source = BTWDamageSources.damageSourceChoppingBlock;
					
					if (iTargetMetadata == 13) {
						world.setBlockMetadataWithNotify(targetPos.x, targetPos.y, targetPos.z, 12);
					}
				}
				
				for (EntityLivingBase tempTargetEntity : collisionList) {
					if (!tempTargetEntity.attackEntityFrom(source, tempTargetEntity.getHealth() * 2)) continue;
					
					world.playAuxSFX(2223, i, j, k, iFacing);
				}
			}
		}
	}
	
	@Override
	public int colorMultiplier(IBlockAccess par1IBlockAccess, int par2, int par3, int par4) {
		return CreativePlusAdditions.COLOR_TINT;
	}
}
