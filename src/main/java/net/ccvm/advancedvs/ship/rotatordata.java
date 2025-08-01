package net.ccvm.advancedvs.ship;

import net.minecraft.core.BlockPos;
import org.joml.Quaterniondc;
import org.joml.Vector3d;
import org.valkyrienskies.core.api.ships.ServerShip;

public class rotatordata {
    public volatile ServerShip ship;
    public ServerShip getship() { return ship;}
    public void setship(ServerShip ship) { this.ship = ship; }
    private volatile Vector3d pos;
    public Vector3d getpos() { return pos; }
    public void setpos(Vector3d pos) { this.pos = pos; }
    private volatile Vector3d force;
    public Vector3d getforce() { return force; }
    public void setforce(Vector3d force) { this.force = force; }
}
