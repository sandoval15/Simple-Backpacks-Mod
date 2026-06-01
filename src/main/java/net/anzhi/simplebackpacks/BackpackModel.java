package net.anzhi.simplebackpacks;

import net.anzhi.simplebackpacks.item.BackpackItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class BackpackModel<T extends BackpackItem> extends GeoModel<T> {

    @Override
    public ResourceLocation getModelResource(BackpackItem animatable) {
        return new ResourceLocation("simplebackpacks", "geo/"+animatable.Model());
    }

    @Override
    public ResourceLocation getTextureResource(BackpackItem animatable) {
        return new ResourceLocation("simplebackpacks", "textures/entities/"+animatable.Texture());
    }

    @Override
    public ResourceLocation getAnimationResource(BackpackItem animatable) {
        return null;
    }
}
