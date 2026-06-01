
package net.anzhi.simplebackpacks;
import com.mojang.blaze3d.vertex.PoseStack;
import net.anzhi.simplebackpacks.item.ArmoredBackpackItem;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.client.ICurioRenderer;
import top.theillusivec4.curios.api.SlotContext;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.model.HumanoidModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import com.mojang.math.Axis;

public class ArmoredBackpackRenderer extends GeoItemRenderer<ArmoredBackpackItem> implements ICurioRenderer {

    public ArmoredBackpackRenderer() {
        super(new BackpackModel<ArmoredBackpackItem>());
    }

	@Override
	public <T extends LivingEntity, M extends EntityModel<T>> void render(
        ItemStack stack,
        SlotContext slotContext,
        PoseStack poseStack,
        RenderLayerParent<T, M> renderLayerParent,
        MultiBufferSource buffer,
        int light,
        float limbSwing,
        float limbSwingAmount,
        float partialTicks,
        float ageInTicks,
        float netHeadYaw,
        float headPitch
		) {

        poseStack.pushPose();

		LivingEntity entity = slotContext.entity();

		
		if (renderLayerParent.getModel() instanceof HumanoidModel<?> humanoid) {
    		humanoid.body.translateAndRotate(poseStack);
		}

		poseStack.translate(
   			0.5D,
    		1,
    		-0.25D
		);

		poseStack.mulPose(Axis.ZP.rotationDegrees(180));
		poseStack.scale(1f, 1f, 1f);

		this.renderByItem(
    		stack,
    		ItemDisplayContext.NONE,
    		poseStack,
    		buffer,
    		light,
    		net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY
		);

        poseStack.popPose();
    }
}
