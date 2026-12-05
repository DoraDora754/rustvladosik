package com.secret.rustmod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Tiny OBJ loader (v / vt / vn / f with 3 or 4 vertices) that renders through a display list. */
public class ObjModel {
    private final float[] data;   // per vertex: x y z u v nx ny nz ; always 4 vertices per face
    private int list = -1;

    private ObjModel(float[] data) {
        this.data = data;
    }

    public static ObjModel load(String name) {
        List<float[]> v = new ArrayList<float[]>();
        List<float[]> vt = new ArrayList<float[]>();
        List<float[]> vn = new ArrayList<float[]>();
        List<Float> out = new ArrayList<Float>();
        ResourceLocation rl = new ResourceLocation(RustMod.MODID, "models/item/" + name + ".obj");
        try {
            InputStream in = Minecraft.getMinecraft().getResourceManager().getResource(rl).getInputStream();
            BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            String line;
            while ((line = r.readLine()) != null) {
                String[] p = line.trim().split("\\s+");
                if (p.length < 3) continue;
                if (p[0].equals("v")) {
                    v.add(new float[]{Float.parseFloat(p[1]), Float.parseFloat(p[2]), Float.parseFloat(p[3])});
                } else if (p[0].equals("vt")) {
                    vt.add(new float[]{Float.parseFloat(p[1]), Float.parseFloat(p[2])});
                } else if (p[0].equals("vn")) {
                    vn.add(new float[]{Float.parseFloat(p[1]), Float.parseFloat(p[2]), Float.parseFloat(p[3])});
                } else if (p[0].equals("f")) {
                    int cnt = p.length - 1;
                    for (int k = 0; k < 4; k++) {
                        String[] ix = p[1 + Math.min(k, cnt - 1)].split("/");
                        float[] pos = v.get(Integer.parseInt(ix[0]) - 1);
                        float[] uv = vt.get(Integer.parseInt(ix[1]) - 1);
                        float[] nr = vn.get(Integer.parseInt(ix[2]) - 1);
                        out.add(pos[0]); out.add(pos[1]); out.add(pos[2]);
                        out.add(uv[0]); out.add(uv[1]);
                        out.add(nr[0]); out.add(nr[1]); out.add(nr[2]);
                    }
                }
            }
            r.close();
        } catch (Exception ex) {
            System.err.println("[rustmod] failed to load model " + rl + ": " + ex);
        }
        float[] d = new float[out.size()];
        for (int i = 0; i < d.length; i++) d[i] = out.get(i);
        return new ObjModel(d);
    }

    public void render() {
        if (data.length == 0) return;
        if (list < 0) {
            list = GlStateManager.glGenLists(1);
            GlStateManager.glNewList(list, GL11.GL_COMPILE);
            Tessellator t = Tessellator.getInstance();
            BufferBuilder bb = t.getBuffer();
            bb.begin(GL11.GL_QUADS, DefaultVertexFormats.OLDMODEL_POSITION_TEX_NORMAL);
            for (int i = 0; i < data.length; i += 8) {
                bb.pos(data[i], data[i + 1], data[i + 2]).tex(data[i + 3], data[i + 4]).normal(data[i + 5], data[i + 6], data[i + 7]).endVertex();
            }
            t.draw();
            GlStateManager.glEndList();
        }
        GlStateManager.callList(list);
    }
}
