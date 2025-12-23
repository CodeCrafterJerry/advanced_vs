package net.ccvm.advancedvs.block.Physicalbearings;

import com.simibubi.create.api.contraption.BlockMovementChecks;
import com.simibubi.create.content.contraptions.AssemblyException;
import com.simibubi.create.content.contraptions.glue.SuperGlueEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import kotlin.jvm.internal.Intrinsics;
import net.ccvm.advancedvs.AdvancedVsModContents;
import net.ccvm.advancedvs.api.AngularVelocityPDController;
import net.ccvm.advancedvs.api.DirectionRotationCalculator;
import net.ccvm.advancedvs.api.HingeRotationCalculator;
import net.ccvm.advancedvs.ship.rotator;
import net.ccvm.advancedvs.ship.rotatordata;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.material.PushReaction;
import org.apache.logging.log4j.core.jmx.Server;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.*;
import org.joml.Math;
import org.valkyrienskies.core.api.VsBeta;
import org.valkyrienskies.core.api.bodies.properties.BodyKinematics;
import org.valkyrienskies.core.api.events.PhysTickEvent;
import org.valkyrienskies.core.api.ships.LoadedServerShip;
import org.valkyrienskies.core.api.ships.LoadedServerShipKt;
import org.valkyrienskies.core.api.ships.ServerShip;
//import org.valkyrienskies.core.internal.constraints.VSAttachmentConstraint;
//import org.valkyrienskies.core.apigame.constraints.*;
import org.valkyrienskies.core.api.ships.Ship;
import org.valkyrienskies.core.api.ships.properties.ShipIdKt;
import org.valkyrienskies.core.api.ships.properties.ShipTransform;
import org.valkyrienskies.core.api.util.PhysTickOnly;
import org.valkyrienskies.core.api.world.PhysLevel;
import org.valkyrienskies.core.impl.game.ships.PhysShipImpl;
import org.valkyrienskies.core.internal.joints.*;
import org.valkyrienskies.core.internal.ships.VsiQueryableShipData;
import org.valkyrienskies.core.internal.ships.VsiShip;
import org.valkyrienskies.core.util.datastructures.DenseBlockPosSet;
import org.valkyrienskies.mod.api.ValkyrienSkies;
import org.valkyrienskies.mod.common.VSGameUtilsKt;
import org.valkyrienskies.mod.common.ValkyrienSkiesMod;
import org.valkyrienskies.mod.common.assembly.ShipAssembler;
import org.valkyrienskies.mod.common.util.GameToPhysicsAdapter;
import org.valkyrienskies.mod.common.util.VectorConversionsMCKt;

import javax.annotation.ParametersAreNonnullByDefault;
import java.io.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;

import static net.ccvm.advancedvs.block.Physicalbearings.phybearingsblock.FACING;
import static org.valkyrienskies.mod.common.assembly.ShipAssemblyKt.createNewShipWithBlocks;
import static org.valkyrienskies.mod.common.assembly.ShipAssemblyKt.createNewShipWithStructure;
//import org.valkyrienskies.core.apigame.constraints.VSHingeOrientationConstraint;

@PhysTickOnly
public class phybearingsblockentity extends KineticBlockEntity {
    private Set<SuperGlueEntity> glueToRemove;
    private volatile Integer constraintId = null;
    private volatile Long ShipId;
    private float forceMagnitude = 1;
    private boolean run=true;
    private Vector3d attachmentLocalPos1;
    private Vector3d attachmentOffset1;
    Vector3d torque = new Vector3d(); // 扭矩向量 (x,y,z)
    Quaterniondc hingeOrientation;
    VSRevoluteJoint hingeConstraint;
    // 额外保存以下
    public phybearingsblockentity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        glueToRemove = new HashSet<>();
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }
    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
//        attachmentLocalPos1 = new Vector3d(compound.getDouble("attachmentLocalPos1x"),
//        compound.getDouble("attachmentLocalPos1y"),
//        compound.getDouble("attachmentLocalPos1z"));
//        attachmentOffset1 = new Vector3d(compound.getDouble("attachmentOffset1x"),
//        compound.getDouble("attachmentOffset1y"),
//        compound.getDouble("attachmentOffset1z"));
//        ShipId = compound.getLong("ShipId");
    }
    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
