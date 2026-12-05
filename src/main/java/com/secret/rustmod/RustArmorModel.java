package com.secret.rustmod;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Biped model made only of the boxes from ArmorSpecs. Every box is a child of the matching biped part,
 * so plates follow head / body / arm / leg animation.
 * Row layout: part, hinge xyz, offset xyz, size whd, inflate, rot xyz (deg), texU, texV.
 */
@SideOnly(Side.CLIENT)
public class RustArmorModel extends ModelBiped {
    public RustArmorModel(float[][] spec) {
        super(0.0F, 0.0F, ArmorSpecs.TEX, ArmorSpecs.TEX);
        ModelRenderer[] parts = {bipedHead, bipedBody, bipedRightArm, bipedLeftArm, bipedRightLeg, bipedLeftLeg};
        for (ModelRenderer r : parts) r.cubeList.clear();
        bipedHeadwear.cubeList.clear();

        for (float[] b : spec) {
            ModelRenderer r = new ModelRenderer(this, (int) b[14], (int) b[15]);
            r.setRotationPoint(b[1], b[2], b[3]);
            r.addBox(b[4], b[5], b[6], (int) b[7], (int) b[8], (int) b[9], b[10]);
            r.rotateAngleX = (float) Math.toRadians(b[11]);
            r.rotateAngleY = (float) Math.toRadians(b[12]);
            r.rotateAngleZ = (float) Math.toRadians(b[13]);
            parts[(int) b[0]].addChild(r);
        }
    }
}
