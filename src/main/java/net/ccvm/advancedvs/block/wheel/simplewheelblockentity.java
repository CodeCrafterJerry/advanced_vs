package net.ccvm.advancedvs.block.wheel;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.ccvm.advancedvs.AdvancedVsModContents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.*;
import org.valkyrienskies.core.api.ships.ServerShip;
import org.valkyrienskies.core.api.ships.Ship;
import org.valkyrienskies.mod.common.VSGameUtilsKt;

import javax.annotation.Nullable;
import java.util.List;

import static org.valkyrienskies.mod.common.util.VectorConversionsMCKt.toJOML;
import static org.valkyrienskies.mod.common.util.VectorConversionsMCKt.toMinecraft;

public class simplewheelblockentity extends SmartBlockEntity {
    public simplewheelblockentity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(AdvancedVsModContents.SIMPLE_WHEEL_BLOCK_ENTITY.get(), pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {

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

    public record ClipResult(Vector3dc trackTangent, Vec3 suspensionLength, @Nullable Long groundShipId) { ; }
    //与船只的碰撞检测
    /*ServerShip ship,           轮子所属的船只
    Direction.Axis axis,       轮子旋转轴方向
    Vec3 start,                检测起点(轮心位置)
    Vec3 dir                   检测方向(悬挂压缩方向)*/
    private @NotNull ClipResult clipAndResolve(ServerShip ship, Direction.Axis axis, Vec3 start, Vec3 dir) {
        //射线检测
        BlockHitResult bResult = this.level.clip(new ClipContext(start, start.add(dir), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity) null));
        //无碰撞处理
        if (bResult.getType() != HitResult.Type.BLOCK) {
            return new ClipResult(new Vector3d(0), Vec3.ZERO, null);
        }
        //碰撞到的船
        Ship hitShip = VSGameUtilsKt.getShipObjectManagingPos(this.level, bResult.getBlockPos());
        //碰撞船只计算
        Long hitShipId = null;
        if (hitShip != null) {
            //排除船只自己
            if (hitShip.equals(ship)) return new ClipResult(new Vector3d(0), Vec3.ZERO, null);
            hitShipId = hitShip.getId();
        }
        //碰撞点信息
        Vec3 worldSpacehitExact = bResult.getLocation();
        //计算悬挂压缩向量
        Vec3 forceNormal = start.subtract(worldSpacehitExact);
        return new ClipResult(null,forceNormal,hitShipId);
    }
    @Override
    public void tick(){

    }
}
