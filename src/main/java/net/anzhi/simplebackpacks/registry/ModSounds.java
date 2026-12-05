package net.anzhi.simplebackpacks.registry;

import net.anzhi.simplebackpacks.SimpleBackpacks;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, SimpleBackpacks.MOD_ID);

    public static final RegistryObject<SoundEvent> ARMADILLO = REGISTRY.register("armadillosound",
            () -> SoundEvent.createVariableRangeEvent(SimpleBackpacks.id("armadillosound")));

    private ModSounds() {
    }
}
