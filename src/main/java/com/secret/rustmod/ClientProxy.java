package com.secret.rustmod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderPlayer;

public class ClientProxy extends CommonProxy {
    @Override
    public void preInit() {
        ClientHandler.init();
    }

    @Override
    public void init() {
        // third-person gun model for every player renderer (default + slim arms)
        for (RenderPlayer r : Minecraft.getMinecraft().getRenderManager().getSkinMap().values()) {
            r.addLayer(new LayerGun(r));
        }
    }

    @Override
    public void handleFx(PacketShotFx msg) {
        ClientFx.handle(msg);
    }
}
