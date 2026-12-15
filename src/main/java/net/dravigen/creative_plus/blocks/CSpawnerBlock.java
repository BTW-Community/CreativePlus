package net.dravigen.creative_plus.blocks;

import net.dravigen.creative_plus.api.CreativePlusAdditions;
import net.minecraft.src.*;

public class CSpawnerBlock extends BlockMobSpawner {
	public CSpawnerBlock(int par1) {
		super(par1);
		this.setUnlocalizedName("cSpawnerBlock");
		this.setCreativeTab(CreativeTabs.tabRedstone);
		this.setTextureName("mob_spawner");
	}
	
	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int par6, float par7,
			float par8, float par9) {
		if (player.getHeldItem() != null && player.getHeldItem().getItem() instanceof ItemMonsterPlacer) {
			TileEntity tileEntity = world.getBlockTileEntity(x, y, z);
			
			if (tileEntity instanceof TileEntityMobSpawner mobSpawner) {
				String name = EntityList.getStringFromID(player.getHeldItem().getItemDamage());
				mobSpawner.getSpawnerLogic().setMobID(name);
				mobSpawner.getSpawnerLogic().field_98291_j = null;
				
				return true;
			}
		}
		
		return super.onBlockActivated(world, x, y, z, player, par6, par7, par8, par9);
	}
	
	@Override
	public int colorMultiplier(IBlockAccess par1IBlockAccess, int par2, int par3, int par4) {
		return CreativePlusAdditions.COLOR_TINT;
	}
	
	@Override
	public int idPicked(World par1World, int par2, int par3, int par4) {
		return this.blockID;
	}
}
