package com.ultrafps;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.particle.ParticlesMode;

public class UltraFPSBoostClient implements ClientModInitializer {
    private boolean applied = false;
    private int tickCounter = 0;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!applied && client.options != null) {
                applyUltraLowSettings(client);
                applied = true;
            }

            tickCounter++;
            if (tickCounter >= 6000) {
                tickCounter = 0;
                long freeMem = Runtime.getRuntime().freeMemory();
                long totalMem = Runtime.getRuntime().totalMemory();
                if ((double) freeMem / totalMem < 0.20) {
                    System.gc();
                }
            }
        });
    }

    private void applyUltraLowSettings(MinecraftClient client) {
        client.options.getGraphicsMode().setValue(GraphicsMode.FAST);
        client.options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        client.options.getParticles().setValue(ParticlesMode.MINIMAL);
        client.options.getAo().setValue(false);
        client.options.getEntityShadows().setValue(false);
        client.options.getEnableVsync().setValue(false);
        client.options.getMaxFps().setValue(260);
        client.options.getMipmapLevels().setValue(0);
        client.options.write();
    }
}