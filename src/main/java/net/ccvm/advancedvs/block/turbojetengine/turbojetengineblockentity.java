package net.ccvm.advancedvs.block.turbojetengine;

import com.simibubi.create.content.contraptions.AssemblyException;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.fluid.SmartFluidTank;
import com.simibubi.create.foundation.utility.CreateLang;
import net.ccvm.advancedvs.AdvancedVsModContents;
import net.ccvm.advancedvs.AdvancedVsParticleType;
import net.ccvm.advancedvs.Config;
import net.ccvm.advancedvs.ship.Executiveforce;
import net.ccvm.advancedvs.ship.ForceInducedShip;
import net.ccvm.advancedvs.ship.ThrusterData;
import net.ccvm.advancedvs.thruster.thrusterblock;
import net.createmod.catnip.lang.LangBuilder;
import net.createmod.catnip.math.AngleHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.joml.Vector3d;
import org.valkyrienskies.core.api.ships.ServerShip;
import org.valkyrienskies.mod.common.VSGameUtilsKt;
import org.valkyrienskies.mod.common.util.VectorConversionsMCKt;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.constant.DefaultAnimations;
import software.bernie.geckolib.constant.dataticket.DataTicket;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.Random;

import static net.ccvm.advancedvs.block.Physicalbearings.phybearingsblock.FACING;

