package it.argo.mc.particle;

import net.minecraft.client.particle.*;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.SimpleParticleType;

/**
 * A glowing green particle that drifts upward from a Fluorite block
 * and fades out smoothly over its lifetime.
 */
public class FluoriteGlowParticle extends BillboardParticle {

    protected FluoriteGlowParticle(ClientWorld world, double x, double y, double z,
                                   double vx, double vy, double vz,
                                   SpriteProvider spriteProvider) {
        super(world, x, y, z, vx, vy, vz, spriteProvider.getSprite(0, 1));

        // Lifetime: 30–50 ticks (~1.5–2.5 seconds)
        this.maxAge = 30 + this.random.nextInt(20);

        // Small scale
        this.scale = 0.04f + this.random.nextFloat() * 0.03f;

        // Gentle upward drift with slight horizontal wobble
        this.velocityX = (this.random.nextDouble() - 0.5) * 0.002;
        this.velocityY = 0.012 + this.random.nextDouble() * 0.013;
        this.velocityZ = (this.random.nextDouble() - 0.5) * 0.002;

        // Green tint
        this.red = 0.2f;
        this.green = 1.0f;
        this.blue = 0.4f;
        this.alpha = 1.0f;

        // No collision, no gravity
        this.collidesWithWorld = false;
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;

        if (this.age++ >= this.maxAge) {
            this.markDead();
            return;
        }

        // Fade out: stay opaque for first 30%, then fade to 0
        float lifeProgress = (float) this.age / (float) this.maxAge;
        if (lifeProgress > 0.3f) {
            this.setAlpha(1.0f - ((lifeProgress - 0.3f) / 0.7f));
        }

        // Move
        this.x += this.velocityX;
        this.y += this.velocityY;
        this.z += this.velocityZ;

        // Slow horizontal drift over time
        this.velocityX *= 0.96;
        this.velocityZ *= 0.96;
    }

    @Override
    protected BillboardParticle.RenderType getRenderType() {
        return BillboardParticle.RenderType.PARTICLE_ATLAS_TRANSLUCENT;
    }

    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final SpriteProvider spriteProvider;

        public Factory(SpriteProvider spriteProvider) {
            this.spriteProvider = spriteProvider;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientWorld world,
                               double x, double y, double z,
                               double vx, double vy, double vz,
                               net.minecraft.util.math.random.Random random) {
            return new FluoriteGlowParticle(world, x, y, z, vx, vy, vz, spriteProvider);
        }
    }
}
