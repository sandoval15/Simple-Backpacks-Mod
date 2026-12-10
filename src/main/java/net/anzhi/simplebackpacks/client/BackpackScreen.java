package net.anzhi.simplebackpacks.client;

import net.anzhi.simplebackpacks.SimpleBackpacks;
import net.anzhi.simplebackpacks.menu.BackpackMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** Generic so a single screen serves every backpack menu subclass. */
public class BackpackScreen<M extends BackpackMenu> extends AbstractContainerScreen<M> {
    private final ResourceLocation texture;

    public BackpackScreen(M menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.texture = SimpleBackpacks.id("textures/screens/" + menu.getBackpackType().guiTexture() + ".png");
        this.imageWidth = 176;
        this.imageHeight = menu.getBackpackType().guiHeight();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(texture, leftPos, topPos, 0, 0, imageWidth, imageHeight, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        // The GUI textures already include their labels.
    }
}
