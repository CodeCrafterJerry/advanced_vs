package net.ccvm.advancedvs.block.torsion_spring;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.ccvm.advancedvs.Advancedmodel;
import net.ccvm.advancedvs.block.rotator.rotatorblockentity;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.joml.Quaternionf;
import org.joml.Vector3d;

import java.util.Objects;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;

public class torsion_spring_block_renerder  extends KineticBlockEntityRenderer<torsion_spring_block_entity> {
    public torsion_spring_block_renerder(BlockEntityRendererProvider.Context context) {
        super(context);
    }
    @Override
    protected void renderSafe(torsion_spring_block_entity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        Direction direction = getRenderedBlockState(be).getValue(FACING);
        VertexConsumer vb = buffer.getBuffer(RenderType.cutoutMipped());

        int lightBehind = LevelRenderer.getLightColor(Objects.requireNonNull(be.getLevel()), be.getBlockPos().relative(direction.getOpposite()));
        SuperByteBuffer shaftHalf = CachedBuffers.partialFacing(Advancedmodel.SHAFT_SOUTH, be.getBlockState(), direction.getOpposite());
        standardKineticRotationTransform(shaftHalf, be, lightBehind).renderInto(ms, vb);

    }
}
