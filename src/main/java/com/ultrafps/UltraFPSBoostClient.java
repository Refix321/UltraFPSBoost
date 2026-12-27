package com.ultrafps;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.particle.ParticlesMode;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class UltraFPSBoostClient implements ClientModInitializer {
    private boolean applied = false;
    private int tickCounter = 0;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "UltraFPSBoost-Scheduler");
        t.setDaemon(true);
        return t;
    });

    @Override
    public void onInitializeClient() {
        scheduler.scheduleAtFixedRate(() -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client == null) {
                return;
            }
            client.execute(() -> {
                if (!applied && client.options != null) {
                    applyUltraLowSettings(client);
                    applied = true;
                }

                tickCounter += 20;
                if (tickCounter >= 6000) {
                    tickCounter = 0;
                    if (client.options != null) {
                        applyUltraLowSettings(client);
                        long freeMem = Runtime.getRuntime().freeMemory();
                        long totalMem = Runtime.getRuntime().totalMemory();
                        if ((double) freeMem / totalMem < 0.20) {
                            System.gc();
                        }
                    }
                }
            });
        }, 1, 1, TimeUnit.SECONDS);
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
