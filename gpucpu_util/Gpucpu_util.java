package me.anchorhelper.gpucpu_util;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public class Gpucpu_util implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();
        Metrics.start();
        HudRenderCallback.EVENT.register((context, tickDelta) -> Hud.draw(context));
        Runtime.getRuntime().addShutdownHook(new Thread(GpuUtil::shutdown));
    }
}
