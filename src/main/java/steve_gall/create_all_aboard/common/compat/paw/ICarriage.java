package steve_gall.create_all_aboard.common.compat.paw;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.joml.Quaternionf;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.UUID;

public interface ICarriage {
    // Pantograph mapping
    void setPantographMap(HashMap<BlockPos, UUID> pantographMap);
    HashMap<BlockPos, UUID> getPantographMap();

    void mapPantographToNetwork(BlockPos pantographPos, UUID networkUUID);
    Optional<UUID> getNetworkForPantograph(BlockPos pantographPos);

    // Electric functionality
    boolean hasElectricity(Level level);

    int getPantographCount();
    Set<BlockPos> getPantographPositions();

    // Reserved functions for wire UUID updates
    void updatePantographWireMapping(BlockPos pantographPos, UUID wireUUID);
    void updateMultiplePantographWireMappings(Map<BlockPos, UUID> mappings);
    void clearPantographWireMapping(BlockPos pantographPos);

    // Wire detection and mapping update function
    void updatePantographWireMappings(Level level);
}
