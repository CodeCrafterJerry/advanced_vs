package net.ccvm.advancedvs.block.turbojetengine;

import net.ccvm.advancedvs.AdvancedVsMod;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class turbojetenginemodel extends GeoModel<turbojetengineblockentity> {
    private final ResourceLocation model = ResourceLocation.fromNamespaceAndPath(AdvancedVsMod.MODID, "geo/block/turbojet_engine.geo.json");
    private final ResourceLocation animations = ResourceLocation.fromNamespaceAndPath(AdvancedVsMod.MODID, "animations/block/turbojet_engine.animation.json");
    private final ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(AdvancedVsMod.MODID, "textures/block/turbojet_engine.png");
    @Override
    public ResourceLocation getModelResource(turbojetengineblockentity be) {
        return model;
    }

    @Override
    public ResourceLocation getTextureResource(turbojetengineblockentity be) {
        return texture;
    }

    @Override
    public ResourceLocation getAnimationResource(turbojetengineblockentity be) {
        return animations;
    }
}
