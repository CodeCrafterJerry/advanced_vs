package net.ccvm.advancedvs.thruster;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;
import net.ccvm.advancedvs.AdvancedVsMod;
import net.ccvm.advancedvs.AdvancedVsModContents;
import net.ccvm.advancedvs.Config;
import net.ccvm.advancedvs.energy.IEnergyProvider;
import net.ccvm.advancedvs.energy.InternalEnergyStorage;
import net.ccvm.advancedvs.ship.Executiveforce;
import net.ccvm.advancedvs.ship.ForceInducedShip;
import net.ccvm.advancedvs.ship.ThrusterData;
import net.createmod.catnip.lang.LangBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;
import org.valkyrienskies.core.api.ships.ServerShip;
import org.valkyrienskies.mod.common.VSGameUtilsKt;
import org.valkyrienskies.mod.common.util.VectorConversionsMCKt;

import javax.annotation.Nullable;
import java.util.List;

public class powerthrusterblockentity extends SmartBlockEntity implements IHaveGoggleInformation, IEnergyProvider {
    protected final InternalEnergyStorage energy;
    private boolean isThrust = false;
    private int currentTick = 0;
    private int speed = 1;
    public powerthrusterblockentity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(AdvancedVsModContents.POWER_THRUSTER_BLOCK_ENTITY.get(), pos, state);
        energy = new InternalEnergyStorage(10, 10, 0);
        // 初始化能量存储容器，设置最大存储容量、最大输入速率、最大输出速率
    }


    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                AdvancedVsModContents.POWER_THRUSTER_BLOCK_ENTITY.get(),
                (be, side) -> {
                    // 允许从 block 状态的 BACK（相反）方向输入流体
                    Direction allowed = be.getBlockState()
                            .getValue(powerthrusterblock.FACING)
                            .getOpposite();

                    if (side == allowed){
                        return be.energy;
                    }
                    //return be.handler;
                    return null;}
        );
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {

    }

    public boolean isEnergyInput(Direction side) {
        return false;
    }

    public boolean isEnergyOutput(Direction side) {
        return true; //side != getBlockState().getValue(AlternatorBlock.FACING);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.read(tag);
    }

    @Override
    public void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries,clientPacket);
        energy.write(tag);
    }

    private boolean firstTickState = true;
    @Override
    public void tick() {
        sendData();
        super.tick();
        if (!(level instanceof ServerLevel serverLevel)) return;
        currentTick++;

        if (getMaxInputSignal()>0&&energy.getEnergyStored()>5&&isThrust==false&currentTick % (1 * 2) == 0||energy.getEnergyStored()==10){
            isThrust=true;
            ServerShip ship = (ServerShip) VSGameUtilsKt.getShipObjectManagingPos(level, getBlockPos());
            if (ship != null) {
                //Create thruster data
                ThrusterData data = new ThrusterData();
                data.setDirection(VectorConversionsMCKt.toJOMLD(getBlockState().getValue(powerthrusterblock.FACING).getNormal()));
                data.setThrust(-500*level.getBestNeighborSignal(getBlockPos())*(float) Config.generator_thruster_force);
                data.setship(ship);
                data.setPos(getBlockPos());
                data.setmaxspeed((int) (getMaxInputSignal()*Config.generator_thruster_speed/14));
                energy.setEnergy(energy.getEnergyStored()-5);
                //Create and add applier
                Executiveforce.Thrusterput(data);
                ForceInducedShip.getOrCreate(ship);
                speed = getMaxInputSignal()*3;

            }
        } else {
            ServerShip ship = (ServerShip) VSGameUtilsKt.getShipObjectManagingPos(level, getBlockPos());
            if (ship != null) {
                ThrusterData data = new ThrusterData();
                data.setDirection(VectorConversionsMCKt.toJOMLD(getBlockState().getValue(powerthrusterblock.FACING).getNormal()));
                data.setPos(getBlockPos());
                data.setship(ship);
                Executiveforce.Thrusterremove(data);
                speed =1;
            }
            isThrust = false;

        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        CreateLang.builder()
                .add(CreateLang.number(energy.getEnergyStored())
                        .add(CreateLang.text("FE"))
                        .style(ChatFormatting.GOLD))
                .text(ChatFormatting.GRAY, " / ")
                .add(CreateLang.number(energy.getMaxEnergyStored())
                        .add(CreateLang.text("FE"))
                        .style(ChatFormatting.DARK_GRAY))
                .forGoggles(tooltip, 1);
        return true;
    }
    @Override
    public IEnergyStorage getEnergyStorage(@Nullable Direction direction) {
        return energy;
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
}
