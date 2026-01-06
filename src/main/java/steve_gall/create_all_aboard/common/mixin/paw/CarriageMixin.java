package steve_gall.create_all_aboard.common.mixin.paw;

import java.util.*;

import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.foundation.collision.Matrix3d;
import de.mrjulsen.paw.PantographsAndWires;
import de.mrjulsen.paw.registry.ModBlocks;
import de.mrjulsen.wires.WireCollision;
import de.mrjulsen.wires.debug.WireDebugRenderer;
import de.mrjulsen.wires.graph.*;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.Carriage.DimensionalCarriageEntity;
import com.simibubi.create.content.trains.entity.CarriageContraption;
import com.simibubi.create.content.trains.graph.DimensionPalette;
import com.simibubi.create.content.trains.graph.TrackGraph;

import de.mrjulsen.wires.WiresApi;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import steve_gall.create_all_aboard.common.CreateAllAboard;
import steve_gall.create_all_aboard.common.compat.paw.ICarriage;
import steve_gall.create_all_aboard.common.compat.paw.IElectricWireGraph;
import steve_gall.create_all_aboard.common.compat.paw.IElectricWireNode;

import static de.mrjulsen.paw.blockentity.PantographBlockEntity.*;
import static steve_gall.create_all_aboard.common.util.PawUtil.*;

@Mixin(value = Carriage.class, remap = false)
public abstract class CarriageMixin implements ICarriage {

    @Unique private final HashMap<BlockPos, UUID> pantographMap = new HashMap<>();
    @Unique private final Object pantographMapLock = new Object();

    @Shadow public abstract DimensionalCarriageEntity getDimensional(Level level);

    @Shadow
    private Map<ResourceKey<Level>, DimensionalCarriageEntity> entities;

    @Inject(method = "setContraption", at = @At("TAIL"))
    private void captureInitialData(Level level, CarriageContraption contraption, CallbackInfo ci, @Local DimensionalCarriageEntity dimensional) {
        initializePantographMap(scanContraptionForPantographs(contraption));
    }

    @Inject(method = "write", at = @At("RETURN"))
    private void saveEnhancedData(DimensionPalette dimensions, CallbackInfoReturnable<CompoundTag> cir) {
        CompoundTag tag = cir.getReturnValue();
        // Save pantograph map as compound structure
        CompoundTag pantographMapTag = new CompoundTag();
        synchronized (pantographMapLock) {
            for (Map.Entry<BlockPos, UUID> entry : pantographMap.entrySet()) {
                CompoundTag posTag = NbtUtils.writeBlockPos(entry.getKey());
                UUID nodeId = entry.getValue() != null ? entry.getValue() : new UUID(0L, 0L);
                posTag.putUUID("NodeID", nodeId);
                pantographMapTag.put(entry.getKey().toString(), posTag);
            }
        }
        tag.put("PantographMap", pantographMapTag);
    }

    @Inject(method = "read", at = @At("RETURN"))
    private static void loadEnhancedData(CompoundTag tag, TrackGraph graph, DimensionPalette dimensions, CallbackInfoReturnable<Carriage> cir) {
        Carriage carriage = cir.getReturnValue();
        ICarriage electricCarriage = (ICarriage) carriage;

        // Load pantograph map
        if (tag.contains("PantographMap")) {
            CompoundTag mapTag = tag.getCompound("PantographMap");
            HashMap<BlockPos, UUID> pantographMap = new HashMap<>();

            for (String key : mapTag.getAllKeys()) {
                CompoundTag posTag = mapTag.getCompound(key);
                BlockPos pos = NbtUtils.readBlockPos(posTag);
                UUID nodeId = posTag.getUUID("NodeID");
                UUID networkUUID = (nodeId.getMostSignificantBits() == 0L && nodeId.getLeastSignificantBits() == 0L) ? null : nodeId;
                pantographMap.put(pos, networkUUID);
            }
            electricCarriage.setPantographMap(pantographMap);
        }
    }

