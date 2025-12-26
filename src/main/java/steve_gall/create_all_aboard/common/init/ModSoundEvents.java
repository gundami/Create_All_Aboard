package steve_gall.create_all_aboard.common.init;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import steve_gall.create_all_aboard.common.CreateAllAboard;

public class ModSoundEvents
{
	public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, CreateAllAboard.MOD_ID);

	// 柴油引擎音效
	public static final RegistryObject<SoundEvent> DIESEL_STEAM = createSoundEvent("diesel.steam");
	public static final RegistryObject<SoundEvent> DIESEL_TRAIN = createSoundEvent("diesel.train");
	public static final RegistryObject<SoundEvent> DIESEL_TRAIN2 = createSoundEvent("diesel.train2");
	public static final RegistryObject<SoundEvent> DIESEL_TRAIN3 = createSoundEvent("diesel.train3");

	// 电力引擎音效
	public static final RegistryObject<SoundEvent> ELECTRIC_STEAM = createSoundEvent("electric.steam");
	public static final RegistryObject<SoundEvent> ELECTRIC_TRAIN = createSoundEvent("electric.train");
	public static final RegistryObject<SoundEvent> ELECTRIC_TRAIN2 = createSoundEvent("electric.train2");
	public static final RegistryObject<SoundEvent> ELECTRIC_TRAIN3 = createSoundEvent("electric.train3");

	private static RegistryObject<SoundEvent> createSoundEvent(String name)
	{
		ResourceLocation id = new ResourceLocation(CreateAllAboard.MOD_ID, name);
		return SOUND_EVENTS.register(name.replace(".", "_"), () -> SoundEvent.createVariableRangeEvent(id));
	}
}
