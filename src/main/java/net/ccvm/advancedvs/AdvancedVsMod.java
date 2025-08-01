package net.ccvm.advancedvs;

import com.mojang.logging.LogUtils;
import com.simibubi.create.foundation.data.CreateRegistrate;
import net.ccvm.advancedvs.block.turbojetengine.turbojetengineblockentity;
import net.ccvm.advancedvs.particle.turbojetengineParticleProvider;
import net.ccvm.advancedvs.thruster.powerthrusterblockentity;
import net.ccvm.advancedvs.thruster.thrusterblockentity;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import org.slf4j.Logger;

@Mod(AdvancedVsMod.MODID)
public class AdvancedVsMod {
    public static final String MODID = "advanced_vs";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final CreateRegistrate REGISTRATE = CreateRegistrate.create(MODID)
            .defaultCreativeTab((ResourceKey<CreativeModeTab>) null);

    public AdvancedVsMod(IEventBus modEventBus)
    {
        REGISTRATE.registerEventListeners(modEventBus);

        modEventBus.addListener(this::commonSetup);
        REGISTRATE.setCreativeTab(AdvancedVsModCreativeTab.TAB);
        AdvancedVsModContents.init();
        AdvancedVsModCreativeTab.init(modEventBus);
        modEventBus.addListener(thrusterblockentity::onRegisterCapabilities);
        modEventBus.addListener(turbojetengineblockentity::onRegisterCapabilities);
        modEventBus.addListener(powerthrusterblockentity::registerCapabilities);
        AdvancedVsParticleType.register(modEventBus);
    }

    private void commonSetup(final FMLCommonSetupEvent event)
    {
        ModLoadingContext.get().getActiveContainer().registerConfig(ModConfig.Type.SERVER, Config.SPEC_S);
    }
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event)
    {
    }


    @EventBusSubscriber(modid = MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents
    {
        @SubscribeEvent
        public static void onRegisterParticleProviders(RegisterParticleProvidersEvent event) {
            event.registerSpriteSet(AdvancedVsParticleType.YELLOW_ROUND.get(), turbojetengineParticleProvider.yellow::new);
            event.registerSpriteSet(AdvancedVsParticleType.WHITE_ROUND.get(), turbojetengineParticleProvider.white::new);
        }
        @SubscribeEvent
        public static void registerRenderers(final EntityRenderersEvent.RegisterRenderers event) {
            AdvancedVsModClient.registerRenderers(event::registerEntityRenderer, event::registerBlockEntityRenderer);
        }
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event)
        {
            ModLoadingContext.get().registerExtensionPoint(IConfigScreenFactory.class, () -> ConfigurationScreen::new);
        }
    }

    public static ResourceLocation resourceLocation(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
