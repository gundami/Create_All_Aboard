package steve_gall.create_all_aboard.common.block.entity;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import de.mrjulsen.paw.blockentity.CantileverBlockEntity;
import de.mrjulsen.wires.graph.WireGraph;
import de.mrjulsen.wires.graph.WireGraphManager;
import de.mrjulsen.wires.graph.WireNode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.patryk3211.powergrid.electricity.base.ElectricBlockEntity;
import org.patryk3211.powergrid.electricity.sim.ElectricWire;
import steve_gall.create_all_aboard.common.CreateAllAboard;
import steve_gall.create_all_aboard.common.compat.paw.IElectricWireNode;
import steve_gall.create_all_aboard.common.init.ModBlockEntityTypes;

import java.util.*;

import static de.mrjulsen.wires.WiresApi.PAW_CATENARY_WIRES;

public class ElectricChargerBlockEntity extends ElectricBlockEntity implements IHaveGoggleInformation {
    private static final float MINIMUM_VOLTAGE = 500.0f;
    private static final float IDLE_RESISTANCE = 50000f;
    private static final float MIN_RESISTANCE = 10.0f;

    private boolean connected = false;
    private ElectricWire wire;
    public boolean powered;

    private float currentVoltage = 0.0f;
    private float currentCurrent = 0.0f;
    private float currentResistance = IDLE_RESISTANCE;

    private final Map<UUID, Float> powerRequests = new HashMap<>();

    public ElectricChargerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntityTypes.ELECTRIC_CHARGER.get(), pos, state);
        this.powered = false;

    }

    @Override
    public void buildCircuit(CircuitBuilder builder) {
        builder.setTerminalCount(2);
        wire = builder.connect(IDLE_RESISTANCE, builder.terminalNode(0), builder.terminalNode(1));
    }
    @Override
    public void electricalTick() {
        currentVoltage = Math.abs(wire.potentialDifference());
        currentCurrent = Math.abs(wire.current());
        powered = currentVoltage >= MINIMUM_VOLTAGE;
        if (connected){
            if (!powered){
                resetToIdle();
                powerRequests.clear();
                return;
            }
            if (!powerRequests.isEmpty()) {
                float totalPower = 0;
                for (float power : powerRequests.values()) {
                    totalPower += power;
                }
                float targetResistance = (currentVoltage * currentVoltage) / totalPower;
                targetResistance = Math.max(MIN_RESISTANCE, Math.min(targetResistance, IDLE_RESISTANCE));

                if (Math.abs(targetResistance - currentResistance) > 0.1f) {
                    currentResistance = currentResistance * 0.75f + targetResistance * 0.25f;
                    wire.setResistance(currentResistance);
                }
            }else {
                if (currentResistance != IDLE_RESISTANCE) {
                    currentResistance = IDLE_RESISTANCE;
                    wire.setResistance(IDLE_RESISTANCE);
                }
            }
            powerRequests.clear();
        }


        Level level = this.getLevel();
        if (level == null || level.isClientSide) return;
        BlockState state = this.getBlockState();

        Direction facing = state.getValue(HorizontalDirectionalBlock.FACING);

        BlockPos frontPos = this.getBlockPos().relative(facing);
        BlockEntity frontBE = level.getBlockEntity(frontPos);

        if (frontBE instanceof CantileverBlockEntity target) {
            connected = true;
            WireGraph wireGraph = WireGraphManager.get(getLevel(), PAW_CATENARY_WIRES);
            if (target.getNodeId() != null) {
                WireNode wireNode = wireGraph.getNode(target.getNodeId().id());
                if (wireNode!= null)
                    ((IElectricWireNode)wireNode).setPawElectric$isPowered(inSafeVoltageRange());
            }
        }else {
            connected = false;
        }

    }

    public boolean requestPower(@NonNull UUID contraptionID, float powerWatts) {
        if (!powered) {
            return false;
        }
        powerWatts = Math.max(0, powerWatts);
        powerRequests.merge(contraptionID, powerWatts, Float::sum);
        return true;
    }

    public boolean isPowered() {
        return powered;
    }

    private void resetToIdle() {
        if (currentResistance != IDLE_RESISTANCE) {
            currentResistance = IDLE_RESISTANCE;
            wire.setResistance(IDLE_RESISTANCE);
        }
    }

    public float getCurrentVoltage() {
        return currentVoltage;
    }

    public float getCurrentCurrent() {
        return currentCurrent;
    }

    public boolean inSafeVoltageRange() {
        return currentVoltage >= MINIMUM_VOLTAGE * 1.1f;
    }
}