    @Unique
    private void initializePantographMap(Set<BlockPos> pantographs) {
        synchronized (pantographMapLock) {
            pantographMap.clear();
            for (BlockPos pos : pantographs) {
                // Initialize with null UUID - will be updated when network connections are detected
                pantographMap.put(pos, null);
            }
        }
    }

    @Override
    public void setPantographMap(HashMap<BlockPos, UUID> pantographMap) {
        synchronized (pantographMapLock) {
            this.pantographMap.clear();
            if (pantographMap != null) {
                this.pantographMap.putAll(pantographMap);
            }
        }
    }

    @Override
    public HashMap<BlockPos, UUID> getPantographMap() {
        synchronized (pantographMapLock) {
            return new HashMap<>(pantographMap);
        }
    }

    @Override
    public void mapPantographToNetwork(BlockPos pantographPos, UUID networkUUID) {
        synchronized (pantographMapLock) {
            pantographMap.put(pantographPos, networkUUID);
        }
    }

    @Override
    public Optional<UUID> getNetworkForPantograph(BlockPos pantographPos) {
        synchronized (pantographMapLock) {
            return Optional.ofNullable(pantographMap.get(pantographPos));
        }
    }

    @Override
    public boolean hasElectricity(Level level) {
        DimensionalCarriageEntity dce = getDimensional(level);
        if (dce == null) return false;

        synchronized (pantographMapLock) {
            for (Map.Entry<BlockPos, UUID> entry : pantographMap.entrySet()) {
                UUID nodeId = entry.getValue();
                if (nodeId != null) {
                    WireGraph wireGraph = WireGraphManager.get(level, WiresApi.PAW_CATENARY_WIRES);
                    WireNode node = wireGraph.getNode(nodeId);
                    if (node != null && ((IElectricWireNode) node).isPawElectric$isPowered()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public int getPantographCount() {
        synchronized (pantographMapLock) {
            return pantographMap.size();
        }
    }

    @Override
    public Set<BlockPos> getPantographPositions() {
        synchronized (pantographMapLock) {
            return new HashSet<>(pantographMap.keySet());
        }
    }


    /**
     * Scans the contraption for pantograph blocks and returns their positions.
     */
    @Unique
    private Set<BlockPos> scanContraptionForPantographs(CarriageContraption contraption) {
        Set<BlockPos> pantographs = new HashSet<>();

        try {
            // Scan contraption blocks for pantograph blocks
            contraption.getBlocks().forEach((pos, info) -> {
                PantographsAndWires.LOGGER.warn("Block: {}", info.state().getBlock().toString());
                if (info.state().getBlock() == ModBlocks.PANTOGRAPH.get()) {
                    pantographs.add(pos);
                }
            });
        } catch (Exception e) {
            // Fallback to empty set if scanning fails
        }

        return pantographs;
    }

    /**
     * Reserved function to update wire UUID for a specific pantograph position.
     */
    @Unique
    @Override
    public void updatePantographWireMapping(BlockPos pantographPos, UUID wireUUID) {
        synchronized (pantographMapLock) {
            if (pantographMap.containsKey(pantographPos)) {
                pantographMap.put(pantographPos, wireUUID);
            }
        }
    }

    /**
     * Reserved function to batch update multiple pantograph wire mappings.
     */
    @Unique
    @Override
    public void updateMultiplePantographWireMappings(Map<BlockPos, UUID> mappings) {
        synchronized (pantographMapLock) {
            for (Map.Entry<BlockPos, UUID> entry : mappings.entrySet()) {
                if (pantographMap.containsKey(entry.getKey())) {
                    pantographMap.put(entry.getKey(), entry.getValue());
                }
            }
        }
    }

    /**
     * Reserved function to clear wire UUID for a specific pantograph position.
     */
    @Unique
    @Override
    public void clearPantographWireMapping(BlockPos pantographPos) {
        synchronized (pantographMapLock) {
            if (pantographMap.containsKey(pantographPos)) {
                pantographMap.put(pantographPos, null);
            }
        }
    }

    /**
     * Updates pantograph mappings by detecting wires above pantographs and storing nearest energy node UUIDs.
     */
    @Unique
    @Override
    public void updatePantographWireMappings(Level level) {
        DimensionalCarriageEntity dce = getDimensional(level);
        if (dce == null) return;
        WireGraph wireGraph = WireGraphManager.get(level, WiresApi.PAW_CATENARY_WIRES);

        synchronized (pantographMapLock) {
            for (Map.Entry<BlockPos, UUID> entry : pantographMap.entrySet()) {
                BlockPos pantographPos = entry.getKey();

                assert dce.entity.get() != null;
                UUID wireUUID = getContactedEdgeFromCarriage(dce.entity.get(), pantographPos);
                //PantographsAndWires.LOGGER.warn("BlockPos: {} wireUUIDs: {}", entry.getKey(), wireUUID);

                if (wireUUID!= null) {
                    Optional<WireNode> nearestEnergyNode = ((IElectricWireGraph)wireGraph).pawElectric$findNearestEnergyNode(wireUUID);
                    if (nearestEnergyNode.isPresent()) {
                        UUID energyNodeUUID = nearestEnergyNode.get().getId();
                        pantographMap.put(pantographPos, energyNodeUUID);
                        //PantographsAndWires.LOGGER.info("Updated pantograph at {} with energy node: {}",
//                            pantographPos, energyNodeUUID);
                    } else {
                        pantographMap.put(pantographPos, null);
                    }
                } else {
                    pantographMap.put(pantographPos, null);
                }
            }
        }
    }

    @Unique
    public UUID getContactedEdgeFromCarriage(CarriageContraptionEntity entity, BlockPos relativePos) {
        Level level = entity.level();
        ServerLevel serverLevel = (ServerLevel) level;
        WireGraph wireGraph = WireGraphManager.get(level, WiresApi.PAW_CATENARY_WIRES);
        double deltaYawRad = Math.toRadians(entity.yaw - entity.getInitialYaw());
        double cos = Math.cos(deltaYawRad);
        double sin = Math.sin(deltaYawRad);

        double x = cos * relativePos.getX() - sin * relativePos.getZ() + entity.position().x();
        double y = relativePos.getCenter().y() + entity.position().y() + MIN_HEIGHT + MAX_HEIGHT/2;
        double z = sin * relativePos.getX() + cos * relativePos.getZ() + entity.position().z();

        Vec3 pantographPos = new Vec3(x, y, z);
        //CreateAllAboard.LOGGER.warn("Pantograph center Pos: {}", pantographPos);

        //spawnArrowParticles(level,pantographPos,angleToVec(entity.yaw,entity.pitch),4,10);

        Vec3[] rangeCorners = generateCuboid(pantographPos,angleToVec(entity.yaw,entity.pitch),MAX_WIDTH,MAX_HEIGHT,FORWARD_OFFSET);
        AABB aabb = fromCorners(rangeCorners);
//        renderCube(serverLevel,ParticleTypes.END_ROD,generateCuboid(pantographPos,angleToVec(entity.yaw,entity.pitch),MAX_WIDTH,MAX_HEIGHT,FORWARD_OFFSET),10);
//
//        renderCube(serverLevel, ParticleTypes.DRAGON_BREATH,getCorners(aabb),10);

        for (BlockPos blockPos: getBlocksFromAABB(aabb)){
            //serverLevel.sendParticles(ParticleTypes.FLAME,blockPos.getCenter().x(),blockPos.getCenter().y(),blockPos.getCenter().z(),1,0.0,0.0,0.0,0.0);
            if (!wireGraph.getCollisionsInBlock(blockPos).isEmpty()){
                WireEdge wireEdge = wireGraph.getEdge(wireGraph.getCollisionsInBlock(blockPos).iterator().next().getId());
                //spawnLine(serverLevel,ParticleTypes.COMPOSTER,new Vec3(wireGraph.getNode(wireEdge.getNodeAId()).getPos()),new Vec3(wireGraph.getNode(wireEdge.getNodeBId()).getPos()),20);
                return wireEdge.getId();
            }
        }
        return null;
    }
}