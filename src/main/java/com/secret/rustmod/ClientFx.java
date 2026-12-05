package com.secret.rustmod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.block.Block;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.Random;

/** Particle effects: smoke, ejected brass, tracers and impacts. */
final class ClientFx {
    private static final Random RND = new Random();

    private ClientFx() {}

    private static Vec3d muzzlePos(Entity e, float fwd, float side, float down) {
        Vec3d eye = e.getPositionEyes(1f);
        Vec3d look = e.getLook(1f);
        Vec3d right = look.crossProduct(new Vec3d(0, 1, 0)).normalize();
        return eye.add(look.scale(fwd)).add(right.scale(side)).add(0, -down, 0);
    }

    /** Immediate effects for the local shooter (called the moment the trigger fires). */
    static void localShot(EntityPlayerSP p, GunType t) {
        World w = p.world;
        Vec3d look = p.getLook(1f);
        Vec3d right = look.crossProduct(new Vec3d(0, 1, 0)).normalize();
        Vec3d mz = muzzlePos(p, 0.55f + (t.bolt ? 0.5f : 0.3f), 0.17f, 0.20f);
        for (int i = 0; i < 3; i++) {
            w.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, mz.x, mz.y, mz.z,
                    look.x * 0.06 + RND.nextGaussian() * 0.01, 0.01 + RND.nextGaussian() * 0.01, look.z * 0.06 + RND.nextGaussian() * 0.01);
        }
        ejectShell(w, muzzlePos(p, 0.45f, 0.20f, 0.18f), right);
    }

    private static void ejectShell(World w, Vec3d at, Vec3d right) {
        w.spawnParticle(EnumParticleTypes.ITEM_CRACK, at.x, at.y, at.z,
                right.x * 0.12 + RND.nextGaussian() * 0.02, 0.07 + RND.nextDouble() * 0.04, right.z * 0.12 + RND.nextGaussian() * 0.02,
                Item.getIdFromItem(Items.GOLD_NUGGET));
    }

    static void handle(PacketShotFx m) {
        Minecraft mc = Minecraft.getMinecraft();
        World w = mc.world;
        if (w == null) return;
        Entity shooter = w.getEntityByID(m.shooter);
        if (shooter == null || m.gun < 0 || m.gun >= GunType.values().length) return;
        GunType t = GunType.values()[m.gun];
        boolean self = shooter == mc.player;

        Vec3d start = muzzlePos(shooter, 0.9f + (t.bolt ? 0.4f : 0f), 0.17f, 0.22f);
        Vec3d hit = new Vec3d(m.hx, m.hy, m.hz);

        if (!self) {
            Vec3d look = shooter.getLook(1f);
            Vec3d right = look.crossProduct(new Vec3d(0, 1, 0)).normalize();
            for (int i = 0; i < 4; i++) {
                w.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, start.x, start.y, start.z,
                        look.x * 0.05 + RND.nextGaussian() * 0.01, 0.01, look.z * 0.05 + RND.nextGaussian() * 0.01);
            }
            w.spawnParticle(EnumParticleTypes.FLAME, start.x, start.y, start.z, look.x * 0.05, 0.0, look.z * 0.05);
            w.spawnParticle(EnumParticleTypes.EXPLOSION_NORMAL, start.x, start.y, start.z, 0.0, 0.0, 0.0);
            ejectShell(w, muzzlePos(shooter, 0.5f, 0.2f, 0.2f), right);
        }

        // tracer: sparse sparks along the bullet path
        Vec3d d = hit.subtract(start);
        double len = d.length();
        if (len > 1.0) {
            Vec3d step = d.scale(1.0 / len);
            int n = (int) Math.min(40, len / 2.5);
            for (int i = 1; i <= n; i++) {
                double k = len * i / (n + 1);
                w.spawnParticle(EnumParticleTypes.FIREWORKS_SPARK, start.x + step.x * k, start.y + step.y * k, start.z + step.z * k, 0, 0, 0);
            }
        }

        // impact
        if (m.kind == 1) {
            for (int i = 0; i < 6; i++) {
                w.spawnParticle(EnumParticleTypes.BLOCK_CRACK, hit.x, hit.y, hit.z,
                        RND.nextGaussian() * 0.08, 0.05 + RND.nextDouble() * 0.1, RND.nextGaussian() * 0.08, m.stateId);
            }
            w.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, hit.x, hit.y, hit.z, 0, 0.02, 0);
        } else if (m.kind == 2) {
            int blood = Block.getStateId(Blocks.REDSTONE_BLOCK.getDefaultState());
            for (int i = 0; i < 8; i++) {
                w.spawnParticle(EnumParticleTypes.BLOCK_CRACK, hit.x, hit.y, hit.z,
                        RND.nextGaussian() * 0.1, 0.05 + RND.nextDouble() * 0.1, RND.nextGaussian() * 0.1, blood);
            }
        }
    }
}
