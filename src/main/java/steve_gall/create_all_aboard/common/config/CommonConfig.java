package steve_gall.create_all_aboard.common.config;

import java.util.Arrays;
import java.util.List;

import com.simibubi.create.AllTags.AllItemTags;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.ConfigValue;
import net.minecraftforge.fluids.FluidType;

public class CommonConfig
{
	private ForgeConfigSpec configSpec;

	public final ConfigValue<List<? extends Number>> heatSourceSpeedLimits;
	public final ConfigValue<Integer> heatSourceBlazeFuelRegularBurnTime;
	public final ConfigValue<Integer> heatSourceBlazeFuelSpecialBurnTime;

	public final ConfigValue<Float> carriageSpeedStress;
	public final ConfigValue<Integer> carriageBlocksLimit;

	public final ConfigValue<Integer> jerryCanCapacity;
	public final ConfigValue<Integer> jerryCanTransfer;

    public final ConfigValue<Float> trainMaxSpeedModifier;
    public final ConfigValue<Float> trainMaxAccelerationModifier;
    public final ConfigValue<Float> trainSpeedModifier;
    public final ConfigValue<Float> trainTurningSpeedModifier;
    public final ConfigValue<Float> trainAccelerationModifier;
    public final ConfigValue<Integer> electricTrainCapacity;
    public final ConfigValue<Integer> batteryCapacity;

    public CommonConfig()
	{
		ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

		builder.push("heat_source");
		this.heatSourceSpeedLimits = builder.defineList("speed_limit", Arrays.asList(30.0F, 40.0F, 60.0F), s -> true);
		this.heatSourceBlazeFuelRegularBurnTime = builder.comment("#" + AllItemTags.BLAZE_BURNER_FUEL_REGULAR.tag.location()).define("blaze_fuel_regular_burn_time", 1600);
		this.heatSourceBlazeFuelSpecialBurnTime = builder.comment("#" + AllItemTags.BLAZE_BURNER_FUEL_SPECIAL.tag.location()).define("blaze_fuel_speecial_burn_time", 3200);
		builder.pop();

		builder.push("carriage");
		this.carriageSpeedStress = builder.define("speed_stress", 4.0F);
		this.carriageBlocksLimit = builder.define("blocks_limit", 50);
		builder.pop();

		builder.push("jerry_can");
		this.jerryCanCapacity = builder.define("capacity", FluidType.BUCKET_VOLUME * 4);
		this.jerryCanTransfer = builder.define("transfer", FluidType.BUCKET_VOLUME);
		builder.pop();

        builder.push("train");
        this.trainSpeedModifier = builder.define("speed_ratio", 0.1F);
        this.trainAccelerationModifier = builder.define("acceleration_ratio", 0.1F);
        this.trainMaxSpeedModifier = builder.define("max_speed_ratio", 1.5F);
        this.trainMaxAccelerationModifier = builder.define("max_acceleration_ratio", 1.5F);
        this.trainTurningSpeedModifier = builder.define("turning_speed_ratio", 0.8F);
        this.electricTrainCapacity = builder.define("electric_train_capacity", 200000);
        this.batteryCapacity = builder.define("battery_capacity", 1000000);
        builder.pop();

		this.configSpec = builder.build();
	}

	public ForgeConfigSpec getConfigSpec()
	{
		return this.configSpec;
	}

}
