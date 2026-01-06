package steve_gall.create_all_aboard.common.compat.paw;

/**
 * Accessor interface for electric wire node functionality added via mixin.
 * Cast WireNode to this interface to access electric methods.
 */
public interface IElectricWireNode {
    boolean isPawElectric$isPowered();
    void setPawElectric$isPowered(boolean powered);
}
