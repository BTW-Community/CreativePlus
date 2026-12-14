package net.dravigen.creative_plus.blocks;

import api.block.util.MechPowerUtils;
import api.world.BlockPos;
import btw.block.blocks.LoomBlock;
import net.dravigen.creative_plus.api.CreativePlusAdditions;
import net.dravigen.creative_plus.tileEntities.CLoomTileEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;

public class CLoomBlock extends LoomBlock {
	@Environment(value = EnvType.CLIENT)
	private Icon iconFront;
	@Environment(value = EnvType.CLIENT)
	private Icon iconFrontConnectRight;
	@Environment(value = EnvType.CLIENT)
	private Icon iconFrontConnectLeft;
	@Environment(value = EnvType.CLIENT)
	private Icon iconFrontConnectBoth;
	@Environment(value = EnvType.CLIENT)
	private Icon iconFrontFull;
	@Environment(value = EnvType.CLIENT)
	private Icon iconFrontFullConnectRight;
	@Environment(value = EnvType.CLIENT)
	private Icon iconFrontFullConnectLeft;
	@Environment(value = EnvType.CLIENT)
	private Icon iconFrontFullConnectBoth;
	@Environment(value = EnvType.CLIENT)
	private Icon iconTopConnectRight;
	@Environment(value = EnvType.CLIENT)
	private Icon iconTopConnectLeft;
	@Environment(value = EnvType.CLIENT)
	private Icon iconTopConnectBoth;
	@Environment(value = EnvType.CLIENT)
	private Icon iconTop;
	@Environment(value = EnvType.CLIENT)
	private Icon iconAxle;
	@Environment(value = EnvType.CLIENT)
	private Icon iconBottom;
	@Environment(value = EnvType.CLIENT)
	private Icon iconBottomAxle;
	
	public CLoomBlock(int blockID) {
		super(blockID);
		this.setUnlocalizedName("cLoomBlock");
	}
	
	@Override
	public TileEntity createNewTileEntity(World var1) {
		return new CLoomTileEntity();
	}
	
	@Override
	@Environment(value = EnvType.CLIENT)
	public void registerIcons(IconRegister register) {
		super.registerIcons(register);
		this.iconFront = register.registerIcon(this.getTextureName() + "_front");
		this.iconFrontConnectRight = register.registerIcon(this.getTextureName() + "_front_connected_right");
		this.iconFrontConnectLeft = register.registerIcon(this.getTextureName() + "_front_connected_left");
		this.iconFrontConnectBoth = register.registerIcon(this.getTextureName() + "_front_connected_both");
		this.iconFrontFull = register.registerIcon(this.getTextureName() + "_front");
		this.iconFrontFullConnectRight = register.registerIcon(this.getTextureName() + "_front_full_connected_right");
		this.iconFrontFullConnectLeft = register.registerIcon(this.getTextureName() + "_front_full_connected_left");
		this.iconFrontFullConnectBoth = register.registerIcon(this.getTextureName() + "_front_full_connected_both");
		this.iconTop = register.registerIcon(this.getTextureName() + "_top");
		this.iconTopConnectRight = register.registerIcon(this.getTextureName() + "_top_connected_right");
		this.iconTopConnectLeft = register.registerIcon(this.getTextureName() + "_top_connected_left");
		this.iconTopConnectBoth = register.registerIcon(this.getTextureName() + "_top_connected_both");
		this.iconAxle = register.registerIcon(this.getTextureName() + "_axle");
		this.iconBottom = register.registerIcon(this.getTextureName() + "_bottom");
		this.iconBottomAxle = register.registerIcon(this.getTextureName() + "_bottom_axle");
	}
	
	@Override
	@Environment(value = EnvType.CLIENT)
	public Icon getBlockTexture(IBlockAccess blockAccess, int x, int y, int z, int side) {
		int meta = blockAccess.getBlockMetadata(x, y, z);
		boolean connectLeft = this.isConnectedLeft(blockAccess, x, y, z);
		boolean connectRight = this.isConnectedRight(blockAccess, x, y, z);
		if (MechPowerUtils.doesBlockHaveFacingAxleToSide(blockAccess, x, y, z, side)) {
			if (side == 0) {
				return this.iconBottomAxle;
			}
			return this.iconAxle;
		}
		if (side == 0) {
			return this.iconBottom;
		}
		if (side == 1) {
			return this.getTopIcon(connectLeft, connectRight);
		}
		if (side == Facing.oppositeSide[this.getFacing(meta)]) {
			return this.getFrontIcon(connectLeft, connectRight, this.isFull(blockAccess, x, y, z));
		}
		return this.blockIcon;
	}
	
	private boolean isConnectedLeft(IBlockAccess blockAccess, int x, int y, int z) {
		return ((CLoomTileEntity) blockAccess.getBlockTileEntity(x, y, z)).isConnectedLeft();
	}
	
	private boolean isConnectedRight(IBlockAccess blockAccess, int x, int y, int z) {
		return ((CLoomTileEntity) blockAccess.getBlockTileEntity(x, y, z)).isConnectedRight();
	}
	
	private boolean isFull(IBlockAccess blockAccess, int x, int y, int z) {
		return ((CLoomTileEntity) blockAccess.getBlockTileEntity(x, y, z)).isFull();
	}
	
	private Icon getFrontIcon(boolean connectedLeft, boolean connectedRight, boolean isFull) {
		if (isFull) {
			if (connectedLeft && connectedRight) {
				return this.iconFrontFullConnectBoth;
			}
			if (connectedLeft) {
				return this.iconFrontFullConnectLeft;
			}
			if (connectedRight) {
				return this.iconFrontFullConnectRight;
			}
			return this.iconFrontFull;
		}
		if (connectedLeft && connectedRight) {
			return this.iconFrontConnectBoth;
		}
		if (connectedLeft) {
			return this.iconFrontConnectLeft;
		}
		if (connectedRight) {
			return this.iconFrontConnectRight;
		}
		return this.iconFront;
	}
	
	private Icon getTopIcon(boolean connectedLeft, boolean connectedRight) {
		if (connectedLeft && connectedRight) {
			return this.iconTopConnectBoth;
		}
		if (connectedLeft) {
			return this.iconTopConnectLeft;
		}
		if (connectedRight) {
			return this.iconTopConnectRight;
		}
		return this.iconTop;
	}
	
	@Override
	public int colorMultiplier(IBlockAccess par1IBlockAccess, int par2, int par3, int par4) {
		return CreativePlusAdditions.COLOR_TINT;
	}
}
