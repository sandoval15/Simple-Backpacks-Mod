package net.anzhi.simplebackpacks.client;

import net.anzhi.simplebackpacks.SimpleBackpacks;
import net.anzhi.simplebackpacks.item.BackpackItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class BackpackModel extends GeoModel<BackpackItem> {
    @Override
    public ResourceLocation getModelResource(BackpackItem item) {
        return SimpleBackpacks.id("geo/" + item.getType().model() + ".geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(BackpackItem item) {
        return SimpleBackpacks.id("textures/entities/" + item.getType().texture() + ".png");
    }

    @Override
    public ResourceLocation getAnimationResource(BackpackItem item) {
        return null;
    }
}
