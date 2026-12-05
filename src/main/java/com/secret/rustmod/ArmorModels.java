package com.secret.rustmod;

import net.minecraft.client.model.ModelBiped;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.HashMap;
import java.util.Map;

/** Client-side cache of the armor models. */
@SideOnly(Side.CLIENT)
public final class ArmorModels {
    private static final Map<String, ModelBiped> CACHE = new HashMap<String, ModelBiped>();

    private ArmorModels() {}

    public static ModelBiped get(String id) {
        ModelBiped m = CACHE.get(id);
        if (m == null) {
            float[][] spec;
            if (id.equals("metal_facemask")) spec = ArmorSpecs.FACEMASK;
            else if (id.equals("metal_chestplate")) spec = ArmorSpecs.CHEST;
            else if (id.equals("roadsign_kilt")) spec = ArmorSpecs.KILT;
            else spec = ArmorSpecs.BOOTS;
            m = new RustArmorModel(spec);
            CACHE.put(id, m);
        }
        return m;
    }
}
