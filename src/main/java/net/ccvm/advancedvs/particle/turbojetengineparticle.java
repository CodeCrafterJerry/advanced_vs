package net.ccvm.advancedvs.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import org.joml.Vector3d;
import org.joml.Vector4i;

public class turbojetengineparticle extends TextureSheetParticle {
    // 除了父类要求的参数,这里我们还增加了几个参数,例如速度，颜色，大小等
    // 方便我们自定义我们自己的粒子效果,
    // 我们使用vector4i表示颜色
    private final SpriteSet sprites;
    protected turbojetengineparticle(ClientLevel level, double x, double y, double z,
                              double vx, double vy, double vz,Vector4i color, SpriteSet sprites) {
        super(level, x, y, z);
        this.sprites = sprites;
        this.xd = vx; this.yd = vy; this.zd = vz;
        this.gravity = 0;
        this.lifetime = 4;
        this.quadSize = 0.25f;
        this.setColor(color.x/255F, color.y/255F, color.z/255F);
        this.setAlpha(color.w/255F); // opengl中的颜色标准值是0-1,所以这里标准化
        this.setSpriteFromAge(sprites);
    }
    @Override
    public void tick() {
        super.tick();
        this.alpha = 1.0f - (float) age / lifetime;
    }

    // 这里指明渲染是半透明
    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
