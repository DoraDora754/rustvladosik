package com.secret.rustmod;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

/** Armor piece with its own 3D model and hi-res texture. */
public class ItemRustArmor extends ItemArmor {
    private final String id;

    public ItemRustArmor(String id, ItemArmor.ArmorMaterial material, EntityEquipmentSlot slot) {
        super(material, 0, slot);
        this.id = id;
        setRegistryName(RustMod.MODID, id);
        setTranslationKey(RustMod.MODID + "." + id);
        setCreativeTab(RustMod.TAB);
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EntityEquipmentSlot slot, String type) {
        return RustMod.MODID + ":textures/models/armor/" + id + ".png";
    }

    @Override
    @SideOnly(Side.CLIENT)
    @Nullable
    public ModelBiped getArmorModel(EntityLivingBase entity, ItemStack stack, EntityEquipmentSlot slot, ModelBiped defaultModel) {
        return ArmorModels.get(id);
    }
}
