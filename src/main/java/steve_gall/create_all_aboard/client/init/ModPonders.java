package steve_gall.create_all_aboard.client.init;

import com.simibubi.create.AllBlocks;

import com.tterrag.registrate.util.entry.ItemProviderEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;
import steve_gall.create_all_aboard.common.init.ModBlocks;

public class ModPonders
{
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        PonderSceneRegistrationHelper<ItemProviderEntry<?>> HELPER = helper.withKeyFunction(RegistryEntry::getId);
        
        HELPER.addStoryBoard(AllBlocks.TRACK_STATION, "assembling_train", ModPonderScenes::assemblingTrainTutorial);
        HELPER.forComponents(AllBlocks.STEAM_ENGINE, ModBlocks.TRAIN_STEAM_ENGINE).addStoryBoard("steam_train", ModPonderScenes::steamEngineTutorial);
    }
}
