package net.ccvm.advancedvs.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import org.joml.Vector4i;

import javax.annotation.Nullable;

public class turbojetengineParticleProvider{
    public static class yellow implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        // 构造方法
        // 传入对应的图片
        public yellow(SpriteSet sprites) {
            this.sprites = sprites;
        }
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel world,
                                       double x, double y, double z,
                                       double vx, double vy, double vz) {
            return new turbojetengineparticle(world, x, y, z, vx, vy, vz,new Vector4i(255, 188, 0,127),sprites);
        }
    }
    public static class white implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        // 构造方法
        // 传入对应的图片
        public white(SpriteSet sprites) {
            this.sprites = sprites;
        }
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel world,
                                       double x, double y, double z,
                                       double vx, double vy, double vz) {
            return new turbojetengineparticle(world, x, y, z, vx, vy, vz,new Vector4i(255, 255, 255,185),sprites);
        }
    }
}
