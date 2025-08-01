package net.ccvm.advancedvs.block.wheel;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.ccvm.advancedvs.AdvancedVsMod;
import net.ccvm.advancedvs.AdvancedVsModContents;
import net.ccvm.advancedvs.ship.Executiveforce;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.*;
import org.valkyrienskies.core.api.ships.ServerShip;
import org.valkyrienskies.core.api.ships.Ship;
import org.valkyrienskies.core.apigame.constraints.*;
import org.valkyrienskies.mod.common.VSGameUtilsKt;

import java.lang.Math;
import java.util.List;

import static net.ccvm.advancedvs.block.Physicalbearings.phybearingsblock.FACING;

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
}
