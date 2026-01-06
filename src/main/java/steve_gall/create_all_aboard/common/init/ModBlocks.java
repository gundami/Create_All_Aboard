package steve_gall.create_all_aboard.common.init;

import com.simibubi.create.AllCreativeModeTabs;
import com.simibubi.create.foundation.data.SharedProperties;

import com.tterrag.registrate.util.entry.BlockEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries.Keys;
import net.minecraftforge.registries.RegistryObject;
import steve_gall.create_all_aboard.common.CreateAllAboard;
import steve_gall.create_all_aboard.common.block.ElectricChargerBlock;
import steve_gall.create_all_aboard.common.block.TrainSteamEngineBlock;

import static com.simibubi.create.foundation.data.ModelGen.customItemModel;
import static steve_gall.create_all_aboard.common.CreateAllAboard.REGISTRATE;

public class ModBlocks
{
    static {
        REGISTRATE.setCreativeTab(AllCreativeModeTabs.BASE_CREATIVE_TAB);
    }
	public static final BlockEntry<TrainSteamEngineBlock> TRAIN_STEAM_ENGINE =
            REGISTRATE.block("train_steam_engine", TrainSteamEngineBlock::new)
                    .properties(properties -> BlockBehaviour.Properties.copy(SharedProperties.copperMetal()))
                    .item()
                    .transform(customItemModel())
                    .register();
    public static final BlockEntry<ElectricChargerBlock> ELECTRIC_CHARGER =
            REGISTRATE.block("electric_charger", ElectricChargerBlock::new)
                    .properties(properties -> BlockBehaviour.Properties.copy(SharedProperties.copperMetal()))
                    .item()
                    .transform(customItemModel())
                    .register();

    public static void register() {}
}
