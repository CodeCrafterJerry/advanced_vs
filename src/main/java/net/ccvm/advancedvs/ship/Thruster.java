package net.ccvm.advancedvs.ship;

import net.ccvm.advancedvs.thruster.thrusterblock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.valkyrienskies.core.api.ships.PhysShip;
import org.valkyrienskies.core.api.ships.properties.ShipTransform;
import org.valkyrienskies.core.impl.game.ships.PhysShipImpl;
import org.valkyrienskies.mod.common.VSGameUtilsKt;
import org.valkyrienskies.mod.common.ValkyrienSkiesMod;
import org.valkyrienskies.mod.common.util.VectorConversionsMCKt;

public class Thruster {
    private static final Vector3d worldForceDirection = new Vector3d();
    private static final Vector3d worldForce = new Vector3d();
    public static void applyforce(PhysShip physShip, int maxSpeed, int thrust, BlockPos pos, BlockState state) {
        if (physShip == null)return;
        if (thrust == 0) return;
        // 2. 从配置读取最大速度，用于后续判断是否超速
        //Direction from ship space to world space
        final ShipTransform transform;
        transform = physShip.getTransform();
        final Vector3dc shipCenterOfMass = transform.getPositionInShip();
        Vector3d relativePos = VectorConversionsMCKt.toJOMLD(pos)
                .add(0.5, 0.5, 0.5)
                .sub(shipCenterOfMass);
        transform.getShipToWorld().transformDirection(VectorConversionsMCKt.toJOMLD(state.getValue(thrusterblock.FACING).getNormal()), worldForceDirection);
        worldForceDirection.normalize();
        worldForce.set(worldForceDirection).mul(thrust);
        // 5. 获取当前线速度
        final Vector3dc linearVelocity = physShip.getVelocity();
        // 6. 如果当前速度已达到或超过最大速度
        if (linearVelocity.lengthSquared() >= maxSpeed * maxSpeed) {
            double dot = worldForce.dot(linearVelocity);  // 推力方向与速度方向的点积
            // 若两者同向（即继续加速方向上）
            if (dot > 0) {
                double forceLengthSq = worldForce.lengthSquared();
                if (forceLengthSq > 1e-9) {
                    Vector3d velocityDirection=new Vector3d();
                    Vector3d parallelForce = new Vector3d();
                    Vector3d perpendicularForce = new Vector3d();
                    // 6.1 计算当前速度方向的单位向量
                    velocityDirection= velocityDirection.set(linearVelocity).normalize();

                    // 6.2 分解推力为平行分量和平面（垂直速度）分量
                    double parallelMagnitude = worldForce.dot(velocityDirection);
                    parallelForce.set(velocityDirection).mul(parallelMagnitude);
                    perpendicularForce.set(worldForce).sub(parallelForce);

                    // 6.3 施加垂直于速度方向的推力，这会改变方向／角动量
                    physShip.applyModelForce(perpendicularForce, relativePos);

                    // 6.4 对平行分量做限速处理，然后施加线性力，防止超过 maxSpeed
                    applyScaledForce((PhysShipImpl) physShip, linearVelocity, parallelForce, maxSpeed);
                }
                return;  // 早期返回，避免后续重复施力
            }
        }
        physShip.applyInvariantForceToPos(worldForce, relativePos);
    }
    private static final Vector3d scaledForce_temp1 = new Vector3d();
    private static final Vector3d scaledForce_temp2 = new Vector3d();
    private static final Vector3d scaledForce_temp3 = new Vector3d();
    private static void applyScaledForce(PhysShipImpl ship, Vector3dc linearVelocity, Vector3d forceToScale, float maxSpeed){
        var currentServer = ValkyrienSkiesMod.getCurrentServer();
        if (currentServer == null) return;

        var pipeline = VSGameUtilsKt.getVsPipeline(currentServer);
        double physTps = pipeline.computePhysTps();
        if (physTps <= 0) return; // Sometimes physics runs backwards and this results in timeline splitting, we try to avoid that with this line
        double deltaTime = 1.0 / physTps;
        double mass = ship.getMass();
        if (mass <= 0) return; //Same with tps but in case of negative mass we can accidentally create alcubierre bubble

        forceToScale.mul(deltaTime / mass, scaledForce_temp1);
        linearVelocity.add(scaledForce_temp1, scaledForce_temp2);
        scaledForce_temp2.normalize(maxSpeed, scaledForce_temp3);
        scaledForce_temp3.sub(linearVelocity, scaledForce_temp1);
        scaledForce_temp1.mul(mass / deltaTime, scaledForce_temp2);
        ship.applyInvariantForce(scaledForce_temp2);
    }
}
