package net.ccvm.advancedvs;

import com.simibubi.create.api.stress.BlockStressValues;
import com.tterrag.registrate.Registrate;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.tterrag.registrate.util.entry.BlockEntry;
import net.ccvm.advancedvs.block.Physicalbearings.phybearingrenerder;
import net.ccvm.advancedvs.block.Physicalbearings.phybearingsblock;
import net.ccvm.advancedvs.block.Physicalbearings.phybearingsblockentity;
import net.ccvm.advancedvs.block.flapbearing.flapbearingblock;
import net.ccvm.advancedvs.block.flapbearing.flapbearingblockentity;
import net.ccvm.advancedvs.block.propellerbearing.propellerbearingblock;
import net.ccvm.advancedvs.block.propellerbearing.propellerbearingblockentity;
import net.ccvm.advancedvs.block.torsion_spring.torsion_spring_block;
import net.ccvm.advancedvs.block.torsion_spring.torsion_spring_block_entity;
import net.ccvm.advancedvs.block.turbojetengine.turbojetengineblock;
import net.ccvm.advancedvs.block.turbojetengine.turbojetengineblockentity;
import net.ccvm.advancedvs.block.wheel.simplewheelblock;
import net.ccvm.advancedvs.block.wheel.simplewheelblockentity;
import net.ccvm.advancedvs.thruster.powerthrusterblock;
import net.ccvm.advancedvs.thruster.powerthrusterblockentity;
import net.ccvm.advancedvs.thruster.thrusterblock;
import net.ccvm.advancedvs.thruster.thrusterblockentity;
import net.ccvm.advancedvs.thruster.thrusterblockrenerder;
import net.ccvm.advancedvs.block.rotator.rotatorblock;
import net.ccvm.advancedvs.block.rotator.rotatorblockentity;
import net.ccvm.advancedvs.block.rotator.rotatorblockrenerder;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.ccvm.advancedvs.block.torsion_spring.torsion_spring_block_renerder;
import com.simibubi.create.content.contraptions.bearing.BearingRenderer;
import net.ccvm.advancedvs.block.flapbearing.flapbearingrenerder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static net.ccvm.advancedvs.AdvancedVsMod.MODID;
import static net.ccvm.advancedvs.AdvancedVsMod.REGISTRATE;

public class AdvancedVsModContents {
    //Thruster
    public static final BlockEntry<thrusterblock> THRUSTER_BLOCK = REGISTRATE.block("thruster", thrusterblock::new)
            .properties(p -> p.mapColor(MapColor.METAL))
            
            .properties(p -> p.sound(SoundType.METAL))
            .properties(p -> p.strength(0.5f, 0.5f))
            .properties(p -> p.noOcclusion())
            .simpleItem()
            .register();
    //powerthruster
    public static final BlockEntry<powerthrusterblock> POWER_THRUSTER_BLOCK = REGISTRATE.block("power_thruster", powerthrusterblock::new)
            .properties(p -> p.mapColor(MapColor.METAL))
            
            .properties(p -> p.sound(SoundType.METAL))
            .properties(p -> p.strength(0.5f, 0.5f))
            .properties(p -> p.noOcclusion())
            .simpleItem()
            .register();

    public static final BlockEntityEntry<thrusterblockentity> THRUSTER_BLOCK_ENTITY = REGISTRATE.blockEntity("thruster_block", thrusterblockentity::new)
            .validBlocks(THRUSTER_BLOCK)
            .renderer(() -> thrusterblockrenerder::new)
            .register();
    public static final BlockEntityEntry<powerthrusterblockentity> POWER_THRUSTER_BLOCK_ENTITY = REGISTRATE.blockEntity("power_thruster_block", powerthrusterblockentity::new)
            .validBlocks(POWER_THRUSTER_BLOCK)
            .register();
    //wheel
    public static final BlockEntry<simplewheelblock> SIMPLE_WHEEL_BLOCK = REGISTRATE.block("simple_wheel", simplewheelblock::new)
            .properties(p -> p.mapColor(MapColor.METAL))
            
            .properties(p -> p.sound(SoundType.METAL))
            .properties(p -> p.strength(0.5f, 0.5f))
            .properties(p -> p.noOcclusion())
            .simpleItem()
            .register();
    public static final BlockEntityEntry<simplewheelblockentity> SIMPLE_WHEEL_BLOCK_ENTITY = REGISTRATE.blockEntity("simple_wheel_block", simplewheelblockentity::new)
            .validBlocks(SIMPLE_WHEEL_BLOCK)
            .register();

    public static final BlockEntry<phybearingsblock> PHY_BEARING_BLOCK = REGISTRATE.block("phy_bearings", phybearingsblock::new)
            .properties(p -> p.mapColor(MapColor.METAL))
            
