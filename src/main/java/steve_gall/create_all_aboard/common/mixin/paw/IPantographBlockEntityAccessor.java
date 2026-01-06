package steve_gall.create_all_aboard.common.mixin.paw;

import net.minecraft.core.BlockPos;
import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.Set;

@Mixin(de.mrjulsen.paw.blockentity.PantographBlockEntity.class)
public interface IPantographBlockEntityAccessor {
    @Invoker("findIntersectingBlocks")
    static Set<BlockPos> invokeFindIntersectingBlocks(Vector3d a, Vector3d b, Vector3d v) {
        throw new AssertionError();
    }
}
