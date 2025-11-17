package steve_gall.create_all_aboard.client.init;

import com.drmangotea.createindustry.registry.CIBlocks;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;


import com.tterrag.registrate.util.entry.ItemProviderEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import steve_gall.create_all_aboard.common.CreateAllAboard;
import steve_gall.create_all_aboard.common.compat.CompatibilityManager;
import steve_gall.create_all_aboard.common.compat.TFMGCompactPonderScenes;
import steve_gall.create_all_aboard.common.init.ModBlocks;

public class ModPonders
{
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        PonderSceneRegistrationHelper<ItemProviderEntry<?>> HELPER = helper.withKeyFunction(RegistryEntry::getId);


        HELPER.addStoryBoard(AllBlocks.TRACK_STATION, "AssemblingTrain", TFMGCompactPonderScenes::dieselTrainTutorial);
        HELPER.addStoryBoard(AllBlocks.STEAM_ENGINE, "SteamTrain", ModPonderScenes::steamEngineTutorial);
    }
}
