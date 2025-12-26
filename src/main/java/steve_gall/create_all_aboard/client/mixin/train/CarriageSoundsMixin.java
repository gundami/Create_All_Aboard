package steve_gall.create_all_aboard.client.mixin.train;

import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.CarriageSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import steve_gall.create_all_aboard.common.content.train.CarriageExtension;
import steve_gall.create_all_aboard.common.content.train.Engine;
import steve_gall.create_all_aboard.common.init.ModSoundEvents;
import steve_gall.create_all_aboard.common.CreateAllAboard;

import java.util.List;

@Mixin(value = CarriageSounds.class, remap = false)
public class CarriageSoundsMixin
{
	@Shadow
	CarriageContraptionEntity entity;

	/**
	 * 修改所有 playIfMissing 调用中的音效参数
	 */
	@ModifyArg(
		method = "tick",
		at = @At(
			value = "INVOKE",
			target = "Lcom/simibubi/create/content/trains/entity/CarriageSounds;playIfMissing(Lnet/minecraft/client/Minecraft;Lcom/simibubi/create/content/trains/entity/CarriageSounds$LoopingSound;Lnet/minecraft/sounds/SoundEvent;)Lcom/simibubi/create/content/trains/entity/CarriageSounds$LoopingSound;",
			remap = false
		),
		index = 2,
		remap = false
	)
	private SoundEvent modifyAllSounds(SoundEvent original)
	{
		return getEngineSound(original);
	}

	/**
	 * 根据引擎类型选择音效
	 */
	private SoundEvent getEngineSound(SoundEvent original)
	{
		if (entity == null)
			return original;

		Carriage carriage = entity.getCarriage();
		if (carriage == null)
			return original;

		CarriageExtension extension = (CarriageExtension) carriage;
		List<Engine> engines = extension.getEngines();

		if (engines.isEmpty())
			return original;

		// 获取第一个引擎来判断类型
		Engine firstEngine = engines.get(0);
		String engineId = firstEngine.getRecipe().getId().getPath();

		// 判断引擎类型：电力、柴油或蒸汽
		boolean isElectric = firstEngine.getRecipe().isElectric();
		boolean isDiesel = engineId.contains("diesel");

		// 蒸汽引擎使用默认音效
		if (!isElectric && !isDiesel)
			return original;

		// 根据原始音效的路径判断是哪种音效
		String soundPath = original.getLocation().getPath();

		// 蒸汽音效处理：蒸汽引擎保持原版，电力/柴油引擎替换
		if (soundPath.contains("steam"))
		{
			// 蒸汽引擎保持原版蒸汽音效
			if (!isElectric && !isDiesel)
				return original;
			// 电力和柴油引擎使用自定义蒸汽音效
			return isElectric ? ModSoundEvents.ELECTRIC_STEAM.get() : ModSoundEvents.DIESEL_STEAM.get();
		}
		else if (soundPath.equals("train3"))
		{
			return isElectric ? ModSoundEvents.ELECTRIC_TRAIN3.get() : ModSoundEvents.DIESEL_TRAIN3.get();
		}
		else if (soundPath.equals("train2"))
		{
			return isElectric ? ModSoundEvents.ELECTRIC_TRAIN2.get() : ModSoundEvents.DIESEL_TRAIN2.get();
		}
		else if (soundPath.equals("train"))
		{
			return isElectric ? ModSoundEvents.ELECTRIC_TRAIN.get() : ModSoundEvents.DIESEL_TRAIN.get();
		}

		return original;
	}

	/**
	 * 拦截 AllSoundEvents.STEAM.playAt 调用，替换为对应引擎类型的音效
	 */
	@Redirect(
		method = "tick",
		at = @At(
			value = "INVOKE",
			target = "Lcom/simibubi/create/AllSoundEvents$SoundEntry;playAt(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/phys/Vec3;FFZ)V",
			remap = false
		),
		remap = false
	)
	private void redirectSteamSound(AllSoundEvents.SoundEntry instance, Level world, net.minecraft.world.phys.Vec3 pos, float volume, float pitch, boolean fade)
	{
		// 检查是否是STEAM音效
		if (instance != AllSoundEvents.STEAM)
		{
			instance.playAt(world, pos, volume, pitch, fade);
			return;
		}

		// 获取引擎类型
		if (entity == null)
		{
			instance.playAt(world, pos, volume, pitch, fade);
			return;
		}

		Carriage carriage = entity.getCarriage();
		if (carriage == null)
		{
			instance.playAt(world, pos, volume, pitch, fade);
			return;
		}

		CarriageExtension extension = (CarriageExtension) carriage;
		List<Engine> engines = extension.getEngines();

		if (engines.isEmpty())
		{
			instance.playAt(world, pos, volume, pitch, fade);
			return;
		}

		Engine firstEngine = engines.get(0);
		String engineId = firstEngine.getRecipe().getId().getPath();
		boolean isElectric = firstEngine.getRecipe().isElectric();
		boolean isDiesel = engineId.contains("diesel");

		// 蒸汽引擎使用原版STEAM音效
		if (!isElectric && !isDiesel)
		{
			instance.playAt(world, pos, volume, pitch, fade);
			return;
		}

		// 电力和柴油引擎播放自定义蒸汽音效
		SoundEvent customSteam = isElectric ? ModSoundEvents.ELECTRIC_STEAM.get() : ModSoundEvents.DIESEL_STEAM.get();
		world.playLocalSound(pos.x(), pos.y(), pos.z(), customSteam, net.minecraft.sounds.SoundSource.NEUTRAL, volume, pitch, fade);
	}
}
