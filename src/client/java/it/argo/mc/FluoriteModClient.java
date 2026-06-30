package it.argo.mc;

import it.argo.mc.block.FluoriteOreBlock;
import it.argo.mc.particle.FluoriteGlowParticle;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

public class FluoriteModClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // Register our custom fading glow particle factory
        ParticleFactoryRegistry.getInstance().register(
                FluoriteMod.FLUORITE_GLOW,
                FluoriteGlowParticle.Factory::new
        );

        // Emit glow particles from lit Fluorite blocks near the player
        ClientTickEvents.END_WORLD_TICK.register(world -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null) return;

            var random = world.getRandom();
            // Emit on ~1/3 of ticks for a gentle, non-spammy effect
            if (random.nextInt(3) != 0) return;

            BlockPos playerPos = client.player.getBlockPos();
            int radius = 12;
            BlockPos min = playerPos.add(-radius, -radius, -radius);
            BlockPos max = playerPos.add(radius, radius, radius);

            for (BlockPos pos : BlockPos.iterate(min, max)) {
                var state = world.getBlockState(pos);
                if (!(state.getBlock() instanceof FluoriteOreBlock)) continue;
                if (!state.get(FluoriteOreBlock.LIT)) continue;

                // Emit 1 particle per visible lit block, from the top face surface
                double x = pos.getX() + 0.1 + random.nextDouble() * 0.8;
                double y = pos.getY() + 1.0; // top face of block
                double z = pos.getZ() + 0.1 + random.nextDouble() * 0.8;

                world.addParticleClient(FluoriteMod.FLUORITE_GLOW, x, y, z, 0.0, 0.0, 0.0);
            }
        });
    }
}