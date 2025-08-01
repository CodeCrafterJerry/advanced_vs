package net.ccvm.advancedvs.ship;

import net.ccvm.advancedvs.Config;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.valkyrienskies.core.api.ships.PhysShip;
import org.valkyrienskies.core.api.ships.ServerShip;
import org.valkyrienskies.core.api.ships.properties.ShipTransform;
import org.valkyrienskies.core.impl.game.ships.PhysShipImpl;
import org.valkyrienskies.mod.common.VSGameUtilsKt;
import org.valkyrienskies.mod.common.ValkyrienSkiesMod;
import org.valkyrienskies.mod.common.util.VectorConversionsMCKt;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

//import static org.openjdk.nashorn.internal.objects.Global.print;
public class Executiveforce {
	private static Map<String, Map> thrusterdatamap = new ConcurrentHashMap<>();
	private static Map<String, Map> wheeldata = new ConcurrentHashMap<>();
	private static Map<String, Map> rotatordata = new ConcurrentHashMap<>();
	private static final Object thrusterLock = new Object();
	private static final Object wheelLock = new Object();
	private static final Object rotatorLock = new Object();

	public static void Thrusterput(ThrusterData run){
		synchronized(thrusterLock) {
			Map<String, Object> mixedList = new ConcurrentHashMap<>();
			if (thrusterdatamap.get(String.valueOf(run.getship().getId())) != null) {mixedList = (Map<String, Object>) thrusterdatamap.get(String.valueOf(run.getship().getId()));}
			mixedList.put(String.valueOf((run.getPos().getX()+run.getPos().getY()+run.getPos().getZ())),run);

			thrusterdatamap.put(String.valueOf(run.getship().getId()), mixedList);
		}
		//thrusterdatamap.put(String.valueOf(run.getship().getId()), run);
	}
	public static void Thrusterremove(ThrusterData run){
		synchronized(thrusterLock) {
			Map<String, Object> mixedList = new ConcurrentHashMap<>();
			if (thrusterdatamap.get(String.valueOf(run.getship().getId())) == null) {return;}
			mixedList.remove(String.valueOf((run.getPos().getX()+run.getPos().getY()+run.getPos().getZ())));
			thrusterdatamap.put(String.valueOf(run.getship().getId()), mixedList);
		}
	}
	public static void wheelput(WheelData run){
		synchronized(wheelLock) {
			Map<String, Object> mixedList = new ConcurrentHashMap<>();
			if (wheeldata.get(String.valueOf(run.getship().getId())) != null) {mixedList = (Map<String, Object>) wheeldata.get(String.valueOf(run.getship().getId()));}
			mixedList.put(String.valueOf((run.getBlockpos().getX()+run.getBlockpos().getY()+run.getBlockpos().getZ())),run);

			wheeldata.put(String.valueOf(run.getship().getId()), mixedList);
			//thrusterdatamap.put(String.valueOf(run.getship().getId()), run);
		}
	}
	public static void wheelremove(WheelData run){
		synchronized(wheelLock) {
			Map<String, Object> mixedList = new ConcurrentHashMap<>();
			if (wheeldata.get(String.valueOf(run.getship().getId())) == null) {return;}
			mixedList.remove(String.valueOf((run.getBlockpos().getX()+run.getBlockpos().getY()+run.getBlockpos().getZ())));
			wheeldata.put(String.valueOf(run.getship().getId()), mixedList);
		}
	}
	public static void rotatorput(rotatordata run){
		synchronized(rotatorLock) {
			Map<String, Object> mixedList = new ConcurrentHashMap<>();
			if (rotatordata.get(String.valueOf(run.getship().getId())) != null) {mixedList = (Map<String, Object>) rotatordata.get(String.valueOf(run.getship().getId()));}
			mixedList.put(String.valueOf((run.getpos().x()+run.getpos().y()+run.getpos().z())),run);

			rotatordata.put(String.valueOf(run.getship().getId()), mixedList);
		}
	}
	public static void rotatorremove(rotatordata run){
		synchronized(rotatorLock) {
			Map<String, Object> mixedList = new ConcurrentHashMap<>();
			if (rotatordata.get(String.valueOf(run.getship().getId())) == null) {return;}
			mixedList.remove(String.valueOf((run.getpos().x()+run.getpos().y()+run.getpos().z())));
			rotatordata.put(String.valueOf(run.getship().getId()), mixedList);
		}
	}
	private static Vector3d relativePos = new Vector3d();
	private static final Vector3d worldForceDirection = new Vector3d();
	private static final Vector3d worldForce = new Vector3d();
	//推进器推力计算
	public static void Thruster(PhysShip physShip) {
		synchronized(thrusterLock) {
			if (thrusterdatamap.get(String.valueOf(physShip.getId())) == null) {
				return;
			}
			Map<String, ThrusterData> map = thrusterdatamap.get(String.valueOf(physShip.getId()));
			PhysShipImpl ship = (PhysShipImpl) physShip;
			for (Map.Entry<String, ThrusterData> entry : map.entrySet()) {
				ThrusterData data = entry.getValue();



				float thrust = data.getThrust();
				if (thrust == 0) return;
				// 2. 从配置读取最大速度，用于后续判断是否超速
				final int maxSpeed = data.getmaxspeed();
				//Direction from ship space to world space
				final ShipTransform transform = ship.getTransform();
				final Vector3dc shipCenterOfMass = transform.getPositionInShip();
				relativePos = VectorConversionsMCKt.toJOMLD(data.getPos())
						.add(0.5, 0.5, 0.5)
						.sub(shipCenterOfMass);
				transform.getShipToWorld().transformDirection(data.getDirection(), worldForceDirection);
				worldForceDirection.normalize();
				worldForce.set(worldForceDirection).mul(thrust);
				// 5. 获取当前线速度
				final Vector3dc linearVelocity = ship.getVelocity();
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
							ship.applyInvariantForceToPos(perpendicularForce, relativePos);

							// 6.4 对平行分量做限速处理，然后施加线性力，防止超过 maxSpeed
							applyScaledForce(ship, linearVelocity, parallelForce, maxSpeed);
						}
						return;  // 早期返回，避免后续重复施力
					}
				}
				physShip.applyInvariantForceToPos(worldForce, relativePos);
			}
			// 迭代和修改推力器数据的代码
		}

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
		double mass = ship.get_inertia().getShipMass();
		if (mass <= 0) return; //Same with tps but in case of negative mass we can accidentally create alcubierre bubble

		forceToScale.mul(deltaTime / mass, scaledForce_temp1);
		linearVelocity.add(scaledForce_temp1, scaledForce_temp2);
		scaledForce_temp2.normalize(maxSpeed, scaledForce_temp3);
		scaledForce_temp3.sub(linearVelocity, scaledForce_temp1);
		scaledForce_temp1.mul(mass / deltaTime, scaledForce_temp2);
		ship.applyInvariantForce(scaledForce_temp2);
	}
	public static void run(PhysShip physShip){

		//applyInvariantTorque(new Vector3d(20000, 0, 0));
		Thruster(physShip);
		wheel(physShip);
		rotator(physShip);
	}
	public static void wheel(PhysShip physShip){
		if (wheeldata.get(String.valueOf(physShip.getId())) == null) {
			return;
		}
		Map<String, WheelData> map = wheeldata.get(String.valueOf(physShip.getId()));
		for (Map.Entry<String, WheelData> entry : map.entrySet()) {
			WheelData data = entry.getValue();

		}

	}
	double Kp = 100.0;
	double Ki = 0.0;
	double Kd = 20.0;
	private double prevError = 0;
	private double integral = 0;

	//物理轴承旋转实现
	public static void rotator(PhysShip physShip){
		synchronized(rotatorLock) {
			if (rotatordata.get(String.valueOf(physShip.getId())) == null) {
				return;
			}
			Map<String, rotatordata> map = rotatordata.get(String.valueOf(physShip.getId()));
			for (Map.Entry<String, rotatordata> entry : map.entrySet()) {
				rotatordata data = entry.getValue();
				if(data.getpos().x()==0||data.getpos().y()==0||data.getpos().z()==0) return;
				//physShip.applyRotDependentForce(new Vector3d(100000,0,0));
				//physShip.applyInvariantForce(new Vector3d(0,10000,0));
				physShip.applyRotDependentForceToPos(data.getforce(), data.getpos());

			}
		}
	}
}
