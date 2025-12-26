package steve_gall.create_all_aboard.common.mixin.train;

import java.util.ArrayList;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.graph.DimensionPalette;
import com.simibubi.create.content.trains.graph.TrackGraph;
import net.createmod.catnip.nbt.NBTHelper;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import steve_gall.create_all_aboard.common.CreateAllAboard;
import steve_gall.create_all_aboard.common.content.train.CarriageExtension;
import steve_gall.create_all_aboard.common.content.train.ElectricityStorage;
import steve_gall.create_all_aboard.common.content.train.Engine;
import steve_gall.create_all_aboard.common.content.train.HeatSource;

@Mixin(value = Carriage.class, remap = false)
public abstract class CarriageMixin implements CarriageExtension
{
	@Inject(method = "read", at = @At(value = "TAIL"), cancellable = true)
	private static void read(CompoundTag tag, TrackGraph graph, DimensionPalette dimensions, CallbackInfoReturnable<Carriage> cir)
	{
		CarriageExtension extension = (CarriageExtension) cir.getReturnValue();
		extension.getEngines().addAll(NBTHelper.readCompoundList(tag.getList("engines", Tag.TAG_COMPOUND), Engine::new));
		extension.getHeatSources().addAll(NBTHelper.readCompoundList(tag.getList("heatSources", Tag.TAG_COMPOUND), HeatSource::new));

		// 读取电力存储
		if (tag.contains("electricityStorage"))
		{
			extension.getElectricityStorage().readNbt(tag.getCompound("electricityStorage"));
		}
	}

	@Inject(method = "write", at = @At(value = "TAIL"), cancellable = true)
	private void write(DimensionPalette dimensions, CallbackInfoReturnable<CompoundTag> cir)
	{
		CompoundTag tag = cir.getReturnValue();
		tag.put("engines", NBTHelper.writeCompoundList(this.getEngines(), Engine::toNbt));
		tag.put("heatSources", NBTHelper.writeCompoundList(this.getHeatSources(), HeatSource::toNbt));

		// 写入电力存储
		if (this.electricityStorage.getCapacity() > 0)
		{
			tag.put("electricityStorage", this.electricityStorage.writeNbt());
		}
        CreateAllAboard.LOGGER.warn("write {}", tag);
	}

	@Unique
	private List<Engine> engines = new ArrayList<>();

	@Unique
	private List<HeatSource> heatSources = new ArrayList<>();

	@Unique
	private ElectricityStorage electricityStorage = new ElectricityStorage();

	@Override
	@Unique
	public List<Engine> getEngines()
	{
		return this.engines;
	}

	@Override
	@Unique
	public List<HeatSource> getHeatSources()
	{
		return this.heatSources;
	}

	@Override
	@Unique
	public ElectricityStorage getElectricityStorage()
	{
		return this.electricityStorage;
	}

}
