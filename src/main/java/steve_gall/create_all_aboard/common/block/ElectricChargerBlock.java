package steve_gall.create_all_aboard.common.block;

import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import org.jetbrains.annotations.Nullable;
import org.patryk3211.powergrid.electricity.base.ElectricBlock;
import org.patryk3211.powergrid.electricity.deviceconnector.IAcceptConnector;
import org.patryk3211.powergrid.electricity.info.IHaveElectricProperties;
import org.patryk3211.powergrid.electricity.info.Power;
import org.patryk3211.powergrid.electricity.info.Resistance;
import org.patryk3211.powergrid.electricity.wire.powercord.IAcceptCord;
import steve_gall.create_all_aboard.common.block.entity.ElectricChargerBlockEntity;
import steve_gall.create_all_aboard.common.init.ModBlockEntityTypes;

import java.util.List;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;


public class ElectricChargerBlock extends ElectricBlock implements IBE<ElectricChargerBlockEntity>, IHaveElectricProperties, IAcceptCord , IAcceptConnector {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    @Override
    public Class<ElectricChargerBlockEntity> getBlockEntityClass() {
        return ElectricChargerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ElectricChargerBlockEntity> getBlockEntityType() {
        return ModBlockEntityTypes.ELECTRIC_CHARGER.get();
    }

    @Override
    public void appendProperties(ItemStack stack, Player player, List<Component> tooltip) {
        Resistance.series(resistance(), player, tooltip);
        Power.max(stack, player, tooltip);
    }
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();

        return defaultBlockState()
                .setValue(FACING, facing);
    }

    public ElectricChargerBlock(Properties pProperties){
        super(pProperties);
    }
}
