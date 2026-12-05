package com.secret.rustmod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

/**
 * Human arms for the first-person view: the real arm model with the player's own skin and sleeves,
 * slimmed to realistic proportions, plus finger boxes that wrap the grip, trigger and foregrip.
 * Everything is drawn in gun space (+x forward, +y up, +z right).
 */
final class HandsRenderer {
    private static final float ARM_LEN = 0.625f;     // shoulder to fingertip end of the vanilla arm model
    private static final float ARM_THIN = 0.32f;     // cross-section scale (vanilla arm is 25 cm wide)

    private HandsRenderer() {}

    static void draw(EntityPlayerSP p, GunView v, float[] lh, float boltB) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.getTextureManager().bindTexture(p.getLocationSkin());

        int tw = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
        int th = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
        float skinU = 45.5f / 64f;
        float skinV = 30.5f / ((th > 0 && th * 2 == tw) ? 32f : 64f);

        float[] r = v.rHand;
        float bx = boltB * -0.03f;

        // ---------------- right hand: grip + trigger finger + thumb
        float px = r[0], py = r[1], pz = r[2] + 0.056f;
        arm(p, true, px, py, pz, 0.55f, 0.30f, -0.45f);
        GlStateManager.disableLighting();
        finger(px + 0.022f, py + 0.010f, 0.019f, 0.016f, 0.020f, 0.078f, skinU, skinV);
        finger(px + 0.022f, py - 0.012f, 0.019f, 0.016f, 0.020f, 0.078f, skinU, skinV);
        finger(px + 0.020f, py - 0.034f, 0.015f, 0.015f, 0.019f, 0.070f, skinU, skinV);
        finger(r[0] - 0.012f, py + 0.032f, 0.020f, 0.016f, 0.014f, 0.080f, skinU, skinV);                // thumb over the back strap
        finger(v.trigger[0] - 0.004f, v.trigger[1] + 0.004f, 0.030f, 0.014f, 0.014f, 0.060f, skinU, skinV); // index on the trigger
        GlStateManager.enableLighting();

        // ---------------- left hand
        float[] l = lh;
        if (v.verticalForegrip) {
            float lx = l[0], ly = l[1], lz = l[2] - 0.05f;
            arm(p, false, lx, ly, lz, 0.45f, 0.10f, 0.55f);
            GlStateManager.disableLighting();
            finger(lx + 0.020f, ly + 0.024f, l[2] - 0.008f, 0.016f, 0.017f, 0.065f, skinU, skinV);
            finger(lx + 0.020f, ly + 0.006f, l[2] - 0.008f, 0.016f, 0.017f, 0.065f, skinU, skinV);
            finger(lx + 0.020f, ly - 0.012f, l[2] - 0.008f, 0.016f, 0.017f, 0.065f, skinU, skinV);
            finger(lx + 0.018f, ly - 0.030f, l[2] - 0.008f, 0.015f, 0.016f, 0.060f, skinU, skinV);
            finger(lx - 0.012f, ly + 0.032f, l[2] - 0.012f, 0.014f, 0.014f, 0.050f, skinU, skinV);
            GlStateManager.enableLighting();
        } else {
            float lx = l[0], ly = l[1] - 0.050f, lz = l[2];
            arm(p, false, lx, ly, lz, 0.55f, 0.35f, 0.40f);
            GlStateManager.disableLighting();
            for (int i = 0; i < 4; i++) {
                finger(lx - 0.030f + 0.020f * i, ly + 0.026f, l[2] + 0.026f, 0.017f, 0.050f, 0.014f, skinU, skinV);
            }
            finger(lx - 0.012f, ly + 0.034f, l[2] - 0.028f, 0.045f, 0.014f, 0.014f, skinU, skinV);
            GlStateManager.enableLighting();
        }
    }

    /** Draws one vanilla arm so that the end of its hand sits at (hx,hy,hz) and the forearm points along (dx,dy,dz). */
    private static void arm(EntityPlayerSP p, boolean right, float hx, float hy, float hz, float dx, float dy, float dz) {
        Minecraft mc = Minecraft.getMinecraft();
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        dx /= len; dy /= len; dz /= len;
        net.minecraft.client.renderer.entity.Render<?> renderObj = mc.getRenderManager().getEntityRenderObject(p);
        if (!(renderObj instanceof RenderPlayer)) return;
        RenderPlayer rp = (RenderPlayer) renderObj;

        GlStateManager.pushMatrix();
        GlStateManager.translate(hx - ARM_LEN * dx, hy - ARM_LEN * dy, hz - ARM_LEN * dz);
        float ang = (float) Math.toDegrees(Math.acos(MathHelper.clamp(dy, -1f, 1f)));
        float ax = dz, az = -dx;                                  // axis = (0,1,0) x d
        if (ax * ax + az * az > 1.0e-6f) GlStateManager.rotate(ang, ax, 0f, az);
        else if (dy < 0f) GlStateManager.rotate(180f, 1f, 0f, 0f);
        GlStateManager.scale(ARM_THIN, 1f, ARM_THIN);
        GlStateManager.translate(right ? 0.3125f : -0.3125f, -0.125f, 0f);   // undo the arm's shoulder pivot
        mc.getTextureManager().bindTexture(p.getLocationSkin());
        if (right) rp.renderRightArm(p); else rp.renderLeftArm(p);
        GlStateManager.popMatrix();
        mc.getTextureManager().bindTexture(p.getLocationSkin());
    }

    /** Skin-coloured box centred at (cx,cy,cz); every face samples one skin pixel. */
    private static void finger(float cx, float cy, float cz, float sx, float sy, float sz, float u, float v) {
        float x0 = cx - sx / 2, x1 = cx + sx / 2, y0 = cy - sy / 2, y1 = cy + sy / 2, z0 = cz - sz / 2, z1 = cz + sz / 2;
        Tessellator t = Tessellator.getInstance();
        BufferBuilder bb = t.getBuffer();
        bb.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        quad(bb, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, u, v);   // +z
        quad(bb, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, u, v);   // -z
        quad(bb, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, u, v);   // +x
        quad(bb, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, u, v);   // -x
        quad(bb, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, u, v);   // +y
        quad(bb, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, u, v);   // -y
        t.draw();
    }

    private static void quad(BufferBuilder bb, float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz, float u, float v) {
        bb.pos(ax, ay, az).tex(u, v).endVertex();
        bb.pos(bx, by, bz).tex(u, v).endVertex();
        bb.pos(cx, cy, cz).tex(u, v).endVertex();
        bb.pos(dx, dy, dz).tex(u, v).endVertex();
    }
}
