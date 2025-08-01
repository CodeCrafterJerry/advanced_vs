package net.ccvm.advancedvs.thruster;

import net.ccvm.advancedvs.ship.Executiveforce;
import net.ccvm.advancedvs.ship.ThrusterData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import org.valkyrienskies.core.api.ships.ServerShip;
import org.valkyrienskies.mod.common.VSGameUtilsKt;
import org.valkyrienskies.mod.common.util.VectorConversionsMCKt;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class powerthrusterblock extends Block implements EntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public powerthrusterblock(Properties properties) {
        super(properties);
        // 注册默认状态，默认朝向朝北
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }
    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        // 放置时，朝向玩家背后方向，实现面向玩家
        return this.defaultBlockState()
                .setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rot) {
        return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new powerthrusterblockentity(null,pos, state);
    }
    @Override
    public void onRemove(@Nonnull BlockState state, @Nonnull Level level, @Nonnull BlockPos pos, @Nonnull BlockState newState, boolean isMoving) {
        if (!level.isClientSide()) {
            ServerShip ship = (ServerShip) VSGameUtilsKt.getShipObjectManagingPos(level, pos);
            if (ship != null) {
                ThrusterData data = new ThrusterData();
                data.setship(ship);
                data.setPos(pos);
                Executiveforce.Thrusterremove(data);
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }
    @Override
    public void onPlace(@Nonnull BlockState state, @Nonnull Level level, @Nonnull BlockPos pos, @Nonnull BlockState oldState, boolean isMoving) {
        if (!level.isClientSide()) {
            ServerShip ship = (ServerShip) VSGameUtilsKt.getShipObjectManagingPos(level, pos);
            if (ship != null) {
                //Create thruster data
                ThrusterData data = new ThrusterData();
                data.setDirection(VectorConversionsMCKt.toJOMLD(state.getValue(FACING).getNormal()));
                data.setThrust(0);
                data.setship(ship);
                data.setPos(pos);
                //Create and add applier
                Executiveforce.Thrusterput(data);
                //ForceInducedShip.getOrCreate(ship);
            }
        }
        super.onPlace(state, level, pos, oldState, isMoving);
    }
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : ($, $1, $2, blockEntity) -> ((powerthrusterblockentity) blockEntity).tick();
    }
}
