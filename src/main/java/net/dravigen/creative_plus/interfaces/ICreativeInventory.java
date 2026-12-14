package net.dravigen.creative_plus.interfaces;

public interface ICreativeInventory {
	default boolean deleteInputItem() {
		return false;
	}
}
