package net.ccvm.advancedvs.block.torsion_spring;

import net.minecraft.core.Direction.Axis;
import com.simibubi.create.compat.computercraft.ComputerCraftProxy;
import com.simibubi.create.content.contraptions.IControlContraption;
import com.simibubi.create.content.kinetics.RotationPropagator;
import com.simibubi.create.content.kinetics.base.DirectionalShaftHalvesBlockEntity;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.motor.KineticScrollValueBehaviour;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import com.simibubi.create.content.kinetics.transmission.SplitShaftBlockEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;


public class torsion_spring_block_entity extends GeneratingKineticBlockEntity {
    public torsion_spring_block_entity(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
        super(typeIn, pos, state);
    }

    float currentAngle = 0; // 当前旋转角度
    float currentModifier = 1; // 当前转速修饰符
    int stage = 0; // 当前阶段(0/1/2)
    float drivenSpeed = 0; // 驱动速度
    float stressimpact = 8; // 应力影响值
    float springbackSpeed = 0; // 回弹速度
    int flicker=0;
    boolean externalChange = false; // 外部变化标志
    float oldspeed = 0;
    boolean onspeedchange = false;

    boolean updateNextTick=false;
    protected ScrollValueBehaviour maxAngle;
    protected ScrollOptionBehaviour<IControlContraption.MovementMode> movementMode;
    public Direction outputFace;

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        Integer max = 180;
        maxAngle = new KineticScrollValueBehaviour(CreateLang.translateDirect("kinetics.speed_controller.rotation_speed"),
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
            if (facing.getAxis() != Axis.Y && direction == Direction.DOWN)
                return false;
            return direction.getAxis() != facing.getAxis();
        }

        @Override
        public float getScale() {
            return 0.5f;
        }

    }




    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("stage", stage);
        compound.putFloat("currentAngle", currentAngle);
        compound.putFloat("drivenSpeed", drivenSpeed);
        compound.putBoolean("externalChange", externalChange);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        stage = compound.getInt("stage");
        currentAngle = compound.getFloat("currentAngle");
        drivenSpeed = compound.getFloat("drivenSpeed");
        externalChange=compound.getBoolean("externalChange");
        super.read(compound, registries, clientPacket);
    }
    @Override
    public float calculateAddedStressCapacity() {
        return lastCapacityProvided = (stage ==2 ? stressimpact : 0);
    }
    @Override
    public float getGeneratedSpeed() {
        float DEADZONE = 1; // 五分之一范围内
        if(stage==2&&DEADZONE>currentAngle&&-DEADZONE<currentAngle){return 0;}

        return stage ==2 ? -Math.abs(drivenSpeed)*Math.signum(currentAngle) : 0;
    }
    @Override
    public float calculateStressApplied() {
        return stage ==2 ? 0:stressimpact;
    }
    @Override
    public void tick(){
        flicker = 0;
        super.tick();
        if(updateNextTick)
        {
            updateNextTick=false;
            stage=2;
            externalChange=false;
            currentModifier=0;
            detachKinetics();
            updateGeneratedRotation();

            attachKinetics();
            sendData();
        }
        double degreesPerTick = KineticBlockEntity.convertToAngular(speed);
        if (stage == 1) {
            degreesPerTick = 0;
            if (speed * currentAngle < 0)
                stage = 0;
        }

        if (stage == 2) {
            degreesPerTick=KineticBlockEntity.convertToAngular(-Math.abs(drivenSpeed)*Math.signum(currentAngle));
            attachKinetics();

            if(currentAngle*speed>=0)
            {
                externalChange=false;
                //setSpeed(0);
                stage=0;
                //updateGeneratedRotation();

                //stage=2;
                //currentModifier=0;



                updateGeneratedRotation();
                //detachKinetics();
                sendData();
                currentModifier=1;
               // currentAngle=0;
                degreesPerTick=0;
            }
        }
        else
        {
            drivenSpeed = speed;
        }



        currentAngle+=degreesPerTick;
        if(Math.abs(currentAngle)>=maxAngle.value&&speed*currentAngle>0&& stage ==0)
        {
            externalChange=false;
            //drivenSpeed = speed;
            stage =1;
            currentModifier=0.000000000001f;
            detachKinetics();
            //attachKinetics();
            sendData();
        }
        externalChange=true;
        updateGeneratedRotation();
    }
    @Override
    public void sendData()
    {
        super.sendData();
        flicker++;
        if(flicker>10)
        {
            onSpeedChanged(0);
        }
    }
    public void onSpeedChangedrun(){
        if(stage==1&&speed==0)
        {
            externalChange=false;
            stage=2;
            ////updateGeneratedRotation();
            currentModifier=0;
            speed=drivenSpeed;
            //System.out.println("detatch start");
            detachKinetics();
            //System.out.println("detatch end");
            speed=0;

            //attachKinetics();


            //updateGeneratedRotation();
//
            //sendData();


            //removeSource();

            //updateGeneratedRotation();

            float speed = this.getGeneratedSpeed();
            float prevSpeed = this.speed;


            //this.onSpeedChanged(prevSpeed);
            if (!this.level.isClientSide) {
                if (prevSpeed != speed) {
                    if (!this.hasSource()) {
                        IRotate.SpeedLevel levelBefore = IRotate.SpeedLevel.of(this.speed);
                        IRotate.SpeedLevel levelafter = IRotate.SpeedLevel.of(speed);
                        if (levelBefore != levelafter) {
                            this.effects.queueRotationIndicators();
                        }
                    }
                    //System.out.println("apply speed start");
                    this.applyNewSpeed(prevSpeed, speed);
                    //System.out.println("apply speed end");
                }


            }


            detachKinetics();

            // updateNextTick=true;
            //attachKinetics();
            springbackSpeed = -Math.abs(drivenSpeed)*Math.signum(currentAngle);

            this.sendData();
        }
        oldspeed =speed;
        onspeedchange=false;
    }
    @Override
    public void onSpeedChanged(float previousspeed)
    {
        super.onSpeedChanged(previousspeed);
        onSpeedChangedrun();
    }
}
