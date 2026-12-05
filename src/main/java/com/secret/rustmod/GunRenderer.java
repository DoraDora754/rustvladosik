package com.secret.rustmod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

import java.util.EnumMap;
import java.util.Map;

/** First-person weapon drawing: pose, procedural animations, arms and muzzle flash. */
final class GunRenderer {
    static final ResourceLocation ATLAS = new ResourceLocation(RustMod.MODID, "textures/items/guns_atlas.png");
    static final ResourceLocation FLASH = new ResourceLocation(RustMod.MODID, "textures/fx/flash.png");
    private static final Map<GunType, ObjModel> MODELS = new EnumMap<GunType, ObjModel>(GunType.class);

    // time (0..1) -> pose {time, x, y, z, rotX, rotY, rotZ}; offsets are in view space around the grip
    private static final float[][] INSPECT = {
            {0.00f, 0.00f, 0.00f, 0.00f, 0f, 0f, 0f},
            {0.15f, -0.12f, 0.10f, 0.12f, -12f, -25f, 10f},
            {0.38f, -0.16f, 0.08f, 0.18f, -4f, -85f, 25f},
            {0.62f, -0.12f, 0.10f, 0.15f, 14f, 55f, -20f},
            {0.82f, -0.05f, 0.04f, 0.06f, 5f, 8f, 4f},
            {1.00f, 0.00f, 0.00f, 0.00f, 0f, 0f, 0f}
    };

    private GunRenderer() {}

    static ObjModel model(GunType t) {
        ObjModel m = MODELS.get(t);
        if (m == null) {
            m = ObjModel.load(t.id);
            MODELS.put(t, m);
        }
        return m;
    }

    static void bindAtlas() {
        Minecraft.getMinecraft().getTextureManager().bindTexture(ATLAS);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
    }

    private static float lerp(float a, float b, float t) { return a + (b - a) * t; }

    private static float[] inspectPose(float t) {
        for (int i = 0; i < INSPECT.length - 1; i++) {
            float[] a = INSPECT[i], b = INSPECT[i + 1];
            if (t <= b[0]) {
                float k = ClientHandler.smooth((t - a[0]) / (b[0] - a[0]));
                float[] r = new float[6];
                for (int j = 0; j < 6; j++) r[j] = lerp(a[j + 1], b[j + 1], k);
                return r;
            }
        }
        return new float[6];
    }