            .properties(p -> p.sound(SoundType.METAL))
            .properties(p -> p.strength(0.5f, 0.5f))
            .properties(p -> p.noOcclusion())
            .onRegister((block) -> BlockStressValues.IMPACTS.register(block, () -> 2D))
            .simpleItem()
            .register();
    public static final BlockEntityEntry<phybearingsblockentity> PHY_BEARING_BLOCK_ENTITY = REGISTRATE.blockEntity("phy_bearings", phybearingsblockentity::new)
            //.visual(() -> phybearingsVisual::new, true)
            .validBlocks(PHY_BEARING_BLOCK)
            .renderer(() -> phybearingrenerder::new)
            .register();
    public static final BlockEntry<rotatorblock> ROTATOR_BLOCK = REGISTRATE.block("rotator", rotatorblock::new)
            .properties(p -> p.mapColor(MapColor.METAL))
            
            .properties(p -> p.sound(SoundType.METAL))
            .properties(p -> p.strength(0.5f, 0.5f))
            .properties(p -> p.noOcclusion())
            .onRegister((block) -> BlockStressValues.IMPACTS.register(block, () -> 20D))
            .simpleItem()
            .register();
    public static final BlockEntityEntry<rotatorblockentity> ROTATOR_BLOCK_ENTITY = REGISTRATE.blockEntity("rotator", rotatorblockentity::new)
            //.visual(() -> phybearingsVisual::new, true)
            .validBlocks(ROTATOR_BLOCK)
            .renderer(() -> rotatorblockrenerder::new)
            .register();
    public static final BlockEntry<torsion_spring_block> TORSION_SPRING_BLOCK = REGISTRATE.block("torsion_spring", torsion_spring_block::new)
            .properties(p -> p.mapColor(MapColor.METAL))
            .properties(p -> p.sound(SoundType.METAL))
            .properties(p -> p.strength(0.5f, 0.5f))
            .properties(p -> p.noOcclusion())
            .simpleItem()
            .register();
    public static final BlockEntityEntry<torsion_spring_block_entity> TORSION_SPRING_BLOCK_ENTITY = REGISTRATE.blockEntity("torsion_spring", torsion_spring_block_entity::new)
            .validBlocks(TORSION_SPRING_BLOCK)
            .renderer(() -> torsion_spring_block_renerder::new)
            .register();
    public static final BlockEntry<propellerbearingblock> PROPELLER_BEARING_BLOCK = REGISTRATE.block("propeller_bearing", propellerbearingblock::new)
            .properties(p -> p.mapColor(MapColor.METAL))
            
            .properties(p -> p.sound(SoundType.METAL))
            .properties(p -> p.strength(0.5f, 0.5f))
            .properties(p -> p.noOcclusion())
            .simpleItem()
            .register();
    public static final BlockEntityEntry<propellerbearingblockentity> PROPELLER_BEARING_BLOCK_ENTITY = REGISTRATE.blockEntity("propeller_bearing", propellerbearingblockentity::new)
            .validBlocks(PROPELLER_BEARING_BLOCK)
            .renderer(() -> BearingRenderer::new)
            .register();
    public static final BlockEntry<flapbearingblock> FLAP_BEARING_BLOCK = REGISTRATE.block("flap_bearing", flapbearingblock::new)
            .properties(p -> p.mapColor(MapColor.METAL))
            
            .properties(p -> p.sound(SoundType.METAL))
            .properties(p -> p.strength(0.5f, 0.5f))
            .properties(p -> p.noOcclusion())
            .onRegister((block) -> BlockStressValues.IMPACTS.register(block, () -> 2D))
            .simpleItem()
            .register();
    public static final BlockEntityEntry<flapbearingblockentity> FLAP_BEARING_BLOCK_ENTITY = REGISTRATE.blockEntity("flap_bearing", flapbearingblockentity::new)
            .validBlocks(FLAP_BEARING_BLOCK)
            .renderer(() -> flapbearingrenerder::new)
            .register();
    public static final BlockEntry<turbojetengineblock> TURBOJET_ENGINE_BLOCK = REGISTRATE.block("turbojet_engine", turbojetengineblock::new)
            .properties(p -> p.mapColor(MapColor.METAL))
            
            .properties(p -> p.sound(SoundType.METAL))
            .properties(p -> p.strength(0.5f, 0.5f))
            .properties(p -> p.noOcclusion())
            .onRegister((block) -> BlockStressValues.IMPACTS.register(block, () -> 2D))
            .simpleItem()
            .register();
    public static final BlockEntityEntry<turbojetengineblockentity> TURBOJET_ENGINE_BLOCK_ENTITY = REGISTRATE.blockEntity("turbojet_engine", turbojetengineblockentity::new)
            .validBlocks(TURBOJET_ENGINE_BLOCK)
            .register();
    public static void init(){}
}
