package net.ccvm.advancedvs.thruster;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.logistics.chute.AbstractChuteBlock;
import com.simibubi.create.foundation.block.IBE;
import net.ccvm.advancedvs.AdvancedVsModContents;
import net.ccvm.advancedvs.block.Physicalbearings.phybearingsblockentity;
import net.ccvm.advancedvs.ship.Executiveforce;
import net.ccvm.advancedvs.ship.ThrusterData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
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
import com.simibubi.create.content.kinetics.fan.EncasedFanRenderer;

public class thrusterblock extends DirectionalKineticBlock implements IBE<thrusterblockentity> {
    // 使用 BlockStateProperties 中的已有方向属性，方便且标准
    public static final DirectionProperty FACING = BlockStateProperties.FACING;

    public thrusterblock(Properties properties) {
        super(properties);
    }
    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction face = context.getClickedFace();

        BlockState placedOn = world.getBlockState(pos.relative(face.getOpposite()));
        BlockState placedOnOpposite = world.getBlockState(pos.relative(face));
        if (AbstractChuteBlock.isChute(placedOn))
            return defaultBlockState().setValue(FACING, face.getOpposite());
        if (AbstractChuteBlock.isChute(placedOnOpposite))
            return defaultBlockState().setValue(FACING, face);

        Direction preferredFacing = getPreferredFacing(context);
        if (preferredFacing == null)
            preferredFacing = context.getNearestLookingDirection();
        return defaultBlockState().setValue(FACING, context.getPlayer() != null && context.getPlayer()
                .isShiftKeyDown() ? preferredFacing : preferredFacing.getOpposite());
    }
    @Override
    public Class<thrusterblockentity> getBlockEntityClass() {
        return thrusterblockentity.class;
    }

    @Override
    public BlockEntityType<? extends thrusterblockentity> getBlockEntityType() {
        return AdvancedVsModContents.THRUSTER_BLOCK_ENTITY.get();
    }


    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING)
                .getAxis();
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
}