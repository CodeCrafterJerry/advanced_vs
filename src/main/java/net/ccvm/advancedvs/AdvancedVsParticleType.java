package net.ccvm.advancedvs;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class AdvancedVsParticleType {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(Registries.PARTICLE_TYPE, AdvancedVsMod.MODID);
    public static final Supplier<SimpleParticleType> YELLOW_ROUND = register("yellow_round", () -> new SimpleParticleType(false));
    public static final Supplier<SimpleParticleType> WHITE_ROUND = register("white_round", () -> new SimpleParticleType(false));

    public static <T extends ParticleType<?>> DeferredHolder<ParticleType<?>, T> register(String name, Supplier<T> particleType){
        return PARTICLE_TYPES.register(name, particleType);

    }
    // 别忘了注册到总线
    public static void register(IEventBus eventBus){
        PARTICLE_TYPES.register(eventBus);
    }
}
