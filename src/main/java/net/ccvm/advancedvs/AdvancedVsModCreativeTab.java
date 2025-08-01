package net.ccvm.advancedvs;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class AdvancedVsModCreativeTab {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AdvancedVsMod.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = CREATIVE_MODE_TABS.register("advanced_vs_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.AdvancedVS"))
            .icon(AdvancedVsModContents.THRUSTER_BLOCK::asStack)
            .displayItems((parameters, output) -> {
                // 在同一个 displayItems 中添加所有物品
                output.accept(AdvancedVsModContents.PHY_BEARING_BLOCK);
                output.accept(AdvancedVsModContents.THRUSTER_BLOCK);
                output.accept(AdvancedVsModContents.POWER_THRUSTER_BLOCK);
                output.accept(AdvancedVsModContents.SIMPLE_WHEEL_BLOCK);
                output.accept(AdvancedVsModContents.ROTATOR_BLOCK);
                output.accept(AdvancedVsModContents.TORSION_SPRING_BLOCK);
                output.accept(AdvancedVsModContents.PROPELLER_BEARING_BLOCK);
                output.accept(AdvancedVsModContents.FLAP_BEARING_BLOCK);
                output.accept(AdvancedVsModContents.TURBOJET_ENGINE_BLOCK);

            })
            .build());

    public static void init(IEventBus modEventBus) {
        CREATIVE_MODE_TABS.register(modEventBus);
    }

}
