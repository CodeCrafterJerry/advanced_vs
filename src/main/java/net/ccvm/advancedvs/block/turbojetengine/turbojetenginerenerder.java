package net.ccvm.advancedvs.block.turbojetengine;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class turbojetenginerenerder extends GeoBlockRenderer<turbojetengineblockentity> {
    public turbojetenginerenerder() {
        super(new turbojetenginemodel());
    }
}
