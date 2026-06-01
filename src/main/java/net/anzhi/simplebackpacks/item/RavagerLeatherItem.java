
package net.anzhi.simplebackpacks.item;

import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item;

public class RavagerLeatherItem extends Item {
	public RavagerLeatherItem() {
		super(new Item.Properties().stacksTo(64).rarity(Rarity.COMMON));
	}
}