public class turbojetengineblockentity extends KineticBlockEntity implements GeoBlockEntity {
    //protected static final RawAnimation DEPLOY_ANIM = RawAnimation.begin().thenPlay("misc.deploy").thenLoop("misc.idle");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final SmartFluidTank internalTank = new SmartFluidTank(200, this::onTankChanged);
    protected static final RawAnimation OPEN_UP= RawAnimation.begin().thenPlay("turbojet_engine_after_open_up");
    protected static final RawAnimation CLOSE_UP = RawAnimation.begin().thenPlay("turbojet_engine_after_close_up");
    protected static final RawAnimation OPEN_DOWN= RawAnimation.begin().thenPlay("turbojet_engine_after_open_down");
    protected static final RawAnimation CLOSE_DOWN = RawAnimation.begin().thenPlay("turbojet_engine_after_close_down");
    protected static final RawAnimation OPEN_WEST= RawAnimation.begin().thenPlay("turbojet_engine_after_open_west");
    protected static final RawAnimation CLOSE_WEST = RawAnimation.begin().thenPlay("turbojet_engine_after_close_west");
    protected static final RawAnimation OPEN_EAST= RawAnimation.begin().thenPlay("turbojet_engine_after_open_east");
    protected static final RawAnimation CLOSE_EAST = RawAnimation.begin().thenPlay("turbojet_engine_after_close_east");
    public final IFluidHandler handler;  // ⚠️ 注意：是 public 字段，以便能力注册访问
    private Direction inputside=Direction.UP;
    private int thruster= 0;
    private int currentTick = 0;
    public turbojetengineblockentity(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
        super(typeIn, pos, state);
        handler = new IFluidHandler() {
            @Override public int getTanks() { return internalTank.getTanks(); }
            @Override public FluidStack getFluidInTank(int t) { return internalTank.getFluidInTank(t); }
            @Override public int getTankCapacity(int t) { return internalTank.getTankCapacity(t); }
            @Override public boolean isFluidValid(int t, FluidStack stack) {
                //return stack.is(LAVA_TYPE);
                return internalTank.isFluidValid(t, stack);
            }

            @Override public int fill(FluidStack resource, IFluidHandler.FluidAction action) {
                return internalTank.fill(resource, action);
            }

            @Override public FluidStack drain(FluidStack resource, IFluidHandler.FluidAction action) {
                return internalTank.drain(resource.getAmount(), action);
            }

            @Override public FluidStack drain(int maxDrain, IFluidHandler.FluidAction action) {
                return internalTank.drain(maxDrain, action);
            }
        };
    }
    private void onTankChanged(FluidStack newFluid) {
        setChanged();
        sendData();   // ➕ 加上这句：服务端向客户端同步状态
    }
    public SmartFluidTank getinternalTank() {
        return internalTank;
    }
    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking){
        //Thruster status

        LangBuilder status;
        if (internalTank.getFluidAmount()>= Config.fuel_rate && getMaxInputSignal()==0){
            status = CreateLang.translate("gui.goggles.thruster.status.adequate_fuel", new Object[0]).style(ChatFormatting.GOLD);
        } else if((internalTank.getFluidAmount()<Config.fuel_rate)){
            status = CreateLang.translate("gui.goggles.thruster.status.no_fuel", new Object[0]).style(ChatFormatting.RED);
        } else if(getMaxInputSignal()>0){
            status = CreateLang.translate("gui.goggles.thruster.status.power_fuel", new Object[0]).style(ChatFormatting.GREEN);
        }else{
            status = CreateLang.translate("gui.goggles.thruster.status.error_fuel", new Object[0]).style(ChatFormatting.YELLOW);
        }

        CreateLang.translate("gui.goggles.thruster.status", new Object[0]).text(":").space().add(status).forGoggles(tooltip);
        containedFluidTooltip(tooltip, isPlayerSneaking, internalTank);
        return true;
    }


    public static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                AdvancedVsModContents.TURBOJET_ENGINE_BLOCK_ENTITY.get(),
                (be, side) -> {
                    // 允许从 block 状态的 BACK（相反）方向输入流体
                    /*Direction allowed = be.getBlockState()
                            .getValue(turbojetengineblock.FACING)
                            .getClockWise();*/

                    if (side == be.inputside) {
                        return be.handler;
                    }
                    //return be.handler;
                    return null;
                }
        );
    }
    @Override
    public void tick() {
        currentTick++;
        if (getinternalTank().getFluidAmount()>10&currentTick % (1 * 2) == 0||getinternalTank().getFluidAmount()==10)
            thruster=getMaxInputSignal()*110/15;
        else if(!(getinternalTank().getFluidAmount()>10||getinternalTank().getFluidAmount()==10))
            thruster=0;
        Direction facing = getBlockState().getValue(FACING);
        Vector3d torque = new Vector3d();
        switch (facing) {
            case NORTH:
                torque = new Vector3d(0, 0, -1);
                break;
            case SOUTH:
                torque = new Vector3d(0, 0, 1);
                break;
            case EAST:
                torque = new Vector3d(1, 0, 0);
                break;
            case WEST:
                torque = new Vector3d(-1, 0, 0);
                break;
            default:
                // 默认不施加力
                torque = new Vector3d(1,0,0);
                break;
        }

        if (thruster>100){
            for (int i = 0; i < 20; i++) {
                double px = getBlockPos().getX() + (random(0.6)+0.2)+1.5*torque.x;
                double py = getBlockPos().getY() + random(0.6)+0.2;
                double pz = getBlockPos().getZ() + (random(1) +1.5*torque.z);

                double vx = torque.x*(1.5+random(1));
                double vz = torque.z*(1.5+random(1));
                double vy = 0;

                level.addParticle(AdvancedVsParticleType.YELLOW_ROUND.get(), px, py, pz, vx, vy, vz);
            }
        }else if(thruster!=0){
            for (int i = 0; i < Math.ceil((double) (thruster) /20); i++) {
                double px = getBlockPos().getX() + (random(0.6)+0.2)+2*torque.x;
                double py = getBlockPos().getY() + random(0.6)+0.2;
                double pz = getBlockPos().getZ() + (random(1) +2*torque.z);

                double vx = torque.x*(1+random(1));
                double vz = torque.z*(1+random(1));
                double vy = 0;

                level.addParticle(AdvancedVsParticleType.WHITE_ROUND.get(), px, py, pz, vx, vy, vz);
            }
        }
        if (level.isClientSide()) return;
        if (thruster>0&&100>thruster){
            internalTank.drain((int) (thruster*0.8),IFluidHandler.FluidAction.EXECUTE);
            ServerShip ship = (ServerShip) VSGameUtilsKt.getShipObjectManagingPos(level, getBlockPos());
            if (ship != null) {
                //Create thruster data
                ThrusterData data = new ThrusterData();
                data.setDirection(VectorConversionsMCKt.toJOMLD(getBlockState().getValue(thrusterblock.FACING).getOpposite().getNormal()));
                data.setThrust(1000*thruster*(float)Config.generator_thruster_force);
                data.setship(ship);
                data.setPos(getBlockPos());
                data.setmaxspeed((int) (thruster*Config.generator_thruster_speed/15));
                //Create and add applier
                Executiveforce.Thrusterput(data);
                ForceInducedShip.getOrCreate(ship);

            }
        }
        if (100<thruster){
            internalTank.drain((int) (thruster*1.5),IFluidHandler.FluidAction.EXECUTE);
            ServerShip ship = (ServerShip) VSGameUtilsKt.getShipObjectManagingPos(level, getBlockPos());
            if (ship != null) {
                //Create thruster data
                ThrusterData data = new ThrusterData();
                data.setDirection(VectorConversionsMCKt.toJOMLD(getBlockState().getValue(thrusterblock.FACING).getOpposite().getNormal()));
                data.setThrust(2000*thruster*(float)Config.generator_thruster_force);
                data.setship(ship);
                data.setPos(getBlockPos());
                data.setmaxspeed((int) (2*thruster*Config.generator_thruster_speed/30));
                //Create and add applier
                Executiveforce.Thrusterput(data);
                ForceInducedShip.getOrCreate(ship);

            }
        }
        if (thruster==0){
            ServerShip ship = (ServerShip) VSGameUtilsKt.getShipObjectManagingPos(level, getBlockPos());
            if (ship != null) {
                ThrusterData data = new ThrusterData();
                data.setship(ship);
                data.setPos(getBlockPos());
                Executiveforce.Thrusterremove(data);
            }
        }
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("thruster", thruster);
        if (internalTank != null) {
            compound.put("Stomach", internalTank.writeToNBT(registries, new CompoundTag()));
        }
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        thruster= compound.getInt("thruster");
        if (internalTank != null) {
            internalTank.readFromNBT(registries, compound.getCompound("Stomach"));
        }
    }
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, this::deployAnimController));
        /*controllers.add(new AnimationController<>(this, "shoot_controller", state -> PlayState.STOP)
                .triggerableAnim("shoot", DEPLOY_ANIM));*/
    }
    private double random(double max) {
        return Math.random()*max;
    }
    protected <E extends turbojetengineblockentity> PlayState deployAnimController(final AnimationState<E> state) {
        if (thruster > 100) {
            if (inputside == Direction.UP)
                return state.setAndContinue(OPEN_UP);
            if (inputside == Direction.DOWN)
                return state.setAndContinue(OPEN_DOWN);
            if (inputside == getBlockState().getValue(FACING).getClockWise())
                return state.setAndContinue(OPEN_EAST);
            if (inputside == getBlockState().getValue(FACING).getCounterClockWise())
                return state.setAndContinue(OPEN_WEST);
        } else{
            //if (inputside==getBlockState().getValue(FACING).getClockWise())
            if (inputside == Direction.UP)
                return state.setAndContinue(CLOSE_UP);
            if (inputside == Direction.DOWN)
                return state.setAndContinue(CLOSE_DOWN);
            if (inputside == getBlockState().getValue(FACING).getClockWise())
                return state.setAndContinue(CLOSE_EAST);
            if (inputside == getBlockState().getValue(FACING).getCounterClockWise())
                return state.setAndContinue(CLOSE_WEST);
        }

        return null;
    }
    public void inputside(Direction direction) {
        inputside=direction;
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
    @Override
    public void remove(){
        if (!level.isClientSide()) {
            ServerShip ship = (ServerShip) VSGameUtilsKt.getShipObjectManagingPos(level, getBlockPos());
            if (ship != null) {
                ThrusterData data = new ThrusterData();
                data.setship(ship);
                data.setPos(getBlockPos());
                Executiveforce.Thrusterremove(data);
            }
        }
        thruster=0;
    }
    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
