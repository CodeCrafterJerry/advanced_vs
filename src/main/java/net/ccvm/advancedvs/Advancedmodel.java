package net.ccvm.advancedvs;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;

public class Advancedmodel {
    public static final PartialModel PHY_BEARING = PartialModel.of(AdvancedVsMod.resourceLocation("block/pumpjack_bearing_top"));
    public static final PartialModel ROTATOR = PartialModel.of(AdvancedVsMod.resourceLocation("block/rotator_center"));
    public static final PartialModel THRUSTER_FAN= PartialModel.of(AdvancedVsMod.resourceLocation("block/thruster_fan"));
    public static final PartialModel SHAFT_SOUTH= PartialModel.of(AdvancedVsMod.resourceLocation("block/shaft_south"));
    public static final PartialModel PROPELLER_BEARING_CENTER= PartialModel.of(AdvancedVsMod.resourceLocation("block/propeller_bearing_center"));
    public static final PartialModel FLAP_BEARING= PartialModel.of(AdvancedVsMod.resourceLocation("block/flap_bearing_top"));
    public static final PartialModel ENGINEAFTER1=PartialModel.of(AdvancedVsMod.resourceLocation("block/turbojet_engine/after1"));
    public static void init() {}
}
