package net.ccvm.advancedvs.block.flapbearing;


import java.util.List;

import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.AssemblyException;
import com.simibubi.create.content.contraptions.ControlledContraptionEntity;
import com.simibubi.create.content.contraptions.IDisplayAssemblyExceptions;
import com.simibubi.create.content.contraptions.bearing.BearingBlock;
import com.simibubi.create.content.contraptions.bearing.BearingContraption;
import com.simibubi.create.content.contraptions.bearing.IBearingBlockEntity;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.kinetics.motor.KineticScrollValueBehaviour;
import com.simibubi.create.content.kinetics.transmission.sequencer.SequencerInstructions;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBoard;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.simibubi.create.foundation.item.TooltipHelper;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.foundation.utility.ServerSpeedProvider;

import net.ccvm.advancedvs.block.torsion_spring.torsion_spring_block;
import net.ccvm.advancedvs.block.torsion_spring.torsion_spring_block_entity;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.math.BlockFace;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import static net.minecraft.core.Direction.*;

public class flapbearingblockentity extends GeneratingKineticBlockEntity
        implements IBearingBlockEntity, IDisplayAssemblyExceptions {
    protected ScrollOptionBehaviour<RotationMode> movementMode;
    protected ControlledContraptionEntity movedContraption;
    protected float angle;
    protected boolean running;
    protected boolean assembleNextTick;
    protected float clientAngleDiff;
    protected AssemblyException lastException;
    protected double sequencedAngleLimit;
    private float max=0;
    protected float prevAngle;
    protected float newangle;
    protected ScrollValueBehaviour maxAngle;
    public flapbearingblockentity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(3);
        sequencedAngleLimit = -1;
    }

    @Override
    public boolean isWoodenTop() {
        return false;
    }

    @Override
    protected boolean syncSequenceContext() {
        return true;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        Integer max = 90;
        maxAngle = new flapbearingScrollValueBehaviour(CreateLang.translateDirect("kinetics.max_angle_controller.flapbearing_max_angle"),
                this, new ControllerValueBoxTransform());
        maxAngle.value=32;
        maxAngle.between(-max, max);
        maxAngle.withCallback(i -> this.updateGeneratedRotation());
        behaviours.add(maxAngle);

        registerAwardables(behaviours, AllAdvancements.SPEED_CONTROLLER);
    }
    private class ControllerValueBoxTransform extends ValueBoxTransform.Sided {

        @Override
        protected Vec3 getSouthLocation() {
            return VecHelper.voxelSpace(8, 11f, 15.5f);
        }

        @Override
        protected boolean isSideActive(BlockState state, Direction direction) {
            Direction facing = state.getValue(torsion_spring_block.FACING);
            if (facing!=DOWN&&facing!=UP)
                facing=UP;
            else if (facing==UP||facing==DOWN)
                facing=EAST;

            /*if (facing.getAxis() != Axis.Y && direction == Direction.DOWN)
                return false;*/
            //return direction.getAxis() != facing.getAxis();
            return direction.getAxis() == facing.getAxis();
        }

        @Override
        public float getScale() {
            return 0.5f;
        }

    }


    @Override
    public void remove() {
        if (!level.isClientSide)
            disassemble();
        super.remove();
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putBoolean("Running", running);
        compound.putFloat("Angle", angle);
        if (sequencedAngleLimit >= 0)
            compound.putDouble("SequencedAngleLimit", sequencedAngleLimit);
        AssemblyException.write(compound, registries, lastException);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (wasMoved) {
            super.read(compound, registries, clientPacket);
            return;
        }

        float angleBefore = angle;
        running = compound.getBoolean("Running");
        angle = compound.getFloat("Angle");
        sequencedAngleLimit = compound.contains("SequencedAngleLimit") ? compound.getDouble("SequencedAngleLimit") : -1;
        lastException = AssemblyException.read(compound, registries);
        super.read(compound, registries, clientPacket);
        if (!clientPacket)
            return;
        if (running) {
            if (movedContraption == null || !movedContraption.isStalled()) {
                clientAngleDiff = AngleHelper.getShortestAngleDiff(angleBefore, angle);
                angle = angleBefore;
            }
        } else
            movedContraption = null;
    }

    @Override
    public float getInterpolatedAngle(float partialTicks) {
        if (isVirtual())
            return Mth.lerp(partialTicks + .5f, prevAngle, angle);
        if (movedContraption == null || movedContraption.isStalled() || !running)
            partialTicks = 0;
        float angularSpeed = getAngularSpeed();
        if (sequencedAngleLimit >= 0)
            angularSpeed = (float) Mth.clamp(angularSpeed, -sequencedAngleLimit, sequencedAngleLimit);
        return Mth.lerp(partialTicks, angle, angle + angularSpeed);
    }

    @Override
    public void onSpeedChanged(float prevSpeed) {
        super.onSpeedChanged(prevSpeed);
        assembleNextTick = true;
        sequencedAngleLimit = -1;

        if (movedContraption != null && Math.signum(prevSpeed) != Math.signum(getSpeed()) && prevSpeed != 0) {
            if (!movedContraption.isStalled()) {
                angle = Math.round(angle);
                applyRotation();
            }
            movedContraption.getContraption()
                    .stop(level);
        }

        if (!isWindmill() && sequenceContext != null
                && sequenceContext.instruction() == SequencerInstructions.TURN_ANGLE)
            sequencedAngleLimit = sequenceContext.getEffectiveValue(getTheoreticalSpeed());
    }

    public float getAngularSpeed() {
        float speed = convertToAngular(isWindmill() ? getGeneratedSpeed() : getSpeed());
        if (getSpeed() == 0)
            speed = 0;
        if (level.isClientSide) {
            speed *= ServerSpeedProvider.get();
            speed += clientAngleDiff / 3f;
        }
        return speed;
    }

    @Override
    public AssemblyException getLastAssemblyException() {
        return lastException;
    }

    protected boolean isWindmill() {
        return false;
    }

    @Override
    public BlockPos getBlockPosition() {
        return worldPosition;
    }

    public void assemble() {
        if (!(level.getBlockState(worldPosition)
                .getBlock() instanceof BearingBlock))
            return;

        Direction direction = getBlockState().getValue(BearingBlock.FACING);
        BearingContraption contraption = new BearingContraption(isWindmill(), direction);
        try {
            if (!contraption.assemble(level, worldPosition))
                return;

            lastException = null;
        } catch (AssemblyException e) {
            lastException = e;
            sendData();
            return;
        }

        if (isWindmill())
            award(AllAdvancements.WINDMILL);
        if (contraption.getSailBlocks() >= 16 * 8)
            award(AllAdvancements.WINDMILL_MAXED);

        contraption.removeBlocksFromWorld(level, BlockPos.ZERO);
        movedContraption = ControlledContraptionEntity.create(level, this, contraption);
        BlockPos anchor = worldPosition.relative(direction);
        movedContraption.setPos(anchor.getX(), anchor.getY(), anchor.getZ());
        movedContraption.setRotationAxis(direction.getAxis());
        level.addFreshEntity(movedContraption);

        AllSoundEvents.CONTRAPTION_ASSEMBLE.playOnServer(level, worldPosition);

        if (contraption.containsBlockBreakers())
            award(AllAdvancements.CONTRAPTION_ACTORS);

        running = true;
        angle = 0;
        sendData();
        updateGeneratedRotation();
    }

    public void disassemble() {
        if (!running && movedContraption == null)
            return;
        angle = 0;
        sequencedAngleLimit = -1;
        if (isWindmill())
            applyRotation();
        if (movedContraption != null) {
            movedContraption.disassemble();
            AllSoundEvents.CONTRAPTION_DISASSEMBLE.playOnServer(level, worldPosition);
        }

        movedContraption = null;
        running = false;
        updateGeneratedRotation();
        assembleNextTick = false;
        sendData();
    }

    @Override
    public void tick() {
        super.tick();

        prevAngle = angle;
        if (level.isClientSide)
            clientAngleDiff /= 2;

        if (!level.isClientSide && assembleNextTick) {
            assembleNextTick = false;
            if (running) {
                if (speed == 0 && (movedContraption == null || movedContraption.getContraption()
                        .getBlocks()
                        .isEmpty())) {
                    if (movedContraption != null)
                        movedContraption.getContraption()
                                .stop(level);
                    disassemble();
                    return;
                }
            } else {
                if (speed == 0 && !isWindmill())
                    return;
                assemble();
            }
        }

        if (!running)
            return;

        if (!(movedContraption != null && movedContraption.isStalled())) {
            float angularSpeed = Math.abs(getAngularSpeed());
            if (sequencedAngleLimit >= 0) {
                angularSpeed = (float) Math.abs(Mth.clamp(angularSpeed, -sequencedAngleLimit, sequencedAngleLimit));
                sequencedAngleLimit = Math.max(0, sequencedAngleLimit - Math.abs(angularSpeed));
            }

            BlockPos neighborPosleft = getBlockPos().relative(getblockleft()); // 获取该侧的相邻格子
            BlockPos neighborPosright = getBlockPos().relative(getblockright()); // 获取该侧的相邻格子
            if(level.getSignal(neighborPosleft, getblockleft())==0&&level.getSignal(neighborPosright, getblockright())==0){
                // 规范化到 [-180, +180)
                float angle180 = normalize180(angle);
                if(angle180==0){angularSpeed=0;}
                if (angle180<0){angularSpeed = -angularSpeed;}
            }
            if(level.getSignal(neighborPosleft, getblockleft())>0||level.getSignal(neighborPosright, getblockright())>0){
                boolean direction =false;
                int maxredstone;
                maxredstone= Math.max(level.getSignal(neighborPosleft, getblockleft()), level.getSignal(neighborPosright, getblockright()));
                if(level.getSignal(neighborPosleft, getblockleft())>0&&maxredstone==level.getSignal(neighborPosleft, getblockleft())){direction=false;}
                if(level.getSignal(neighborPosright, getblockright())>0&&maxredstone==level.getSignal(neighborPosright, getblockright())){direction=true;}
                //if (angle180>maxnew){angularSpeed = angularSpeed;}
                if (direction){angularSpeed = -angularSpeed;}
            }
            float newAngle = angle + angularSpeed;
            angle = (float) (newAngle % 360);
        }

        applyRotation();
    }
    public Direction getblockleft(){
        BlockState state = level.getBlockState(getBlockPos());
        if (!state.hasProperty(BlockStateProperties.FACING)) {
            return null; // 或者其他适当的处理
        }
        Direction facing = state.getValue(flapbearingblock.FACING);
        if(facing == Direction.UP||facing == Direction.DOWN){
            return NORTH;
        }
        Direction left = facing.getCounterClockWise();
        if (facing == EAST||facing==SOUTH){
            left = facing.getClockWise();
        }
        return left;
    }
    public Direction getblockright(){
        BlockState state = level.getBlockState(getBlockPos());
        if (!state.hasProperty(BlockStateProperties.FACING)) {
            return null; // 或者其他适当的处理
        }
        Direction facing = state.getValue(flapbearingblock.FACING);
        if(facing == Direction.UP||facing == Direction.DOWN){
            return SOUTH;
        }
        Direction right = facing.getClockWise();
        if (facing == EAST||facing==SOUTH){
            right = facing.getCounterClockWise();
        }
        return right;
    }

    public boolean isNearInitialAngle() {
        return Math.abs(angle) < 22.5 || Math.abs(angle) > 360 - 22.5;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (movedContraption != null && !level.isClientSide)
            sendData();
    }

    protected void applyRotation() {
        if (movedContraption == null)
            return;
        float angularSpeed = Math.abs(getAngularSpeed());
        if (sequencedAngleLimit >= 0) {
            angularSpeed = (float) Math.abs(Mth.clamp(angularSpeed, -sequencedAngleLimit, sequencedAngleLimit));
            sequencedAngleLimit = Math.max(0, sequencedAngleLimit - Math.abs(angularSpeed));
        }

        BlockPos neighborPosleft = getBlockPos().relative(getblockleft()); // 获取该侧的相邻格子
        BlockPos neighborPosright = getBlockPos().relative(getblockright()); // 获取该侧的相邻格子

        // 规范化到 [-180, +180)
        angle = normalize180(angle);
        if(level.getSignal(neighborPosleft, getblockleft())==0&&level.getSignal(neighborPosright, getblockright())==0){
           // max = -31;
            max = Mth.clamp(max-angularSpeed, 0, max);
        }
        if(level.getSignal(neighborPosleft, getblockleft())>0||level.getSignal(neighborPosright, getblockright())>0){
            // max = -31;

            float maxnew = (float)((float)Math.abs(maxAngle.getValue()) /15)*Math.max(level.getSignal(neighborPosleft, getblockleft()), level.getSignal(neighborPosright, getblockright()));
            if(max>maxnew)
                max = Mth.clamp(max-angularSpeed, maxnew, max);
            if(max<maxnew)
                max = Mth.clamp(max+angularSpeed, 0, maxnew);
            //if (maxnew>Math.abs(angle)) max=maxnew;
        }
        angle = Mth.clamp(angle, -max, max);
        movedContraption.setAngle(angle);
        BlockState blockState = getBlockState();
        if (blockState.hasProperty(BlockStateProperties.FACING))
            movedContraption.setRotationAxis(blockState.getValue(BlockStateProperties.FACING)
                    .getAxis());
    }
    protected float normalize180(float ang) {
        ang %= 360f;
        if (ang <= -180f) ang += 360f;
        if (ang > 180f)   ang -= 360f;
        return ang;
    }

    @Override
    public void attach(ControlledContraptionEntity contraption) {
        BlockState blockState = getBlockState();
        if (!(contraption.getContraption() instanceof BearingContraption))
            return;
        if (!blockState.hasProperty(BearingBlock.FACING))
            return;

        this.movedContraption = contraption;
        setChanged();
        BlockPos anchor = worldPosition.relative(blockState.getValue(BearingBlock.FACING));
        movedContraption.setPos(anchor.getX(), anchor.getY(), anchor.getZ());
        if (!level.isClientSide) {
            this.running = true;
            sendData();
        }
    }

    @Override
    public void onStall() {
        if (!level.isClientSide)
            sendData();
    }

    @Override
    public boolean isValid() {
        return !isRemoved();
    }

    @Override
    public boolean isAttachedTo(AbstractContraptionEntity contraption) {
        return movedContraption == contraption;
    }

    public boolean isRunning() {
        return running;
    }

    @Override
    public boolean addToTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        if (super.addToTooltip(tooltip, isPlayerSneaking))
            return true;
        if (isPlayerSneaking)
            return false;
        if (!isWindmill() && getSpeed() == 0)
            return false;
        if (running)
            return false;
        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof BearingBlock))
            return false;

        BlockState attachedState = level.getBlockState(worldPosition.relative(state.getValue(BearingBlock.FACING)));
        if (attachedState.canBeReplaced())
            return false;
        TooltipHelper.addHint(tooltip, "hint.empty_bearing");
        return true;
    }

    public void setAngle(float forcedAngle) {
        angle = forcedAngle;
    }

    public ControlledContraptionEntity getMovedContraption() {
        return movedContraption;
    }
}