//        compound.putDouble("attachmentLocalPos1x", attachmentLocalPos1.x);
//        compound.putDouble("attachmentLocalPos1y", attachmentLocalPos1.y);
//        compound.putDouble("attachmentLocalPos1z", attachmentLocalPos1.z);
//        compound.putDouble("attachmentOffset1x", attachmentOffset1.x);
//        compound.putDouble("attachmentOffset1y", attachmentOffset1.y);
//        compound.putDouble("attachmentOffset1z", attachmentOffset1.z);
//        compound.putLong("ShipId", ShipId);
    }

    public Quaterniondc getrotationQuaternion(){
        // 7. 根据朝向计算旋转四元数
        Quaterniondc rotationQuaternion;
        Direction facing = getBlockState().getValue(FACING);
        switch (facing) {
            case DOWN:
                rotationQuaternion = new Quaterniond(
                        new AxisAngle4d(Math.PI, new Vector3d(1.0, 0.0, 0.0))
                );
                break;
            case NORTH:
                rotationQuaternion = new Quaterniond(
                        new AxisAngle4d(Math.PI, new Vector3d(0.0, 1.0, 0.0))
                ).mul(new Quaterniond(
                        new AxisAngle4d(Math.PI / 2.0, new Vector3d(1.0, 0.0, 0.0))
                )).normalize();
                break;
            case EAST:
                rotationQuaternion = new Quaterniond(
                        new AxisAngle4d(0.5 * Math.PI, new Vector3d(0.0, 1.0, 0.0))
                ).mul(new Quaterniond(
                        new AxisAngle4d(Math.PI / 2.0, new Vector3d(1.0, 0.0, 0.0))
                )).normalize();
                break;
            case SOUTH:
                rotationQuaternion = new Quaterniond(
                        new AxisAngle4d(Math.PI / 2.0, new Vector3d(1.0, 0.0, 0.0))
                ).normalize();
                break;
            case WEST:
                rotationQuaternion = new Quaterniond(
                        new AxisAngle4d(1.5 * Math.PI, new Vector3d(0.0, 1.0, 0.0))
                ).mul(new Quaterniond(
                        new AxisAngle4d(Math.PI / 2.0, new Vector3d(1.0, 0.0, 0.0))
                )).normalize();
                break;
            case UP:
                // 不旋转
                rotationQuaternion = new Quaterniond();
                break;
            default:
                // 这应该不可能发生，但以防万一
                rotationQuaternion = new Quaterniond();
                break;
        }
        return rotationQuaternion;
    }
    public Vector3dc getattachmentLocalPos(ServerShip ship,ServerShip shipThisIsIn, Quaterniondc rotationQuaternion){
        // 5. 计算新船只的中心位置
        double shipPosX = (ship).getTransform().getPositionInShip().x() - 0.5;
        double shipPosY = (ship).getTransform().getPositionInShip().y() - 0.5;
        double shipPosZ = (ship).getTransform().getPositionInShip().z() - 0.5;
        BlockPos shipCenterPos = new BlockPos(
                (int) Math.round(shipPosX),
                (int) Math.round(shipPosY),
                (int) Math.round(shipPosZ)
        );

        Vector3d attachmentLocalPos1 = new Vector3d(
                shipCenterPos.getX() + 0.5,
                shipCenterPos.getY() + 0.5,
                shipCenterPos.getZ() + 0.5
        ).add(getattachmentOffset(ship,shipThisIsIn,rotationQuaternion));
        return attachmentLocalPos1;
    }
    public Vector3dc getattachmentOffset(ServerShip ship,ServerShip shipThisIsIn, Quaterniondc rotationQuaternion){
        BlockPos blockpos=getBlockPos().relative(getBlockState().getValue(FACING));
        Vector3d offset;
        if (VSGameUtilsKt.getShipManagingPos(getLevel(),getBlockPos())!=null) {
            offset = (shipThisIsIn).getTransform().getShipToWorld().transformPosition(new Vector3d(blockpos.getX() + 0.5, blockpos.getY() + 0.5, blockpos.getZ() + 0.5)).sub(ship.getTransform().getPositionInWorld());
        }else{
            offset = new Vector3d(blockpos.getX() + 0.5, blockpos.getY() + 0.5, blockpos.getZ() + 0.5).sub(ship.getTransform().getPositionInWorld());
        }
        return rotationQuaternion.transform(
                new Vector3d(0.0, -0.5, 0.0).add(offset));
    }
    public void joint(Long shipId,ServerShip shipThisIsIn,Vector3d attachmentLocalPos1,Vector3d attachmentOffset1){
        VsiQueryableShipData<Ship> allship = VSGameUtilsKt.getAllShips(getLevel());
        for (Ship thisship : allship) {
            if (thisship.getId() == shipId){
                ServerShip ship = (ServerShip) thisship;

                // 6. 额外高度（保持上方船只略高于下方船只）
                double extraHeight = 1E-4;

                Quaterniondc rotationQuaternion = getrotationQuaternion();
                // 8. 计算铰链相对于质心的位置
                Vector3dc attachmentOffset0 = rotationQuaternion.transform(
                        new Vector3d(0.0, 0.5 + extraHeight, 0.0)
                );


                // 9. 世界偏移量
                Vector3d worldOffset = (shipThisIsIn == null) ?
                        new Vector3d(0.5, 0.5, 0.5) :
                        new Vector3d(0.0, 0.0, 0.0);
                // 10. 计算本地连接位置
                Vector3dc attachmentLocalPos0 = new Vector3d(
                        getBlockPos().getX() + 0.5,
                        getBlockPos().getY() + 0.5,
                        getBlockPos().getZ() + 0.5
                ).add(attachmentOffset0).add(worldOffset);
                // 11. 如果铰链在现有船只上，移动新船只
                if (shipThisIsIn != null) {
                    VsiShip shipObj = (VsiShip) shipThisIsIn;

                    // 将新船只放在旧船只的位置
                    Vector3d newPos = shipObj.getTransform().getShipToWorld()
                            .transformPosition(attachmentLocalPos0, new Vector3d());
                    newPos.sub(shipObj.getTransform().getShipToWorldRotation()
                            .transform(attachmentOffset1, new Vector3d()));

                    // 创建新的运动学数据
                    BodyKinematics newKinematics = ValkyrienSkies.api().newBodyKinematics(
                            shipObj.getVelocity(),
                            shipObj.getAngularVelocity(),
                            newPos,
                            shipObj.getTransform().getShipToWorldRotation(),
                            ((VsiShip) ship).getTransform().getShipToWorldScaling(),
                            ((VsiShip) ship).getTransform().getPositionInShip()
                    );

                    // 更新船只变换
                    ((VsiShip) ship).unsafeSetKinematics(newKinematics);
                }else {
                    // 铰链在世界中（不在任何船只上）
                    Vector3d newPos = new Vector3d(attachmentLocalPos0);
                    newPos.sub(attachmentOffset1);

                    // 创建新的运动学数据
                    BodyKinematics newKinematics = ValkyrienSkies.api().newBodyKinematics(
                            ship.getVelocity(),
                            ship.getAngularVelocity(),
                            newPos,
                            ship.getTransform().getShipToWorldRotation(),
                            ship.getTransform().getShipToWorldScaling(),
                            ship.getTransform().getPositionInShip()
                    );

                    // 更新船只变换
                    ((VsiShip) ship).unsafeSetKinematics(newKinematics);
                }
                // 13. 获取船只ID
                Long shipId0 = (shipThisIsIn != null) ? shipThisIsIn.getId() : null;

                Long shipId1 = ((VsiShip) ship).getId();




                // 14. 附件约束（注释掉的代码）
                /*
                // I don't recommend setting compliance lower than 1e-10 because it tends to cause instability
                // TODO: Investigate why small compliance cause instability
                val attachmentCompliance = 1e-10
                val attachmentMaxForce = 1e10
                val attachmentFixedDistance = 0.0
                val attachmentConstraint = VSAttachmentConstraint(
                    shipId0, shipId1, attachmentCompliance, attachmentLocalPos0, attachmentLocalPos1,
                    attachmentMaxForce, attachmentFixedDistance
                )
                blockEntity.get().constraintId = level.shipObjectWorld.createNewConstraint(attachmentConstraint)
                */

                // 15. 铰链方向约束
                // Hinge constraints will attempt to align the X-axes of both bodies,
                // so to align the Y axis we apply this rotation to the X-axis
                hingeOrientation = rotationQuaternion.mul(
                        new Quaterniond(new AxisAngle4d(Math.toRadians(90.0), 0.0, 0.0, 1.0)),
                        new Quaterniond()
                ).normalize();

                // 16. 创建旋转关节约束
                {
                    // I don't recommend setting compliance lower than 1e-10 because it tends to cause instability
                    double hingeOrientationCompliance = 1e-10;

                    createjoint(shipId0,shipId1,attachmentLocalPos0,attachmentLocalPos1,hingeOrientation);

                    ServerShip finalShip = (ServerShip) ship;
                    ValkyrienSkiesMod.getVsCore().getPhysTickEvent().on(event -> {
                        GameToPhysicsAdapter OrCreateGTPA = ValkyrienSkiesMod.getOrCreateGTPA(VSGameUtilsKt.getDimensionId(level));
                        if(getSpeed()!=0&& finalShip !=null){
//                        System.out.print("speed"+(int)HingeRotationCalculator.getRPMFromHinge(ship,hingeOrientation));
//                        AngularVelocityPDController angular = new AngularVelocityPDController();
//                        if (shipThisIsIn != null) {
//                            forceMagnitude = (float) angular.computeTorqueSimple(calculateAngularSpeedDifference(ship.getAngularVelocity(),shipThisIsIn.getAngularVelocity()),getSpeed() * Math.PI / 30.0,event.getDelta());
//                        }else{forceMagnitude = (float) angular.computeTorqueSimple(calculateAngularSpeedDifference(ship.getAngularVelocity(),new Vector3d(0,0,0)),getSpeed() * Math.PI / 30.0,event.getDelta());}
//                        System.out.println("/n force="+forceMagnitude);
                            Direction facing = getBlockState().getValue(FACING);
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
                            Vector3d torque=(Vector3d) computeUnlockedRotationalForce((ServerShip) finalShip, (ServerShip) shipThisIsIn,hingeConstraint,this.torque,speed);
                            //System.out.print("/n torquex="+torque.x+"torquey="+torque.y+"torquez="+torque.z);
                            OrCreateGTPA.applyInvariantTorque(shipId1,torque);
                        }

                        //rotatordata rotatordata= rotator.applyRotationAtPosition(, attachmentLocalPos1);
                        //OrCreateGTPA.applyModelForce(shipId1,rotatordata.getinPlaneForce1(), rotatordata.getpoint1());
                        //OrCreateGTPA.applyModelForce(shipId1,rotatordata.getinPlaneForce2(), rotatordata.getpoint2());
                    });
                }
            }
        }

    }
    private void createjoint(Long shipId0,Long shipId1,Vector3dc attachmentLocalPos0,Vector3dc attachmentLocalPos1,Quaterniondc hingeOrientation) {
        double attachmentMaxForce = 1e10;
        double hingeMaxTorque = 1e10;


        hingeConstraint = new VSRevoluteJoint(
                shipId0,
                new VSJointPose(attachmentLocalPos0, hingeOrientation),
                shipId1,
                new VSJointPose(attachmentLocalPos1, hingeOrientation),
                new VSJointMaxForceTorque((float) attachmentMaxForce, (float) hingeMaxTorque),
                null, // angularLimitPair
                null, // driveVelocity
                null, // driveForceLimit
                null, // driveGearRatio
                true  // driveFreeSpin
        );

        // 17. 添加关节约束到物理系统（延迟4 tick）
        ValkyrienSkiesMod.getOrCreateGTPA(VSGameUtilsKt.getDimensionId(level))
                .addJoint(hingeConstraint, 4, constraintId -> {
                    this.constraintId=constraintId;
                });
    }



    private int ticksSinceLoad = 0;
    @Override
    public void tick(){
        if (!(level instanceof ServerLevel serverLevel)) return;
//        ticksSinceLoad++;
//
//        if (ticksSinceLoad >= 20) { // 等待2个tick
//            if (run){
//                ServerShip shipThisIsIn = (ServerShip) VSGameUtilsKt.getShipManagingPos(getLevel(),getBlockPos());
//                joint(ShipId,
//                        shipThisIsIn,
//                        attachmentLocalPos1,
//                        attachmentOffset1);
//                run=false;
//            }
//        }
    }
    @Override
    public void remove(){
        if (level instanceof ServerLevel serverLevel) {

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
    @VsBeta
    public void assemble(@Nullable Direction forcedDirection){
        if (level instanceof ServerLevel) {

            BlockPos blockpos=getBlockPos().relative(forcedDirection);
            Queue<BlockPos> frontier = new LinkedList<>();
            Set<BlockPos> visited = new HashSet<>();
            List<BlockPos> blocks = new ArrayList<>();
            blocks.add(blockpos);
            frontier.add(blockpos);
            for (int limit = 100000; limit > 0; limit--) {
                BlockPos pos = frontier.poll();
                if (pos == null)
                    break;
                visited.add(pos);
                // 跳过已访问的位置
                // 2. 如果已访问，移除并继续下一个
//                if (visited.contains(pos)) {
//                    frontier.poll();  // 移除这个已访问的位置
//                    continue;
//                }
                for (Direction offset : Iterate.directions) {
                    BlockPos offsetPos = pos.relative(offset);
                    boolean wasVisited = visited.contains(offsetPos);
                    BlockState blockState = level.getBlockState(offsetPos);
                    if (pos.equals(getBlockPos()))
                        continue;
                    if (!BlockMovementChecks.isMovementAllowed(blockState, getLevel(), offsetPos)) {
                        continue;
                    }

                    boolean faceHasGlue = SuperGlueEntity.isGlued(getLevel(), pos, offset, glueToRemove);
                    if (!wasVisited  && faceHasGlue
                            ){
                        frontier.add(offsetPos);
                        blocks.add(offsetPos);
                    }
                }
            }
            // 4. 创建新船只
            VsiShip ship = (VsiShip) ShipAssembler.INSTANCE.assembleToShip(level,blocks,true,1,true);
            ServerShip shipThisIsIn = (ServerShip) VSGameUtilsKt.getShipManagingPos(getLevel(),getBlockPos());
            Quaterniondc rotationQuaternion = getrotationQuaternion();
            attachmentLocalPos1=(Vector3d) getattachmentLocalPos((ServerShip) ship, shipThisIsIn,rotationQuaternion);
            attachmentOffset1=(Vector3d) getattachmentOffset((ServerShip) ship, shipThisIsIn,rotationQuaternion);
            ShipId = ship.getId();
            joint(ShipId,
                    shipThisIsIn,
                    attachmentLocalPos1,
                    attachmentOffset1);
        }
    }
        private final double getAngularInertia(ServerShip physShip, Vector3dc localPos, Vector3dc axisGlobal) {
            Vector3d var10000 = physShip.getTransform().getShipToWorld().transformPosition(localPos, new Vector3d());
            Intrinsics.checkNotNullExpressionValue(var10000, "transformPosition(...)");
            Vector3dc globalPos = (Vector3dc)var10000;
            var10000 = globalPos.sub(physShip.getTransform().getPositionInWorld(), new Vector3d());
            Intrinsics.checkNotNullExpressionValue(var10000, "sub(...)");
            Vector3dc offset = (Vector3dc)var10000;
            System.out.println("globalPos = " + globalPos);
            System.out.println("posePos = " + (physShip.getTransform().getPositionInWorld()));
            System.out.println("offset = " + offset);
            System.out.println("offset lengthSquared = " + offset.lengthSquared());
            System.out.println("mass = " + physShip.getInertiaData().getMass());
            return this.getAngularInertia(physShip.getInertiaData().getInertiaTensor(), physShip.getTransform().getShipToWorldRotation(), physShip.getInertiaData().getMass(), offset, axisGlobal);
        }

        private final double getAngularInertia(Matrix3dc inertiaTensorLocal, Quaterniondc rotation, double mass, Vector3dc offsetGlobal, Vector3dc axisGlobal) {
            Vector3d var10000 = offsetGlobal.sub((Vector3dc)axisGlobal.mul(axisGlobal.dot(offsetGlobal), new Vector3d()), new Vector3d());
            Intrinsics.checkNotNullExpressionValue(var10000, "sub(...)");
            Vector3dc offsetPerpToAxis = (Vector3dc)var10000;
            var10000 = rotation.transformInverse(axisGlobal, new Vector3d());
            Intrinsics.checkNotNullExpressionValue(var10000, "transformInverse(...)");
            Vector3dc axisLocal = (Vector3dc)var10000;
            return inertiaTensorLocal.transform(axisLocal, new Vector3d()).dot(axisLocal) + offsetPerpToAxis.lengthSquared() * mass;
        }

        private final double parallelOperator(double left, double right) {
            return (double)1.0F / ((double)1.0F / left + (double)1.0F / right);
        }

        private final Vector3dc computeUnlockedRotationalForce(
                ServerShip physShip,
                ServerShip otherPhysShip,
                VSRevoluteJoint hingeConstraint,
                Vector3dc bearingAxis,
                float BearingRPM
        ) {
            if (bearingAxis == null) {
                return (Vector3dc)(new Vector3d());
            } else {
                Vector3d bearingAxisInGlobal = new Vector3d(bearingAxis);
                if (otherPhysShip != null) {
                    ShipTransform var10000 = otherPhysShip.getTransform();
                    if (var10000 != null) {
                        Quaterniondc var17 = var10000.getShipToWorldRotation();
                        if (var17 != null) {
                            var17.transform(bearingAxisInGlobal);
                        }
                    }
                }

                Vector3d idealRelativeOmega = bearingAxisInGlobal.mul((double)BearingRPM, new Vector3d()).mul(0.10471975511965977);
                Vector3d actualRelativeOmega = null;
                actualRelativeOmega = !physShip.isStatic() ? new Vector3d(physShip.getAngularVelocity()) : new Vector3d();
                double torqueMassMultiplier = (double)0.0F;
                if (!physShip.isStatic()) {
                    if (otherPhysShip != null && !otherPhysShip.isStatic()) {
                        double physShipInertia = this.getAngularInertia(physShip, hingeConstraint.getPose0().getPos(), (Vector3dc)bearingAxisInGlobal);
                        double otherShipInertia = this.getAngularInertia(otherPhysShip, hingeConstraint.getPose1().getPos(), (Vector3dc)bearingAxisInGlobal);
                        torqueMassMultiplier = this.parallelOperator(physShipInertia, otherShipInertia);
                        actualRelativeOmega.sub(otherPhysShip.getAngularVelocity());
                    } else {
                        torqueMassMultiplier = this.getAngularInertia(physShip, hingeConstraint.getPose0().getPos(), (Vector3dc)bearingAxisInGlobal);
                    }
                } else {
                    if (otherPhysShip == null || otherPhysShip.isStatic()) {
                        return (Vector3dc)(new Vector3d());
                    }

                    torqueMassMultiplier = this.getAngularInertia(otherPhysShip, hingeConstraint.getPose1().getPos(), (Vector3dc)bearingAxisInGlobal);
                    actualRelativeOmega.sub(otherPhysShip.getAngularVelocity());
                }

                Vector3d var18 = bearingAxis.rotate(physShip.getTransform().getRotation(), new Vector3d());
                Intrinsics.checkNotNullExpressionValue(var18, "rotate(...)");
                Vector3dc bearingAxisAfterRot = (Vector3dc)var18;
                if (otherPhysShip != null) {
                    var18 = otherPhysShip.getTransform().getRotation().transformInverse(bearingAxisAfterRot, new Vector3d());
                    Intrinsics.checkNotNullExpressionValue(var18, "transformInverse(...)");
                    bearingAxisAfterRot = (Vector3dc)var18;
                }

                if (bearingAxisAfterRot.angleCos(bearingAxis) < 0.9961947 && bearingAxisAfterRot.angleCos(bearingAxis) > -0.9961947) {
                    return (Vector3dc)(new Vector3d());
                } else {
                    var18 = idealRelativeOmega.sub((Vector3dc)actualRelativeOmega, new Vector3d());
                    Intrinsics.checkNotNullExpressionValue(var18, "sub(...)");
                    Vector3dc angularVelError = (Vector3dc)var18;
                    var18 = bearingAxisInGlobal.mul(bearingAxisInGlobal.dot(angularVelError), new Vector3d());
                    Intrinsics.checkNotNullExpressionValue(var18, "mul(...)");
                    Vector3dc angularVelErrorAlongBearingAxis = (Vector3dc)var18;
                    var18 = angularVelErrorAlongBearingAxis.mul(torqueMassMultiplier * (double)10.0F, new Vector3d());
                    Intrinsics.checkNotNullExpressionValue(var18, "mul(...)");
                    return (Vector3dc)var18;
                }
            }
        }

}