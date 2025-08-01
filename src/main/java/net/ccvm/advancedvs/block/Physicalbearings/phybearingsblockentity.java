package net.ccvm.advancedvs.block.Physicalbearings;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.*;
import org.valkyrienskies.core.api.ships.ServerShip;
import org.valkyrienskies.core.api.ships.Ship;
import org.valkyrienskies.core.apigame.constraints.VSAttachmentConstraint;
import org.valkyrienskies.core.apigame.constraints.*;
import org.valkyrienskies.mod.common.VSGameUtilsKt;

import java.lang.Math;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.valkyrienskies.core.apigame.constraints.VSHingeOrientationConstraint;

import static net.ccvm.advancedvs.block.Physicalbearings.phybearingsblock.FACING;

public class phybearingsblockentity extends KineticBlockEntity {
    private boolean redstone = false;
    private boolean hinge = false;
    private BlockPos otherHingePos;
    private Integer constraintId;
    private ServerShip ship;
    private double expand=0.01;
    private boolean onerun = false;
    private int attachId = -1;
    private int hingeId = -1;
    private int parallelRotDampingid=-1;
    private int perpendicularRotDampingid=-1;
    private int posDampingid=-1;

    // 额外保存以下
    private Direction facing;
    private Quaterniondc hingeOrientation;
    public phybearingsblockentity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        ship = (ServerShip) VSGameUtilsKt.getShipObjectManagingPos(getLevel(), pos);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }
    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        if (compound.contains("hinge")) onerun = compound.getBoolean("hinge");
        hinge=onerun;
    }


    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putBoolean("hinge",hinge);

    }
    /*
    public void createVSconstraint(Long shipId0,Long shipId1,Vector3dc attachmentLocalPos0,Vector3dc attachmentLocalPos1){

        Vector3d block = new Vector3d((getBlockPos().getX() + 0.5), (getBlockPos().getY() + 0.5), (getBlockPos().getZ() + 0.5));

    }*/

    protected Long getBodyId() {
        if (ship != null) {
            return ship.getId();
        }
        return VSGameUtilsKt.getShipObjectWorld((ServerLevel)  getLevel()).getDimensionToGroundBodyIdImmutable().get(VSGameUtilsKt.getDimensionId(getLevel()));
    }
    public void createConstraint() {


    }
    public Integer getConstraintId() {
        return constraintId;
    }

    public void setConstraintId(Integer constraintId) {
        this.constraintId = constraintId;
    }
    private boolean prevPowered = false;
    @Override
    public void tick(){
        if (!(level instanceof ServerLevel serverLevel)) return;
        boolean powered = getMaxInputSignal() > 0;

        if (powered && !prevPowered&&!hinge||onerun) {
            ship = (ServerShip) VSGameUtilsKt.getShipObjectManagingPos(getLevel(), getBlockPos());
            Quaterniondc rotationQuaternion;
            Direction facing = getBlockState().getValue(FACING);
            // Vector3d block = new Vector3d((getBlockPos().getX() + 0.5), (getBlockPos().getY() + 0.5), (getBlockPos().getZ() + 0.5));
            Vector3d block = new Vector3d((getBlockPos().getX() + 0.5), (getBlockPos().getY() + 0.5), (getBlockPos().getZ() + 0.5));
            switch (facing) {
                case DOWN:
                    rotationQuaternion = new Quaterniond(new AxisAngle4d(Math.PI, new Vector3d(1.0, 0.0, 0.0)));
                    block = new Vector3d((getBlockPos().getX() + 0.5), (getBlockPos().getY() + 0.5 - 1), (getBlockPos().getZ() + 0.5));
                    break;
                case NORTH:
                    rotationQuaternion = new Quaterniond(
                            new AxisAngle4d(Math.PI, new Vector3d(0.0, 1.0, 0.0)))
                            .mul(new Quaterniond(
                                    new AxisAngle4d(Math.PI / 2.0, new Vector3d(1.0, 0.0, 0.0))
                            ))
                            .normalize();
                    block = new Vector3d((getBlockPos().getX() + 0.5), (getBlockPos().getY() + 0.5), (getBlockPos().getZ() + 0.5 - 1));
                    break;
                case EAST:
                    rotationQuaternion = new Quaterniond(
                            new AxisAngle4d(0.5 * Math.PI, new Vector3d(0.0, 1.0, 0.0)))
                            .mul(new Quaterniond(
                                    new AxisAngle4d(Math.PI / 2.0, new Vector3d(1.0, 0.0, 0.0))
                            ))
                            .normalize();
                    block = new Vector3d((getBlockPos().getX() + 0.5 + 1), (getBlockPos().getY() + 0.5), (getBlockPos().getZ() + 0.5));
                    break;
                case SOUTH:
                    rotationQuaternion = new Quaterniond(
                            new AxisAngle4d(Math.PI / 2.0, new Vector3d(1.0, 0.0, 0.0)))
                            .normalize();
                    block = new Vector3d((getBlockPos().getX() + 0.5), (getBlockPos().getY() + 0.5), (getBlockPos().getZ() + 0.5 + 1));
                    break;
                case WEST:
                    rotationQuaternion = new Quaterniond(
                            new AxisAngle4d(1.5 * Math.PI, new Vector3d(0.0, 1.0, 0.0)))
                            .mul(new Quaterniond(
                                    new AxisAngle4d(Math.PI / 2.0, new Vector3d(1.0, 0.0, 0.0))
                            ))
                            .normalize();
                    block = new Vector3d((getBlockPos().getX() + 0.5 - 1), (getBlockPos().getY() + 0.5), (getBlockPos().getZ() + 0.5));
                    break;
                case UP:
                    // 不做旋转（默认单位四元数）
                    rotationQuaternion = new Quaterniond();
                    block = new Vector3d((getBlockPos().getX() + 0.5), (getBlockPos().getY() + 0.5 + 1), (getBlockPos().getZ() + 0.5));
                    break;
                default:
                    // 理论上不可能，但作为兜底处理
                    rotationQuaternion = new Quaterniond();
                    break;
            }


            /*Vec3 block = new Vec3(new Vector3f((float) (getBlockPos().getX() + 0.5), (float) (getBlockPos().getY() + 0.5), (float) (getBlockPos().getZ() + 0.5)));
            Vec3 checkPosWorld = VSGameUtilsKt.toWorldCoordinates(getLevel(), block);*/

            Vector3d checkPosWorld = VSGameUtilsKt.toWorldCoordinates(getLevel(), block);
            List<Vector3d> poslist = VSGameUtilsKt.transformToNearbyShipsAndWorld(getLevel(), block.x, block.y, block.z, expand);
            //VSGameUtilsKt.transformFromWorldToNearbyShipsAndWorld(getLevel(),new AABB(checkPosWorld, checkPosWorld).setMaxX(+expand).setMaxY(+expand).setMaxZ(+expand).setMinX(-expand).setMinY(-expand).setMinZ(-expand), aabb -> {
            // Vector3d pos = VSGameUtilsKt.transformAabbToWorld(getLevel(),new AABBd(checkPosWorld, checkPosWorld).setMin(-expand,-expand,-expand).setMax(expand,expand,expand)).center(new Vector3d());
            // Vector3d  pos=new Vector3d(aabb.getCenter().x,aabb.getCenter().y,aabb.getCenter().z);
            if (poslist.isEmpty()) {
                return;

            }
            Vector3d center = new Vector3d(block.x, block.y, block.z);
            Vector3d pos = null;
            double bestDist = Double.MAX_VALUE;
            for (Vector3d p : poslist) {
                if (!p.isFinite()) continue;
                double d2 = p.distanceSquared(center);
                if (d2 < bestDist) {
                    bestDist = d2;
                    pos = p;
                }
            }
            if (pos == null) return;
            Ship otherShip = VSGameUtilsKt.getShipManagingPos(getLevel(), pos);
            Long otherId;
            if (otherShip != null) {
                otherId = otherShip.getId();


            } else {
                otherId = VSGameUtilsKt.getShipObjectWorld((ServerLevel) getLevel()).getDimensionToGroundBodyIdImmutable().get(VSGameUtilsKt.getDimensionId(getLevel()));
                if (otherId == null) return;
            }
            //poslist.get(999);
            if (otherId.equals(getBodyId())) return;

            BlockPos checkBlock = new BlockPos((int) Math.floor(pos.x), (int) Math.floor(pos.y), (int) Math.floor(pos.z));
            // if (Blocks.VOID_AIR.defaultBlockState()==(level.getBlockState(checkBlock))) return;
            Vector3d otherPosWorld = new Vector3d(pos);
            if (otherShip != null) {
                otherPosWorld = otherShip.getTransform().getShipToWorld().transformPosition(otherPosWorld);
            }
            Vector3dc localPos0, localPos1;

            if (ship == null) {
                //贴纸在地面，target 是船
                localPos0 = checkPosWorld;
                localPos1 = otherShip.getTransform().getWorldToShip().transformPosition(otherPosWorld);
            } else {
                localPos1 = otherShip.getTransform().getWorldToShip().transformPosition(otherPosWorld);
                localPos0 = ship.getTransform().getWorldToShip().transformPosition(block);
            }
            double compliance = 1e-10;
            double maxForce = 1e10;
            long shipId0=getBodyId();
            long shipId1=otherId;
            VSAttachmentConstraint attach = new VSAttachmentConstraint(
                    shipId0, shipId1, compliance, localPos0, localPos1, maxForce, 0.0);

            double hingeOrientationCompliance = 1e-10;
            double hingeMaxTorque = 1e10;

            Quaterniondc hingeOrientation = rotationQuaternion.mul(new Quaterniond(new AxisAngle4d(Math.toRadians(90.0), 0.0, 0.0, 1.0)), new Quaterniond()).normalize();
            VSHingeOrientationConstraint hingeConstraint = new VSHingeOrientationConstraint(
                    getBodyId(), otherId, hingeOrientationCompliance, hingeOrientation, hingeOrientation, hingeMaxTorque
            );
            hingeId = VSGameUtilsKt.getShipObjectWorld((ServerLevel) level).createNewConstraint(hingeConstraint);
            attachId = VSGameUtilsKt.getShipObjectWorld((ServerLevel) level).createNewConstraint(attach);
            // Add position damping to make the hinge more stable
            VSPosDampingConstraint posDampingConstraint = new VSPosDampingConstraint(shipId0, shipId1, 1e-10, localPos0, localPos1, 1e10, 1e-2);
            posDampingid = VSGameUtilsKt.getShipObjectWorld((ServerLevel) level).createNewConstraint(posDampingConstraint);

            // Add perpendicular rotation damping to make the hinge more stable
            VSRotDampingConstraint perpendicularRotDampingConstraint = new VSRotDampingConstraint(shipId0, shipId1, 1e-10, hingeOrientation, hingeOrientation, 1e10, 1e-2, VSRotDampingAxes.ALL_AXES);
            perpendicularRotDampingid = VSGameUtilsKt.getShipObjectWorld((ServerLevel) level).createNewConstraint(perpendicularRotDampingConstraint);

            // Add parallel rotation damping to prevent the hinge from spinning forever
            VSRotDampingConstraint parallelRotDampingConstraint = new VSRotDampingConstraint(shipId0, shipId1, 0.0, hingeOrientation, hingeOrientation, 1e10, 1e-1, VSRotDampingAxes.PARALLEL);
            parallelRotDampingid = VSGameUtilsKt.getShipObjectWorld((ServerLevel) level).createNewConstraint(parallelRotDampingConstraint);
            hinge = true;
            onerun=true;
        } else if(powered && !prevPowered&&hinge){
            hinge = false;
            VSGameUtilsKt.getShipObjectWorld((ServerLevel) level).removeConstraint(hingeId);
            VSGameUtilsKt.getShipObjectWorld((ServerLevel) level).removeConstraint(attachId);
            VSGameUtilsKt.getShipObjectWorld((ServerLevel) level).removeConstraint(posDampingid);
            VSGameUtilsKt.getShipObjectWorld((ServerLevel) level).removeConstraint(perpendicularRotDampingid);
            VSGameUtilsKt.getShipObjectWorld((ServerLevel) level).removeConstraint(parallelRotDampingid);
        }
        if (onerun) {
            onerun = false;
        }
        prevPowered = powered;
    }
    @Override
    public void remove(){
        if (level instanceof ServerLevel serverLevel) {
        VSGameUtilsKt.getShipObjectWorld((ServerLevel) level).removeConstraint(hingeId);
        VSGameUtilsKt.getShipObjectWorld((ServerLevel) level).removeConstraint(attachId);
        VSGameUtilsKt.getShipObjectWorld((ServerLevel) level).removeConstraint(posDampingid);
        VSGameUtilsKt.getShipObjectWorld((ServerLevel) level).removeConstraint(perpendicularRotDampingid);
        VSGameUtilsKt.getShipObjectWorld((ServerLevel) level).removeConstraint(parallelRotDampingid);}}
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