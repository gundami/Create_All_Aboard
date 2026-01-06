package steve_gall.create_all_aboard.common.mixin.paw;

import de.mrjulsen.wires.graph.IWireGraph;
import de.mrjulsen.wires.graph.WireGraph;
import de.mrjulsen.wires.graph.WireNode;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import steve_gall.create_all_aboard.common.compat.paw.IElectricWireNode;

/**
 * Mixin to add energy storage functionality to WireNode.
 */
@Mixin(value = WireNode.class, remap = false)
public abstract class WireNodeMixin implements IElectricWireNode {

    @Unique
    private static final String pawElectric$NBT_STORED_ENERGY = "IsPowered";

    @Unique
    private boolean pawElectric$isPowered = false;

    @Shadow
    public abstract IWireGraph getGraph();

    @Inject(method = "toNbt", at = @At("RETURN"))
    private void saveEnergy(CallbackInfoReturnable<CompoundTag> cir) {
        CompoundTag nbt = cir.getReturnValue();
        nbt.putBoolean(pawElectric$NBT_STORED_ENERGY, pawElectric$isPowered);
    }

    @Inject(method = "fromNbt", at = @At("RETURN"))
    private static void loadEnergy(IWireGraph graph, CompoundTag nbt, CallbackInfoReturnable<java.util.Optional<WireNode>> cir) {
        cir.getReturnValue().ifPresent(node -> {
            if (nbt.contains(pawElectric$NBT_STORED_ENERGY)) {
                ((IElectricWireNode) node).setPawElectric$isPowered(nbt.getBoolean(pawElectric$NBT_STORED_ENERGY));
            }
        });
    }

    @Unique
    public boolean isPawElectric$isPowered(){
        return pawElectric$isPowered;
    }

    @Unique
    public void setPawElectric$isPowered(boolean powered) {
        this.pawElectric$isPowered = powered;
    }
}
