package net.dravigen.creative_plus.api;

import net.dravigen.creative_plus.blocks.*;
import net.dravigen.creative_plus.items.BaseCreativeItemBlock;
import net.dravigen.creative_plus.items.CreativeSwordItem;
import net.dravigen.creative_plus.tileEntities.*;
import net.minecraft.src.Block;
import net.minecraft.src.Item;
import net.minecraft.src.TileEntity;

public class CreativePlusAdditions {
	public static Block cBlockDispenserBlock;
	public static Block cDispenserBlock;
	public static Block cHopperBlock;
	public static Block cSawBlock;
	public static Block cMillstoneBlock;
	public static Block cLoomBlock;
	public static Block cHibachiBlock;
	public static Block cBellowsBlock;
	public static Block cSpawnerBlock;
	public static Block cInfernalEnchanterBlock;
	
	public static Item cSwordItem;
	
	public static int blockID = 2100;
	public static int itemID = 8000;
	
	public static int COLOR_TINT = 0xFF6BFF;
	
	public static void initBlocks() {
		cBlockDispenserBlock = initBlock(new CBlockDispenserBlock(blockID++));
		cDispenserBlock = initBlock(new CDispenserBlock(blockID++));
		cHopperBlock = initBlock(new CHopperBlock(blockID++));
		cSawBlock = initBlock(new CSawBlock(blockID++));
		cMillstoneBlock = initBlock(new CMillstoneBlock(blockID++));
		cLoomBlock = initBlock(new CLoomBlock(blockID++));
		cHibachiBlock = initBlock(new CHibachiBlock(blockID++));
		cBellowsBlock = initBlock(new CBellowsBlock(blockID++));
		cSpawnerBlock = initBlock(new CSpawnerBlock(blockID++));
		//cInfernalEnchanterBlock = initBlock(new CInfernalEnchanterBlock(blockID++));
	}
	
	public static void initItems() {
		cSwordItem = new CreativeSwordItem(itemID++);
	}
	
	public static void initTileEntities() {
		TileEntity.addMapping(CBlockDispenserTileEntity.class, "CBlockDispenser");
		TileEntity.addMapping(CDispenserTileEntity.class, "CDispenser");
		TileEntity.addMapping(CHopperTileEntity.class, "CHopper");
		TileEntity.addMapping(CLoomTileEntity.class, "CLoom");
		TileEntity.addMapping(CMillstoneTileEntity.class, "CMillstone");
	}
	
	private static Block initBlock(Block block) {
		return initBlock(block, true);
	}
	
	private static Block initBlock(Block block, boolean glint) {
		int blockID = block.blockID;
		if (Item.itemsList[blockID] == null) {
			BaseCreativeItemBlock itemBlock = new BaseCreativeItemBlock(blockID - 256, glint);
			
			Item.itemsList[blockID] = itemBlock;
		}
		else {
			throw new RuntimeException("Item ID " + blockID + " is already occupied by " + Item.itemsList[blockID]);
		}
		
		return block;
	}
}
