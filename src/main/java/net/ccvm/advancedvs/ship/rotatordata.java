package net.ccvm.advancedvs.ship;

import net.minecraft.core.BlockPos;
import org.joml.Quaterniondc;
import org.joml.Vector3d;
import org.valkyrienskies.core.api.ships.ServerShip;

public class rotatordata {
    public volatile Vector3d inPlaneForce1;
    public volatile Vector3d inPlaneForce2;
    public volatile Vector3d point1;
    public volatile Vector3d point2;
    public rotatordata(Vector3d inPlaneForce1, Vector3d inPlaneForce2,Vector3d point1, Vector3d point2) {
        this.inPlaneForce1=inPlaneForce1;
        this.inPlaneForce2=inPlaneForce2;
        this.point1=point1;
        this.point2=point2;
    }
    public Vector3d getinPlaneForce1(){return inPlaneForce1;}
    public Vector3d getinPlaneForce2(){return inPlaneForce2;}
    public Vector3d getpoint1(){return point1;}
    public Vector3d getpoint2(){return point2;}
    public void setinPlaneForce1(Vector3d inPlaneForce1){this.inPlaneForce1=inPlaneForce1;}
    public void setinPlaneForce2(Vector3d inPlaneForce2){this.inPlaneForce2=inPlaneForce2;}
    public void setpoint1(Vector3d point1){this.point1=point1;}
    public void setpoint2(Vector3d point2){this.point2=point2;}
}
