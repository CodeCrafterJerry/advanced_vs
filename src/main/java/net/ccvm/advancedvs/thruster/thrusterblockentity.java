package net.ccvm.advancedvs.thruster;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.fluid.SmartFluidTank;
import net.ccvm.advancedvs.AdvancedVsModContents;
import net.ccvm.advancedvs.Config;
import net.createmod.catnip.lang.LangBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import com.simibubi.create.foundation.utility.CreateLang;

import java.util.List;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.valkyrienskies.core.api.VsBeta;
import org.valkyrienskies.core.api.ships.PhysShip;
import org.valkyrienskies.core.api.ships.ServerShip;
import org.valkyrienskies.core.api.util.PhysTickOnly;
import org.valkyrienskies.core.api.world.PhysLevel;
import org.valkyrienskies.core.api.world.properties.DimensionIdKt;
import org.valkyrienskies.mod.api.BlockEntityPhysicsListener;
import org.valkyrienskies.mod.common.VSGameUtilsKt;

import static net.ccvm.advancedvs.ship.Thruster.applyforce;

@PhysTickOnly
public class thrusterblockentity extends KineticBlockEntity implements IHaveGoggleInformation , BlockEntityPhysicsListener {
    private final SmartFluidTank internalTank = new SmartFluidTank(200, this::onTankChanged);
    public final IFluidHandler handler;  // ⚠️ 注意：是 public 字段，以便能力注册访问
    private boolean isThrust = false;
    private int currentTick = 0;
    private int speed = 1;
    private int maxSpeed=0;
    private int thrust=0;
    private DimensionIdKt dimension;
    public static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                AdvancedVsModContents.THRUSTER_BLOCK_ENTITY.get(),
                (be, side) -> {
                    // 允许从 block 状态的 BACK（相反）方向输入流体
                    Direction allowed = be.getBlockState()
                            .getValue(thrusterblock.FACING)
                            .getOpposite();

                    if (side == allowed){
                        return be.handler;
                    }
                    //return be.handler;
                    return null;
                }
        );
    }


    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        if (internalTank != null) {
            internalTank.readFromNBT(registries, compound.getCompound("Stomach"));
        }
    }


    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        if (internalTank != null) {
            compound.put("Stomach", internalTank.writeToNBT(registries, new CompoundTag()));
        }
    }


    // 正确的构造器
    public thrusterblockentity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(AdvancedVsModContents.THRUSTER_BLOCK_ENTITY.get(), pos, state);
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

        // 你的初始化代码
    }
    private void onTankChanged(FluidStack newFluid) {
        setChanged();
        sendData();   // ➕ 加上这句：服务端向客户端同步状态
    }
    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        // 创建一个 SmartFluidHandlerBehaviour 实例，用于管理流体输入
        // 将流体槽添加到方块实体的行为中
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel serverLevel)) return;
        currentTick++;

        if (getMaxInputSignal()>0&&getinternalTank().getFluidAmount()>10&&isThrust==false&currentTick % (1 * 2) == 0||getinternalTank().getFluidAmount()==10){
            isThrust=true;
            ServerShip ship = (ServerShip) VSGameUtilsKt.getShipManagingPos(level, getBlockPos());
            if (ship != null) {
                maxSpeed=(int) (getMaxInputSignal()*Config.generator_thruster_speed/14);
                thrust= (int) (-5000*level.getBestNeighborSignal(getBlockPos())*(float)Config.generator_thruster_force);
                internalTank.drain(10,IFluidHandler.FluidAction.EXECUTE);
                speed = getMaxInputSignal()*3;

            }
        } else {
            ServerShip ship = (ServerShip) VSGameUtilsKt.getShipManagingPos(level, getBlockPos());
            if (ship != null) {
                maxSpeed=0;
                thrust = 0;
                speed =1;
            }
            isThrust = false;

        }


        // 在北面收到信号时做特定处理：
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
        containedFluidTooltip(tooltip, isPlayerSneaking, getinternalTank());
        return true;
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
    public int getMaxspeed(){
        return this.speed;
    };

    @Override
    public @NotNull String getDimension() {
        return dimension.toString();
    }

    @VsBeta
    @Override
    public void physTick(@Nullable PhysShip physShip, @NotNull PhysLevel physLevel) {
        applyforce(physShip,maxSpeed,thrust,getBlockPos(),getBlockState());
    }

    @Override
    public void setDimension(@NotNull String s) {

    }
}