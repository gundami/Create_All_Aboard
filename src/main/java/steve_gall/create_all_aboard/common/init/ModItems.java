package steve_gall.create_all_aboard.common.init;

import java.util.function.Function;

import com.simibubi.create.AllCreativeModeTabs;
import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.TooltipModifier;

import com.tterrag.registrate.util.entry.ItemEntry;
import net.createmod.catnip.lang.FontHelper;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries.Keys;
import net.minecraftforge.registries.RegistryObject;
import steve_gall.create_all_aboard.common.CreateAllAboard;
import steve_gall.create_all_aboard.common.block.TrainSteamEngineBlock;
import steve_gall.create_all_aboard.common.item.JerrycanItem;

import static steve_gall.create_all_aboard.common.CreateAllAboard.REGISTRATE;

public class ModItems
{
    static {
        REGISTRATE.setCreativeTab(AllCreativeModeTabs.BASE_CREATIVE_TAB);
    }

	public static final ItemEntry<JerrycanItem> JERRYCAN = REGISTRATE.item("jerrycan", JerrycanItem::new).properties(properties -> properties.stacksTo(1)).register();

    public static void register() {}
}
