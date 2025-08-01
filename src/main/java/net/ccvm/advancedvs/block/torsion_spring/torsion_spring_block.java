package net.ccvm.advancedvs.block.torsion_spring;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.content.logistics.chute.AbstractChuteBlock;
import com.simibubi.create.foundation.block.IBE;
import net.ccvm.advancedvs.AdvancedVsModContents;
import net.ccvm.advancedvs.block.rotator.rotatorblockentity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

import javax.annotation.Nullable;

public class torsion_spring_block extends DirectionalKineticBlock implements IBE<torsion_spring_block_entity> {
    public static final DirectionProperty FACING = BlockStateProperties.FACING;

    public torsion_spring_block(BlockBehaviour.Properties properties) {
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
    public Class<torsion_spring_block_entity> getBlockEntityClass() {
        return torsion_spring_block_entity.class;
    }

    @Override
    public BlockEntityType<? extends torsion_spring_block_entity> getBlockEntityType() {
        return AdvancedVsModContents.TORSION_SPRING_BLOCK_ENTITY.get();
    }


    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING)
                .getAxis();
    }
    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        BlockEntity be = world.getBlockEntity(pos);
        if (be instanceof torsion_spring_block_entity tsbe) {
            if(tsbe.stage==2){return face == state.getValue(FACING);}
        }
        return face == state.getValue(FACING).getOpposite()||face == state.getValue(FACING);
    }
}
