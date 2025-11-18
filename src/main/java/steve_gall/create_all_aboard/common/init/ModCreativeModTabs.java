package steve_gall.create_all_aboard.common.init;

import com.simibubi.create.AllCreativeModeTabs;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import steve_gall.create_all_aboard.common.CreateAllAboard;

import static steve_gall.create_all_aboard.common.CreateAllAboard.REGISTRATE;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModCreativeModTabs
{
	public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CreateAllAboard.MOD_ID);

    public static final RegistryObject<CreativeModeTab> BASE_CREATIVE_TAB = TABS.register("create_all_aboard_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.JERRYCAN.get()))
                    .title(Component.literal("Create: All Aboard")).
                    displayItems((displayParams, output) ->{
                        for (RegistryEntry<Block> entry : REGISTRATE.getAll(Registries.BLOCK)) {
                            if (CreateRegistrate.isInCreativeTab(entry, AllCreativeModeTabs.BASE_CREATIVE_TAB))
                                output.accept(entry.get().asItem());
                        }

                        for (RegistryEntry<Item> entry : REGISTRATE.getAll(Registries.ITEM)) {
                            if (CreateRegistrate.isInCreativeTab(entry, AllCreativeModeTabs.BASE_CREATIVE_TAB))
                                output.accept(entry.get());
                        }
                    })
                    .build());
    public static void register(IEventBus modEventBus) {
        TABS.register(modEventBus);
    }
}
