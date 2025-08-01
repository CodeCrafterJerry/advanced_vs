package net.ccvm.advancedvs.block.propellerbearing;

import com.simibubi.create.AllShapes;
import com.simibubi.create.content.contraptions.bearing.BearingBlock;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.AllBlockEntityTypes;
import net.ccvm.advancedvs.advancedvsshape;
import net.ccvm.advancedvs.AdvancedVsModContents;
import net.ccvm.advancedvs.ship.Executiveforce;
import net.ccvm.advancedvs.ship.ThrusterData;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.valkyrienskies.core.api.ships.ServerShip;
import org.valkyrienskies.mod.common.VSGameUtilsKt;
import org.valkyrienskies.mod.common.util.VectorConversionsMCKt;

import javax.annotation.Nonnull;

public class propellerbearingblock extends BearingBlock implements IBE<propellerbearingblockentity> {
    public propellerbearingblock(Properties properties) {
        super(properties);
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
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!player.mayBuild())
            return ItemInteractionResult.FAIL;
        if (player.isShiftKeyDown())
            return ItemInteractionResult.FAIL;
        if (stack.isEmpty()) {
            if (level.isClientSide)
                return ItemInteractionResult.SUCCESS;
            withBlockEntityDo(level, pos, be -> {
                if (be.running) {
                    be.disassemble();
                    return;
                }
                be.assembleNextTick = true;
            });
            return ItemInteractionResult.SUCCESS;
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public Class<propellerbearingblockentity> getBlockEntityClass() {
        return propellerbearingblockentity.class;
    }

    @Override
    public BlockEntityType<? extends propellerbearingblockentity> getBlockEntityType() {
        return AdvancedVsModContents.PROPELLER_BEARING_BLOCK_ENTITY.get();
    }
}
