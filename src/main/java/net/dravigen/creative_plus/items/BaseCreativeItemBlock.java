package net.dravigen.creative_plus.items;

import net.minecraft.src.ItemBlock;
import net.minecraft.src.ItemStack;

public class BaseCreativeItemBlock extends ItemBlock {
	final boolean hasEffect;
	
	public BaseCreativeItemBlock(int par1, boolean hasEffect) {
		super(par1);
		this.hasEffect = hasEffect;
	}
	
	@Override
	public boolean hasEffect(ItemStack par1ItemStack) {
		return this.hasEffect;
	}
}
