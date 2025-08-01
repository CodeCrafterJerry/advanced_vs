package net.ccvm.advancedvs.ship;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3d;
import org.valkyrienskies.core.api.ships.ServerShip;

public class WheelData {
    private volatile Vector3d force;
    public Vector3d getforce() { return force; }
    public void setforce(Vector3d force) { this.force = force; }
    public volatile ServerShip ship;
    public ServerShip getship() { return ship;}
    public void setship(ServerShip ship) { this.ship = ship; }
    private volatile BlockPos blockpos;
    public BlockPos getBlockpos() { return blockpos; }
    public void setBlockpos(BlockPos pos) { this.blockpos = pos; }
    private volatile Vector3d pos;
    public Vector3d getPos() { return pos; }
    public void setPos(Vector3d pos) { this.pos = pos; }

}
