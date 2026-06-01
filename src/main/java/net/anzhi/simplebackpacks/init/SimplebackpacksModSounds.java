
/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.anzhi.simplebackpacks.init;

import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.DeferredRegister;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.ResourceLocation;

import net.anzhi.simplebackpacks.SimplebackpacksMod;

public class SimplebackpacksModSounds {
	public static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, SimplebackpacksMod.MODID);
	public static final RegistryObject<SoundEvent> ARMADILLOSOUND = REGISTRY.register("armadillosound", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("simplebackpacks", "armadillosound")));
}
