package steve_gall.create_all_aboard.common.compat;

import com.drmangotea.createindustry.registry.CIBlocks;
import com.tterrag.registrate.util.entry.ItemProviderEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

public class TFMGCompactPonders {
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        PonderSceneRegistrationHelper<ItemProviderEntry<?>> HELPER = helper.withKeyFunction(RegistryEntry::getId);


        HELPER.addStoryBoard(CIBlocks.DIESEL_ENGINE, "DieselTrain", TFMGCompactPonderScenes::dieselTrainTutorial);
        HELPER.forComponents(CIBlocks.DIESEL_ENGINE)
                .addStoryBoard("DieselTrain", TFMGCompactPonderScenes::overheatMechanicTutorial);
    }
}
