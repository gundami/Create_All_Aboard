package steve_gall.create_all_aboard.common.compat.paw;

import de.mrjulsen.wires.graph.WireNode;

import java.util.Optional;
import java.util.UUID;

/**
 * Accessor interface for electric wire graph functionality added via mixin.
 * Cast WireGraph to this interface to access electric methods.
 */
public interface IElectricWireGraph {
    Optional<WireNode> pawElectric$findNearestEnergyNode(UUID edgeId);
    void pawElectric$invalidateEnergyCache();
    void pawElectric$clearEnergyCache();
}
