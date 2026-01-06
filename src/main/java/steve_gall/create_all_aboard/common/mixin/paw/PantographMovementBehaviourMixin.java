package steve_gall.create_all_aboard.common.mixin.paw;

import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import de.mrjulsen.paw.PantographsAndWires;
import de.mrjulsen.paw.blockentity.CantileverBlockEntity;
import de.mrjulsen.paw.blockentity.PantographBlockEntity;
import de.mrjulsen.paw.blockentity.PantographMovementBehaviour;
import de.mrjulsen.wires.graph.WireGraph;
import de.mrjulsen.wires.graph.WireGraphManager;
import de.mrjulsen.wires.graph.WireNode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import steve_gall.create_all_aboard.common.CreateAllAboard;
import steve_gall.create_all_aboard.common.block.entity.ElectricChargerBlockEntity;
import steve_gall.create_all_aboard.common.compat.paw.ICarriage;
import steve_gall.create_all_aboard.common.content.train.CarriageExtension;
import steve_gall.create_all_aboard.common.content.train.ElectricityStorage;

import java.util.UUID;

import static de.mrjulsen.wires.WiresApi.PAW_CATENARY_WIRES;

/**
 * Mixin to add electrical functionality to PantographMovementBehaviour.
 */
@Mixin(value = PantographMovementBehaviour.class, remap = false)
public class PantographMovementBehaviourMixin {

    @Inject(method = "tick", at = @At("HEAD"))
    private void addElectricalTick(MovementContext context, CallbackInfo ci) {
        try {
            // Server side - update pantograph wire mappings
            if (!context.contraption.entity.level().isClientSide()) {
                //CreateAllAboard.LOGGER.warn("IsExpandable: {}", context.blockEntityData.getBoolean("IsExpandable"));
                if (context.contraption.entity instanceof CarriageContraptionEntity carriageEntity) {
                    if (!context.blockEntityData.getBoolean("IsExpandable"))
                        return;

                    ICarriage carriage = (ICarriage) carriageEntity.getCarriage();
                    carriage.updatePantographWireMappings(context.contraption.entity.level());
                    if (!carriage.getPantographMap().isEmpty()) {
                        UUID nodeId = carriage.getPantographMap().values().iterator().next();

                        // Only proceed if we have a valid node ID
                        if (nodeId != null) {
                            WireGraph wireGraph = WireGraphManager.get(context.contraption.entity.level(), PAW_CATENARY_WIRES);
                            WireNode node = wireGraph.getNode(nodeId);

                            // Check if the node exists in the wire graph
                            if (node != null) {
                                Vector3f vector3f = node.getPos();
                                BlockEntity be = context.world.getBlockEntity(new BlockPos((int) vector3f.x(), (int) vector3f.y(), (int) vector3f.z()));
                                if (be instanceof CantileverBlockEntity cantileverBlockEntity) {
                                    if (context.world.getBlockEntity(cantileverBlockEntity.getBlockPos().relative(cantileverBlockEntity.getBlockState().getValue(HorizontalDirectionalBlock.FACING).getOpposite())) instanceof ElectricChargerBlockEntity electricChargerBlockEntity){
                                        CarriageExtension carriageExtension = ((CarriageExtension)carriageEntity.getCarriage());
                                        int engineNumb = carriageExtension.getEngines().size();
                                        int chargeAmount = carriageExtension.getElectricityStorage().charge(engineNumb*1000,false);
                                        electricChargerBlockEntity.requestPower(carriageEntity.getUUID(),chargeAmount);

                                    }
                                }
                            }
                        }
                    }
//                    PantographsAndWires.LOGGER.warn("Pantograph count: {}, mappings: {}",
//                            carriage.getPantographCount(),
//                            carriage.getPantographMap().values());
                }
            }
        } catch (NoClassDefFoundError e) {
            // Ignore if GeckoLib is not present
            PantographsAndWires.LOGGER.warn("Failed to update pantograph: {}", e.getMessage());
        }
    }
}
