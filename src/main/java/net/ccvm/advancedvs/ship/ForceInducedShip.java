package net.ccvm.advancedvs.ship;

import net.ccvm.advancedvs.ship.Executiveforce;
import org.jetbrains.annotations.NotNull;
import org.valkyrienskies.core.api.ships.PhysShip;
import org.valkyrienskies.core.api.ships.ServerShip;
import org.valkyrienskies.core.api.ships.ShipForcesInducer;

public class ForceInducedShip implements ShipForcesInducer {
    public static ForceInducedShip getOrCreate(@NotNull ServerShip ship){
        ForceInducedShip obj = ship.getAttachment(ForceInducedShip.class);
        //this.data = data;
        if(obj == null) {
            obj = new ForceInducedShip();
            ship.saveAttachment(ForceInducedShip.class, obj);
        }
        return obj;
    }
    @Override
    public void applyForces(@NotNull PhysShip physShip) {
        Executiveforce.run(physShip);
    }
}
