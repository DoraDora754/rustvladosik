package com.secret.rustmod;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.SPacketSoundEffect;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Server-authoritative shooting: ammo, cadence, spread, hitscan, headshots, reload. */
public class GunLogic {

    public static void fire(EntityPlayerMP p, boolean aim) {
        ItemStack s = p.getHeldItemMainhand();
        if (!(s.getItem() instanceof ItemGun) || p.isSpectator()) return;
        GunType t = ((ItemGun) s.getItem()).type;
        NBTTagCompound n = ItemGun.tag(s);
        World w = p.world;
        long now = w.getTotalWorldTime();

        if (n.getLong("reloadEnd") > now || n.getLong("nextShot") > now) return;
        int ammo = n.getInteger("ammo");
        if (ammo <= 0) {
            n.setLong("nextShot", now + 6);
            w.playSound(null, p.posX, p.posY, p.posZ, ModSounds.DRY_FIRE, SoundCategory.PLAYERS, 1.0f, 1.0f);
            return;
        }
        n.setInteger("ammo", ammo - 1);
        n.setLong("nextShot", now + t.delay);
        if (t.bolt) n.setLong("boltAt", now + 10);

        // spread: base * ads * movement * air * crouch (degrees)
        boolean moving = Math.hypot(p.posX - p.lastTickPosX, p.posZ - p.lastTickPosZ) > 0.05;
        float spread = t.spread * (aim ? 0.5f : 1f) * (moving ? 1.6f : 1f) * (p.onGround ? 1f : 3f) * (p.isSneaking() ? 0.8f : 1f);
        float yaw = p.rotationYaw + (float) p.getRNG().nextGaussian() * spread * 0.5f;
        float pitch = p.rotationPitch + (float) p.getRNG().nextGaussian() * spread * 0.5f;
        double ry = Math.toRadians(yaw), rp = Math.toRadians(pitch);
        Vec3d dir = new Vec3d(-Math.sin(ry) * Math.cos(rp), -Math.sin(rp), Math.cos(ry) * Math.cos(rp));

        Vec3d eye = p.getPositionEyes(1f);
        Vec3d end = eye.add(dir.scale(t.range));
        RayTraceResult blockHit = w.rayTraceBlocks(eye, end, false, true, false);
        double maxD = blockHit != null ? blockHit.hitVec.distanceTo(eye) : t.range;

        Entity best = null;
        Vec3d bestVec = null;
        double bestD = maxD;
        AxisAlignedBB box = p.getEntityBoundingBox().expand(dir.x * maxD, dir.y * maxD, dir.z * maxD).grow(1.0);
        for (Entity e : w.getEntitiesWithinAABBExcludingEntity(p, box)) {
            if (!e.canBeCollidedWith() || e.isDead) continue;
            AxisAlignedBB bb = e.getEntityBoundingBox().grow(e.getCollisionBorderSize());
            RayTraceResult r = bb.calculateIntercept(eye, end);
            if (r != null) {
                double d = eye.distanceTo(r.hitVec);
                if (d < bestD) { bestD = d; best = e; bestVec = r.hitVec; }
            }
        }

        w.playSound(null, p.posX, p.posY, p.posZ, ModSounds.shot(t), SoundCategory.PLAYERS,
                t.bolt ? 7.0f : 5.0f, 0.96f + p.getRNG().nextFloat() * 0.08f);

        int kind = 0;
        int stateId = 0;
        Vec3d hit = end;
        if (best != null) {
            kind = 2;
            hit = bestVec;
            boolean head = bestVec.y > best.posY + best.height * 0.82;
            float dmg = t.dmg * (head ? t.head : 1f);
            best.hurtResistantTime = 0; // allow full-auto to stack
            best.attackEntityFrom(new EntityDamageSource("bullet", p).setProjectile(), dmg);
            p.connection.sendPacket(new SPacketSoundEffect(SoundEvents.ENTITY_ARROW_HIT_PLAYER, SoundCategory.PLAYERS,
                    p.posX, p.posY, p.posZ, 0.7f, head ? 1.7f : 1.1f));
        } else if (blockHit != null) {
            kind = 1;
            hit = blockHit.hitVec;
            stateId = Block.getStateId(w.getBlockState(blockHit.getBlockPos()));
        }

        PacketShotFx fx = new PacketShotFx(p.getEntityId(), t.ordinal(), hit.x, hit.y, hit.z, kind, stateId);
        RustMod.NET.sendToAllTracking(fx, p);
        RustMod.NET.sendTo(fx, p);
    }

    public static void reload(EntityPlayerMP p) {
        ItemStack s = p.getHeldItemMainhand();
        if (!(s.getItem() instanceof ItemGun) || p.isSpectator()) return;
        GunType t = ((ItemGun) s.getItem()).type;
        NBTTagCompound n = ItemGun.tag(s);
        World w = p.world;
        long now = w.getTotalWorldTime();
        int ammo = n.getInteger("ammo");
        if (ammo >= t.mag || n.getLong("reloadEnd") > now) return;

        Item ai = t.rifle ? ModItems.AMMO_RIFLE : ModItems.AMMO_PISTOL;
        int need = t.mag - ammo;
        int take = p.capabilities.isCreativeMode ? need : drain(p, ai, need);
        if (take <= 0) {
            w.playSound(null, p.posX, p.posY, p.posZ, ModSounds.DRY_FIRE, SoundCategory.PLAYERS, 1.0f, 0.8f);
            return;
        }
        n.setInteger("pending", take);
        n.setLong("reloadStart", now);
        n.setLong("reloadEnd", now + t.reload);
        w.playSound(null, p.posX, p.posY, p.posZ, ModSounds.reload(t), SoundCategory.PLAYERS, 1.6f, 1.0f);
    }

    private static int drain(EntityPlayerMP p, Item item, int need) {
        int got = 0;
        for (ItemStack st : p.inventory.mainInventory) {
            if (got >= need) break;
            if (st.getItem() == item) {
                int d = Math.min(st.getCount(), need - got);
                st.shrink(d);
                got += d;
            }
        }
        return got;
    }
}
