package net.anzhi.simplebackpacks.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;

import java.util.UUID;

/** Gives extra armor while worn on the back. */
public class ArmoredBackpackItem extends BackpackItem {
    private static final UUID ARMOR_MODIFIER_ID = UUID.fromString("8eb2b694-1de9-470f-bc0e-0c5918bfaaa5");
    private static final double ARMOR_BONUS = 6.0;

    public ArmoredBackpackItem() {
        super(BackpackType.ARMORED);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(SlotContext slotContext, UUID uuid, ItemStack stack) {
        if (!BACK_SLOT.equals(slotContext.identifier())) {
            return ImmutableMultimap.of();
        }
        return ImmutableMultimap.of(Attributes.ARMOR,
                new AttributeModifier(ARMOR_MODIFIER_ID, "Armored backpack bonus", ARMOR_BONUS, AttributeModifier.Operation.ADDITION));
    }
}
