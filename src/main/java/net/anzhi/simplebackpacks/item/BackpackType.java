package net.anzhi.simplebackpacks.item;

import net.anzhi.simplebackpacks.registry.ModSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

import java.util.function.Supplier;

/**
 * Everything that differs between the backpack variants: size, sounds, model and GUI layout.
 */
public enum BackpackType {
    BASIC(27, "mochila_basic", "backpack_texture", "guibackpack", 168, 86, 1.0,
            () -> SoundEvents.ARMOR_EQUIP_LEATHER, 1.0F),
    BIG(54, "mochila_ravager", "bigbackpack_texture", "guibigbackpack", 222, 140, 1.05,
            () -> SoundEvents.ARMOR_EQUIP_LEATHER, 1.0F),
    ARMORED(39, "mochila_armadilo", "armoredbackpack_texture", "guiarmoredbackpack", 204, 122, 1.0,
            ModSounds.ARMADILLO, 5.0F),
    /** 27 slots of its own; EnderBackpackMenu adds the player's ender chest. */
    ENDER(27, "mochila_ender", "enderbackpack_texture", "guienderbackpack", 223, 141, 1.05,
            () -> SoundEvents.ENDER_CHEST_OPEN, 0.25F),
    /** Holds nothing itself: shows the 27 slots of its linked shulker box. Uses the basic backpack's GUI. */
    SHULKER(27, "mochila_shulker", "shulkerbackpack_texture", "guibackpack", 168, 86, 1.05,
            () -> SoundEvents.SHULKER_BOX_OPEN, 0.5F);

    private final int slots;
    private final String model;
    private final String texture;
    private final String guiTexture;
    private final int guiHeight;
    private final int playerInventoryY;
    private final double renderYOffset;
    private final Supplier<SoundEvent> openSound;
    private final float soundVolume;

    BackpackType(int slots, String model, String texture, String guiTexture, int guiHeight, int playerInventoryY,
                 double renderYOffset, Supplier<SoundEvent> openSound, float soundVolume) {
        this.slots = slots;
        this.model = model;
        this.texture = texture;
        this.guiTexture = guiTexture;
        this.guiHeight = guiHeight;
        this.playerInventoryY = playerInventoryY;
        this.renderYOffset = renderYOffset;
        this.openSound = openSound;
        this.soundVolume = soundVolume;
    }

    public int slots() { return slots; }
    public String model() { return model; }
    public String texture() { return texture; }
    public String guiTexture() { return guiTexture; }
    public int guiHeight() { return guiHeight; }
    public int playerInventoryY() { return playerInventoryY; }
    public double renderYOffset() { return renderYOffset; }
    public SoundEvent openSound() { return openSound.get(); }
    public float soundVolume() { return soundVolume; }
}
