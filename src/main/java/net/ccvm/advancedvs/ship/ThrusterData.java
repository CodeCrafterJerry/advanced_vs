package net.ccvm.advancedvs.ship;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3d;
import org.valkyrienskies.core.api.ships.ServerShip;

public class ThrusterData {
	private volatile float thrust;
	public float getThrust() { return thrust; }
	public void setThrust(float thrust) { this.thrust = thrust; }
	private volatile int maxspeed;
	public int getmaxspeed() { return maxspeed; }
	public void setmaxspeed(int maxspeed) { this.maxspeed = maxspeed; }
	//Direction in ship space. Expected to be normalized
	private volatile Vector3d direction;
	public Vector3d getDirection() { return direction; }
	public void setDirection(Vector3d direction) { this.direction = direction; }
	private volatile BlockPos pos;
	public BlockPos getPos() { return pos; }
	public void setPos(BlockPos pos) { this.pos = pos; }
	public volatile ServerShip ship;
	public ServerShip getship() { return ship;}
	public void setship(ServerShip ship) { this.ship = ship; }
	public volatile BlockState state;
	public BlockState getstate() { return state;}
	public void setstate(BlockState state) { this.state = state; }

}