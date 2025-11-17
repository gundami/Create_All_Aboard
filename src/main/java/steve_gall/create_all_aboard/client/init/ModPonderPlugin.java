package steve_gall.create_all_aboard.client.init;

import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.resources.ResourceLocation;
import steve_gall.create_all_aboard.common.CreateAllAboard;

public class ModPonderPlugin implements PonderPlugin {
    @Override
    public String getModId() {
        return CreateAllAboard.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ModPonders.register(helper);
    }
    public static void registerPlugin() {
        PonderIndex.addPlugin(new ModPonderPlugin());
    }
}
