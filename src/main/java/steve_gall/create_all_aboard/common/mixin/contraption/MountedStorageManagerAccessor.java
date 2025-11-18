package steve_gall.create_all_aboard.common.mixin.contraption;

import java.util.Map;

import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorage;
import com.simibubi.create.content.contraptions.MountedStorageManager;

import net.minecraft.core.BlockPos;

@Mixin(value = MountedStorageManager.class, remap = false)
public interface MountedStorageManagerAccessor
{
	@Accessor("fluidsBuilder")
    Map<BlockPos, MountedFluidStorage> getFluidsBuilder();
}
