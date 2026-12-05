package com.secret.rustmod;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHandSide;

/** Third-person weapon (other players, F5, inventory preview). */
public class LayerGun implements LayerRenderer<AbstractClientPlayer> {
    private final ModelPlayer model;

    public LayerGun(RenderPlayer renderer) {
        this.model = renderer.getMainModel();
    }

    @Override
    public void doRenderLayer(AbstractClientPlayer e, float limbSwing, float limbSwingAmount, float partialTicks,
                              float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        ItemStack s = e.getHeldItemMainhand();
        if (!(s.getItem() instanceof ItemGun)) return;
        GunType t = ((ItemGun) s.getItem()).type;

        GlStateManager.pushMatrix();
        if (e.isSneaking()) GlStateManager.translate(0.0F, 0.2F, 0.0F);
        model.postRenderArm(0.0625F, EnumHandSide.RIGHT);
        GlStateManager.translate(0.0F, 0.58F, -0.02F);       // palm position below the shoulder pivot
        GlStateManager.rotate(90.0F, 0.0F, 1.0F, 0.0F);       // gun +x -> forward
        GlStateManager.rotate(180.0F, 1.0F, 0.0F, 0.0F);      // gun +y -> up (model space is flipped)
        GlStateManager.enableRescaleNormal();
        GunRenderer.bindAtlas();
        GunRenderer.model(t).render();
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
    }

    @Override
    public boolean shouldCombineTextures() {
        return false;
    }
}
