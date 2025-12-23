package net.ccvm.advancedvs.mixin;

import mekanism.common.content.miner.MinerFilter;
import mekanism.common.lib.chunkloading.IChunkLoader;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.tile.base.TileEntityMekanism;
import mekanism.common.tile.interfaces.IBoundingBlock;
import mekanism.common.tile.interfaces.IHasVisualization;
import mekanism.common.tile.interfaces.ITileFilterHolder;
import mekanism.common.tile.machine.TileEntityDigitalMiner;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.valkyrienskies.mod.common.VSGameUtilsKt;


@Mixin(TileEntityDigitalMiner.class)
public abstract class TileEntityDigitalMinermixin extends TileEntityMekanism implements IChunkLoader, IBoundingBlock, ITileFilterHolder<MinerFilter<?>>, IHasVisualization {
    // ┏┓　　　┏┓
// ┏┛┻━━━┛┻┓
// ┃　　　　　　　┃ 　
// ┃　　　━　　　┃
// ┃　┳┛　┗┳　┃
// ┃　　　　　　　┃
// ┃　　　┻　　　┃
// ┃　　　　　　　┃
// ┗━┓　　　┏━┛
// ┃　　　┃ 神兽保佑　　　　　　　　
// ┃　　　┃ 代码无BUG！
// ┃　　　┗━━━┓
// ┃　　　　　　　┣┓
// ┃　　　　　　　┏┛
// ┗┓┓┏━┳┓┏┛
// ┃┫┫　┃┫┫
// ┗┻┛　┗┻┛

    @Shadow public abstract int getMinY();
    @Shadow public int radius;
    protected TileEntityDigitalMinermixin(BlockPos pos, BlockState state) {
        super(MekanismBlocks.DIGITAL_MINER, pos, state);

    }
    @Inject(method = "getStartingPos",at=@At( "HEAD" ),remap = false,cancellable = true)
    private void getStaringPos(CallbackInfoReturnable<BlockPos> cir) {
        cir.setReturnValue(new BlockPos(blockposconvertgetShipToWorld(level,getBlockPos()).getX() - radius, getMinY(), blockposconvertgetShipToWorld(level,getBlockPos()).getZ() - radius));
    }
    private static Vector3d blockpostov3d(BlockPos pos) {
        return new Vector3d(pos.getX(), pos.getY(), pos.getZ());
    }
    private static BlockPos blockposconvertgetShipToWorld(Level world, BlockPos pos) {
        Vector3d v3dpos = blockpostov3d(pos);
        if (VSGameUtilsKt.getShipObjectManagingPos(world, pos) != null) {
            Vector3d phypos = VSGameUtilsKt.getShipObjectManagingPos((Level) world, v3dpos).getTransform().getShipToWorld().transformPosition(v3dpos);
            pos = new BlockPos((int) phypos.x, (int) phypos.y, (int) phypos.z);
        }
        return pos;
    }

}