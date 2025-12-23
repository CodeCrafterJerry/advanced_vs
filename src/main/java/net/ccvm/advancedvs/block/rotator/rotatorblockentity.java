package net.ccvm.advancedvs.block.rotator;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.ccvm.advancedvs.ship.rotator;
import net.ccvm.advancedvs.ship.rotatordata;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.*;
import org.valkyrienskies.core.api.VsBeta;
import org.valkyrienskies.core.api.ships.PhysShip;
import org.valkyrienskies.core.api.util.PhysTickOnly;
import org.valkyrienskies.core.api.world.PhysLevel;
import org.valkyrienskies.core.api.world.properties.DimensionIdKt;
import org.valkyrienskies.mod.api.BlockEntityPhysicsListener;

import static net.ccvm.advancedvs.block.Physicalbearings.phybearingsblock.FACING;

@PhysTickOnly
public class rotatorblockentity extends KineticBlockEntity implements BlockEntityPhysicsListener {
    private float oldspeed;
    private float oldredstone;
    private float forceMagnitude = 0.000001F;
    private boolean isrun = false;
    private int currentTick = 0;
    private Vector3d force = new Vector3d();
    private DimensionIdKt dimension;
    public rotatorblockentity(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
        super(typeIn, pos, state);

    }
    private boolean prevPowered = false;
    @Override
    public void tick(){
        if (!(level instanceof ServerLevel serverLevel)) return;
        currentTick++;
        boolean powered = getMaxInputSignal() > 0;
        if(getMaxInputSignal()>0&&isrun==false&currentTick % (1 * 2) == 0){
        forceMagnitude = getMaxInputSignal()*getMaxInputSignal();
        forceMagnitude = forceMagnitude * getSpeed();
        Direction facing = getBlockState().getValue(FACING);
        Vector3d torque = new Vector3d(); // 扭矩向量 (x,y,z)
            switch (facing) {
                case DOWN:
                    // 绕Y轴逆时针旋转（从北方看是逆时针）
                    torque = new Vector3d(0, -forceMagnitude, 0);
                    break;
                case UP:
                    // 绕Y轴顺时针旋转（从南方看是顺时针，取负）
                    torque = new Vector3d(0, forceMagnitude, 0);
                    break;
                case NORTH:
                    // 绕Z轴逆时针旋转（从上方看是逆时针）
                    torque = new Vector3d(0, 0, -forceMagnitude);
                    break;
                case SOUTH:
                    // 绕Z轴顺时针旋转（从上方看是顺时针，所以取负）
                    torque = new Vector3d(0, 0, forceMagnitude);
                    break;
                case EAST:
                    // 绕X轴逆时针旋转（从东方看是逆时针）
                    torque = new Vector3d(-forceMagnitude, 0, 0);
                    break;
                case WEST:
                    // 绕X轴顺时针旋转（从西方看是顺时针，取负）
                    torque = new Vector3d(forceMagnitude, 0, 0);
                    break;
                default:
                    // 默认不施加力
                    torque = new Vector3d();
                    break;
            }
        force = torque;

        }else if (currentTick % (1 * 2) == 0){
                force = new Vector3d(0,0,0);
    }
    }
    public int getMaxInputSignal() {
        if (level == null) return 0;
        int max = 0;
        for (Direction dir : Direction.values()) {
            int signal = level.getSignal(worldPosition.relative(dir), dir);
            if (signal > max)
                max = signal;
        }
        return max;
    }

    @Override
    public @NotNull String getDimension() {
        return dimension.toString();
    }
    @VsBeta
    @Override
    public void physTick(@Nullable PhysShip ship, @NotNull PhysLevel physLevel) {
        if (ship != null) {
            rotatordata rotatordata= rotator.applyRotationAtPosition(force,new Vector3d(getBlockPos().getX(),getBlockPos().getY(),getBlockPos().getZ()));
            ship.applyModelForce(rotatordata.getinPlaneForce1(), rotatordata.getpoint1());
            ship.applyModelForce(rotatordata.getinPlaneForce2(), rotatordata.getpoint2());
        }
    }

    @Override
    public void setDimension(@NotNull String s) {

    }

}
