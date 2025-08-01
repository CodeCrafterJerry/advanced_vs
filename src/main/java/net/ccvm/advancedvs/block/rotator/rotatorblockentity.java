package net.ccvm.advancedvs.block.rotator;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.ccvm.advancedvs.ship.Executiveforce;
import net.ccvm.advancedvs.ship.ForceInducedShip;
import net.ccvm.advancedvs.ship.rotatordata;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.*;
import org.valkyrienskies.core.api.ships.ServerShip;
import org.valkyrienskies.mod.common.VSGameUtilsKt;

import static net.ccvm.advancedvs.block.Physicalbearings.phybearingsblock.FACING;

public class rotatorblockentity extends KineticBlockEntity {
    private float oldspeed;
    private float oldredstone;
    private float forceMagnitude = 1;
    private boolean isrun = false;
    private int currentTick = 0;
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
            Vector3d pos =new Vector3d(getBlockPos().getX(),getBlockPos().getY(),getBlockPos().getZ());
            ServerShip ship = VSGameUtilsKt.getShipObjectManagingPos((ServerLevel) getLevel(), pos);
            if(ship == null){return;}
            Vector3d torque = new Vector3d(); // 扭矩向量 (x,y,z)

            switch (facing) {
                case DOWN:
                    // 绕Z轴逆时针旋转（从上方看是逆时针）
                    torque = new Vector3d(0, 0, forceMagnitude);
                    break;
                case UP:
                    // 绕Z轴顺时针旋转（从上方看是顺时针，所以取负）
                    torque = new Vector3d(0, 0, -forceMagnitude);
                    break;
                case NORTH:
                    // 绕Y轴逆时针旋转（从北方看是逆时针）
                    torque = new Vector3d(0, forceMagnitude, 0);
                    break;
                case SOUTH:
                    // 绕Y轴顺时针旋转（从南方看是顺时针，取负）
                    torque = new Vector3d(0, -forceMagnitude, 0);
                    break;
                case EAST:
                    // 绕X轴逆时针旋转（从东方看是逆时针）
                    torque = new Vector3d(forceMagnitude, 0, 0);
                    break;
                case WEST:
                    // 绕X轴顺时针旋转（从西方看是顺时针，取负）
                    torque = new Vector3d(-forceMagnitude, 0, 0);
                    break;
                default:
                    // 默认不施加力
                    torque = new Vector3d();
                    break;
            }
            rotatordata data = new rotatordata();
            data.setship(ship);
            data.setforce(torque);
            data.setpos(pos);
            Executiveforce.rotatorput(data);
            ForceInducedShip.getOrCreate(ship);
        }else if (currentTick % (1 * 2) == 0){
            Vector3d pos =new Vector3d(getBlockPos().getX(),getBlockPos().getY(),getBlockPos().getZ());
            ServerShip ship = VSGameUtilsKt.getShipObjectManagingPos((ServerLevel) getLevel(), pos);
            if(ship == null){return;}
            rotatordata data = new rotatordata();
            data.setship(ship);
            data.setpos(pos);
            data.setforce(new Vector3d(0,0,0));
            Executiveforce.rotatorput(data);
            Executiveforce.rotatorremove(data);
        }
        prevPowered = powered;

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
}
