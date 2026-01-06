package steve_gall.create_all_aboard.common.mixin.paw;

import com.google.common.collect.Multimap;
import de.mrjulsen.wires.graph.WireEdge;
import de.mrjulsen.wires.graph.WireGraph;
import de.mrjulsen.wires.graph.WireNode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import steve_gall.create_all_aboard.common.block.entity.ElectricChargerBlockEntity;
import steve_gall.create_all_aboard.common.compat.paw.IElectricWireGraph;
import steve_gall.create_all_aboard.common.compat.paw.IElectricWireNode;

import java.util.*;

/**
 * Mixin to add energy search functionality to WireGraph using BFS.
 */
@Mixin(value = WireGraph.class, remap = false)
public abstract class WireGraphMixin implements IElectricWireGraph {

    @Shadow
    @Final
    private Map<UUID, WireNode> nodes;

    @Shadow
    @Final
    private Map<UUID, WireEdge> edges;

    @Shadow
    @Final
    private Multimap<WireNode, WireEdge> edgesByNode;

    @Shadow
    @Final
    private Level level;
    @Unique
    private volatile WireNode pawElectric$cachedEnergyNode = null;

    @Unique
    private volatile long pawElectric$lastCacheTime = 0;

    @Unique
    private static final long pawElectric$CACHE_TIMEOUT_MS = 5000; // 5 second timeout

    /**
     * Helper method to call setDirty() from parent SavedData class
     */
    @Unique
    private void pawElectric$setDirty() {
        ((WireGraph) (Object) this).setDirty();
    }

    /**
     * Checks if the cached energy node is still valid.
     */
    @Unique
    private boolean pawElectric$isCacheValid() {
        WireNode cached = this.pawElectric$cachedEnergyNode;
        return cached != null &&
               ((IElectricWireNode) cached).isPawElectric$isPowered() &&
               nodes.containsKey(cached.getId()) &&
               (System.currentTimeMillis() - pawElectric$lastCacheTime) < pawElectric$CACHE_TIMEOUT_MS;
    }

    /**
     * Updates the energy search cache with the provided node.
     */
    @Unique
    private synchronized void pawElectric$updateCache(WireNode node) {
        this.pawElectric$cachedEnergyNode = node;
        this.pawElectric$lastCacheTime = System.currentTimeMillis();
    }

    /**
     * Invalidates the energy search cache.
     */
    @Unique
    public void pawElectric$invalidateEnergyCache() {
        this.pawElectric$cachedEnergyNode = null;
        this.pawElectric$lastCacheTime = 0;
    }

    /**
     * Clears the energy search cache completely.
     */
    @Unique
    public void pawElectric$clearEnergyCache() {
        pawElectric$invalidateEnergyCache();
    }

    /**
     * Finds the nearest wirenode with non-zero energy from the given edge.
     * Uses BFS to find the shortest path through the wire graph topology.
     */
    @Unique
    public Optional<WireNode> pawElectric$findNearestEnergyNode(UUID edgeId) {
        // Check cache validity first
        if (pawElectric$isCacheValid()) {
            return Optional.of(pawElectric$cachedEnergyNode);
        }

        // Get the edge and its connected nodes
        WireEdge edge = edges.get(edgeId);
        if (edge == null) {
            return Optional.empty();
        }

        // Get both nodes connected to this edge
        UUID nodeAId = edge.getNodeAId();
        UUID nodeBId = edge.getNodeBId();

        // Check both nodes for energy first
        WireNode nodeA = nodes.get(nodeAId);
        WireNode nodeB = nodes.get(nodeBId);

        if (nodeA != null && ((IElectricWireNode) nodeA).isPawElectric$isPowered()) {
            pawElectric$updateCache(nodeA);
            return Optional.of(nodeA);
        }
        if (nodeB != null && ((IElectricWireNode) nodeB).isPawElectric$isPowered()) {
            pawElectric$updateCache(nodeB);
            return Optional.of(nodeB);
        }

        // Neither connected node has energy, perform BFS from both nodes
        Optional<WireNode> result = pawElectric$performBfsEnergySearchFromEdge(nodeAId, nodeBId);
        result.ifPresent(this::pawElectric$updateCache);
        return result;
    }

    /**
     * Performs BFS energy search starting from both nodes of an edge simultaneously.
     */
    @Unique
    private Optional<WireNode> pawElectric$performBfsEnergySearchFromEdge(UUID nodeAId, UUID nodeBId) {
        if (nodeAId == null || nodeBId == null) {
            return Optional.empty();
        }

        Queue<UUID> queue = new LinkedList<>();
        Set<UUID> visited = new HashSet<>();

        // Add both nodes to start the search
        queue.offer(nodeAId);
        queue.offer(nodeBId);
        visited.add(nodeAId);
        visited.add(nodeBId);

        while (!queue.isEmpty()) {
            UUID currentNodeId = queue.poll();
            WireNode currentNode = nodes.get(currentNodeId);
            if (currentNode == null) continue;

            // Check if current node has energy
            if (((IElectricWireNode) currentNode).isPawElectric$isPowered() && validateCharger(currentNode)) {
                return Optional.of(currentNode);
            }

            // Get all edges connected to this node
            Collection<WireEdge> connectedEdges = edgesByNode.get(currentNode);
            if (connectedEdges == null) continue;

            for (WireEdge edge : connectedEdges) {
                UUID otherNodeId = edge.getNodeAId().equals(currentNodeId)
                    ? edge.getNodeBId() : edge.getNodeAId();

                if (!visited.contains(otherNodeId)) {
                    WireNode otherNode = nodes.get(otherNodeId);
                    if (otherNode != null && ((IElectricWireNode) otherNode).isPawElectric$isPowered() && validateCharger(otherNode)) {
                        return Optional.of(otherNode);
                    }
                    queue.offer(otherNodeId);
                    visited.add(otherNodeId);
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Invalidate energy cache when nodes are removed
     */
    @Inject(method = "removeNode", at = @At("TAIL"))
    private void invalidateCacheOnNodeRemove(UUID id, Vector3f breakPos, Optional<Player> player, CallbackInfo ci) {
        if (pawElectric$cachedEnergyNode != null && pawElectric$cachedEnergyNode.getId().equals(id)) {
            pawElectric$invalidateEnergyCache();
        }
    }

    @Unique
    private boolean validateCharger(WireNode wireNode){
        BlockPos blockPos = new BlockPos((int) wireNode.getPos().x, (int) wireNode.getPos().y, (int) wireNode.getPos().z);
        Direction back = level.getBlockState(blockPos).getValue(HorizontalDirectionalBlock.FACING).getOpposite();
        if (level.getBlockEntity(blockPos.relative(back)) != null
                && level.getBlockEntity(blockPos.relative(back)) instanceof ElectricChargerBlockEntity chargerBlockEntity){
            return chargerBlockEntity.inSafeVoltageRange();
        }else
            return false;
    }
}
