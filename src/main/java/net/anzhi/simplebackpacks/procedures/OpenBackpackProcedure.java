package net.anzhi.simplebackpacks.procedures;

import top.theillusivec4.curios.api.CuriosApi;

import net.anzhi.simplebackpacks.item.BackpackItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;

import net.anzhi.simplebackpacks.init.SimplebackpacksModItems;

import java.util.ArrayList;
import java.util.List;

public class OpenBackpackProcedure {
	
	public static void execute(Level world, Entity entity) {
		if (entity == null)
			return;
		List<Item> mochilas = new ArrayList<Item>();	
		mochilas.add(SimplebackpacksModItems.BACKPACK.get());
		mochilas.add(SimplebackpacksModItems.BIG_BACKPACK.get());
		mochilas.add(SimplebackpacksModItems.ARMORED_BACKPACK.get());
		mochilas.add(SimplebackpacksModItems.ENDER_BACKPACK.get());

		for (int i=0; i<mochilas.size(); i++){
			if (entity instanceof LivingEntity lv ? CuriosApi.getCuriosHelper().findEquippedCurio(mochilas.get(i), lv).isPresent() : false) {
				if (entity instanceof LivingEntity lv) {
					CuriosApi.getCuriosHelper().findCurios(lv, mochilas.get(i)).forEach(item -> {
						AbrirGUI(item.stack(),world,entity);
					});
				}
			}
		}
	}

	public static void AbrirGUI(ItemStack i,Level world,Entity entity){
		if (i.getItem() instanceof BackpackItem back){
			InteractionHand hand = InteractionHand.MAIN_HAND;
			if (entity instanceof Player player)
            	back.MostrarGUI(world, player, hand, i);
		}
	}
}
