package net.dravigen.creative_plus.items;

import api.item.items.SwordItem;
import net.minecraft.src.DamageSource;
import net.minecraft.src.EntityLivingBase;
import net.minecraft.src.EnumToolMaterial;
import net.minecraft.src.ItemStack;

public class CreativeSwordItem extends SwordItem {
	public CreativeSwordItem(int iItemID) {
		super(iItemID, EnumToolMaterial.SOULFORGED_STEEL);
		this.setUnlocalizedName("cSwordItem");
		this.setTextureName("creative_plus:cSwordItem");
		this.weaponDamage = 0;
	}
	
	@Override
	public boolean hasEffect(ItemStack par1ItemStack) {
		return true;
	}
	
	
	@Override
	public boolean hitEntity(ItemStack par1ItemStack, EntityLivingBase par2EntityLivingBase,
			EntityLivingBase par3EntityLivingBase) {
		par2EntityLivingBase.attackEntityFrom(DamageSource.generic, par2EntityLivingBase.getHealth() * 2);
		
		return true;
	}
}
