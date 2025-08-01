package net.ccvm.advancedvs;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.ccvm.advancedvs.block.turbojetengine.turbojetenginerenerder;

import java.util.function.BiConsumer;

@Mod(value = AdvancedVsMod.MODID, dist = Dist.CLIENT)
public class AdvancedVsModClient {
    public static void registerRenderers(BiConsumer<EntityType<? extends Entity>, EntityRendererProvider> entityRenderers,
                                         BiConsumer<BlockEntityType<? extends BlockEntity>, BlockEntityRendererProvider> blockEntityRenderers) {
        blockEntityRenderers.accept(AdvancedVsModContents.TURBOJET_ENGINE_BLOCK_ENTITY.get(), context -> new turbojetenginerenerder());
    }
    public AdvancedVsModClient(IEventBus modEventBus) {
        Advancedmodel.init();
        modEventBus.addListener(AdvancedVsModClient::init);
    }


    public static void init(final FMLClientSetupEvent event) {
    }
}
