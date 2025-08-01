package net.ccvm.advancedvs.block.flapbearing;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import net.ccvm.advancedvs.AdvancedVsModContents;
import net.ccvm.advancedvs.Advancedmodel;
import net.ccvm.advancedvs.block.Physicalbearings.phybearingsblockentity;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

import java.util.Objects;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;

public class flapbearingrenerder extends KineticBlockEntityRenderer<flapbearingblockentity> {
    public flapbearingrenerder(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(flapbearingblockentity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        //System.out.println("Rendering phybearingrenerder...");
        // if (VisualizationManager.supportsVisualization(be.getLevel())) return;

        Direction direction = getRenderedBlockState(be).getValue(FACING);
        VertexConsumer vb = buffer.getBuffer(RenderType.cutoutMipped());

        int lightBehind = LevelRenderer.getLightColor(Objects.requireNonNull(be.getLevel()), be.getBlockPos().relative(direction.getOpposite()));
        int lightInFront = LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().relative(direction));

        SuperByteBuffer shaftHalf =
                CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, be.getBlockState(), direction.getOpposite());
        SuperByteBuffer fanInner =
                CachedBuffers.partialFacing(Advancedmodel.FLAP_BEARING, be.getBlockState(), direction.getOpposite());

        float time = AnimationTickHolder.getRenderTime(be.getLevel());
        /*float speed = be.getSpeed();
        if (speed > 0)
            speed = Mth.clamp(speed, 80, 64 * 20);
        if (speed < 0)
            speed = Mth.clamp(speed, -64 * 20, -80);*/
        float angle;
        if (be.getMovedContraption() != null)
            angle = be.movedContraption.getAngle(partialTicks);//(time * speed / 10f) % 360;
        else
            angle=0;
        angle = angle / 180f * (float) Math.PI;
        standardKineticRotationTransform(shaftHalf, be, lightBehind).renderInto(ms, vb);
        kineticRotationTransform(fanInner, be, direction.getAxis(), angle, lightInFront).renderInto(ms, vb);
        //while (true){System.out.print("isrunning");}
    }
}
