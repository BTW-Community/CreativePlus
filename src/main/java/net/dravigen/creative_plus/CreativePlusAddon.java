package net.dravigen.creative_plus;

import api.AddonHandler;
import api.BTWAddon;
import net.dravigen.creative_plus.api.CreativePlusAdditions;

public class CreativePlusAddon extends BTWAddon {
	//TODO e-table
	
	public CreativePlusAddon() {
		super();
	}
	
	@Override
	public void initialize() {
		AddonHandler.logMessage(this.getName() + " Version " + this.getVersionString() + " Initializing...");
		
		CreativePlusAdditions.initBlocks();
		CreativePlusAdditions.initTileEntities();
		CreativePlusAdditions.initItems();
	}
}