    /** Draws gun + arms in the (already view-bobbed) hand space. */
    static void drawFirstPerson(EntityPlayerSP p, ItemStack s, GunType t, float pt, float equip) {
        GunView v = GunView.get(t);
        Minecraft mc = Minecraft.getMinecraft();
        float a = ClientHandler.smooth(ClientHandler.prevAds + (ClientHandler.ads - ClientHandler.prevAds) * pt);
        float sp = ClientHandler.smooth(ClientHandler.prevSprint + (ClientHandler.sprint - ClientHandler.prevSprint) * pt);
        float since = ClientHandler.sinceShot();
        float rp = ClientHandler.reloadProgress(s, pt);
        float insp = ClientHandler.inspectProgress();

        GlStateManager.pushMatrix();
        GlStateManager.enableRescaleNormal();
        GlStateManager.color(1f, 1f, 1f, 1f);

        // ALT free-look: the weapon stays on the body, so it swings with the head turn
        GlStateManager.rotate(ClientHandler.freePitch, 1, 0, 0);
        GlStateManager.rotate(ClientHandler.freeYaw, 0, 1, 0);

        // equip animation (lower while switching)
        GlStateManager.translate(0f, -0.7f * equip, 0f);

        // hip -> ADS
        GlStateManager.translate(lerp(v.hip[0], v.ads[0], a), lerp(v.hip[1], v.ads[1], a), lerp(v.hip[2], v.ads[2], a));
        GlStateManager.rotate(3.5f * (1f - a), 0, 1, 0);

        // breathing / sway
        float tt = (mc.world.getTotalWorldTime() + pt) * 0.1f;
        float sway = 1f - 0.7f * a;
        GlStateManager.translate((float) Math.sin(tt * 0.7f) * 0.0015f * sway, (float) Math.sin(tt) * 0.0020f * sway, 0f);

        // sprint pose
        if (sp > 0.001f) {
            GlStateManager.translate(0.04f * sp, -0.08f * sp, 0.05f * sp);
            GlStateManager.rotate(35f * sp, 0, 1, 0);
            GlStateManager.rotate(-22f * sp, 1, 0, 0);
        }

        // recoil kick
        float kick = since < 1f ? (float) Math.exp(-since * 15f) : 0f;
        if (kick > 0.01f) {
            float k = kick * (1f - 0.45f * a);
            GlStateManager.translate(0f, 0.004f * k, (0.035f + t.rPitch * 0.012f) * k);
            GlStateManager.rotate(k * (1.8f + t.rPitch * 0.9f), 1, 0, 0);
        }

        // bolt cycle
        float boltB = 0f;
        if (t.bolt) {
            float cyc = since / (t.delay * 0.05f);
            if (cyc < 1f) {
                float u = MathHelper.clamp((cyc - 0.15f) / 0.6f, 0f, 1f);
                boltB = (float) Math.sin(u * Math.PI);
                GlStateManager.translate(0f, 0f, 0.04f * boltB);
                GlStateManager.rotate(-22f * boltB, 0, 0, 1);
            }
        }

        // reload
        float reloadEnv = 0f, reloadDip = 0f;
        if (rp >= 0f) {
            float env = rp < 0.15f ? rp / 0.15f : rp > 0.85f ? (1f - rp) / 0.15f : 1f;
            reloadEnv = ClientHandler.smooth(env);
            reloadDip = (rp > 0.28f && rp < 0.62f) ? (float) Math.sin((rp - 0.28f) / 0.34f * Math.PI) : 0f;
            GlStateManager.translate(-0.04f * reloadEnv, -0.07f * reloadEnv, 0.04f * reloadEnv);
            GlStateManager.rotate(28f * reloadEnv, 0, 0, 1);
            GlStateManager.rotate(-14f * reloadEnv, 0, 1, 0);
            GlStateManager.rotate(-12f * reloadEnv, 1, 0, 0);
        }

        // inspect (N)
        float inspEnv = 0f;
        if (insp >= 0f) {
            float[] ps = inspectPose(insp);
            inspEnv = (float) Math.sin(Math.min(1f, insp) * Math.PI);
            GlStateManager.translate(ps[0], ps[1], ps[2]);
            GlStateManager.rotate(ps[4], 0, 1, 0);
            GlStateManager.rotate(ps[3], 1, 0, 0);
            GlStateManager.rotate(ps[5], 0, 0, 1);
        }

        // gun space: +x forward
        GlStateManager.rotate(90f, 0, 1, 0);

        boolean hidden = t.bolt && a > 0.82f;   // scope overlay replaces the weapon
        if (!hidden) {
            bindAtlas();
            model(t).render();

            // left hand: foregrip -> magazine while reloading, drops away during inspect
            float[] lh = new float[3];
            float mix = reloadEnv;
            for (int i = 0; i < 3; i++) lh[i] = lerp(v.lHand[i], v.mag[i], mix);
            lh[1] -= 0.12f * reloadDip;
            lh[0] += -0.22f * inspEnv;
            lh[1] += -0.34f * inspEnv;
            lh[2] += -0.10f * inspEnv;
            HandsRenderer.draw(p, v, lh, boltB);
        }

        if (since < 0.065f && !hidden) drawFlash(v, t, since);

        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
    }

    private static void drawFlash(GunView v, GunType t, float since) {
        float fade = 1f - since / 0.065f;
        float s = v.flashSize * (0.8f + 0.4f * fade);
        Minecraft.getMinecraft().getTextureManager().bindTexture(FLASH);
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        GlStateManager.depthMask(false);
        GlStateManager.disableCull();
        GlStateManager.color(1f, 1f, 1f, fade);
        GlStateManager.pushMatrix();
        GlStateManager.translate(v.muzzle[0], v.muzzle[1], v.muzzle[2]);
        GlStateManager.rotate((ClientHandler.shotCount * 67) % 360, 1, 0, 0);
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder bb = tess.getBuffer();
        // billboard facing the camera (camera looks along +x in gun space)
        bb.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        bb.pos(0.02, -s, -s).tex(0, 1).endVertex();
        bb.pos(0.02, -s, s).tex(1, 1).endVertex();
        bb.pos(0.02, s, s).tex(1, 0).endVertex();
        bb.pos(0.02, s, -s).tex(0, 0).endVertex();
        tess.draw();
        // side flame
        bb.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        bb.pos(0.0, -s * 0.45, 0).tex(0, 1).endVertex();
        bb.pos(s * 1.8, -s * 0.45, 0).tex(1, 1).endVertex();
        bb.pos(s * 1.8, s * 0.45, 0).tex(1, 0).endVertex();
        bb.pos(0.0, s * 0.45, 0).tex(0, 0).endVertex();
        tess.draw();
        GlStateManager.popMatrix();
        GlStateManager.color(1f, 1f, 1f, 1f);
        GlStateManager.enableCull();
        GlStateManager.depthMask(true);
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableBlend();
        GlStateManager.enableLighting();
    }
}
