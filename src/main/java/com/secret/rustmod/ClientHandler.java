package com.secret.rustmod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderSpecificHandEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

/** Client: input, recoil, ADS, ALT free-look, weapon inspect (N), first-person rendering hook, HUD. */
@Mod.EventBusSubscriber(modid = RustMod.MODID, value = Side.CLIENT)
public class ClientHandler {
    public static final KeyBinding RELOAD = new KeyBinding("key.rustmod.reload", Keyboard.KEY_R, "key.categories.rustmod");
    public static final KeyBinding FREELOOK = new KeyBinding("key.rustmod.freelook", Keyboard.KEY_LMENU, "key.categories.rustmod");
    public static final KeyBinding INSPECT = new KeyBinding("key.rustmod.inspect", Keyboard.KEY_N, "key.categories.rustmod");
    private static final Minecraft mc = Minecraft.getMinecraft();

    // ---- config ----
    static final float FREE_MAX_YAW = 130f, FREE_MAX_PITCH = 75f;
    static final float INSPECT_SECONDS = 3.4f;

    // ---- state (read by GunRenderer) ----
    static boolean freeActive;
    static float freeYaw, freePitch, lockYaw, lockPitch;
    static float ads, prevAds, sprint, prevSprint, pt, dt;
    static float pendPitch, pendYaw;
    static int shots, shotCount;
    static long lastShotWorld = -100, clientNext;
    static long lastNano = System.nanoTime(), shotNano = 0, inspectNano = -1;
    static boolean prevAttack;

    public static void init() {
        ClientRegistry.registerKeyBinding(RELOAD);
        ClientRegistry.registerKeyBinding(FREELOOK);
        ClientRegistry.registerKeyBinding(INSPECT);
    }

    @SubscribeEvent
    public static void models(ModelRegistryEvent e) {
        for (Item i : ModItems.ALL)
            ModelLoader.setCustomModelResourceLocation(i, 0, new ModelResourceLocation(i.getRegistryName(), "inventory"));
    }

    // ------------------------------------------------------------ helpers
    static float smooth(float x) { x = MathHelper.clamp(x, 0f, 1f); return x * x * (3f - 2f * x); }

    static ItemGun heldGun() {
        EntityPlayerSP p = mc.player;
        if (p == null) return null;
        Item i = p.getHeldItemMainhand().getItem();
        return i instanceof ItemGun ? (ItemGun) i : null;
    }

    /** seconds since the last shot (large when none) */
    static float sinceShot() { return shotNano == 0 ? 99f : (System.nanoTime() - shotNano) / 1e9f; }

    /** 0..1 while reloading, -1 otherwise */
    static float reloadProgress(ItemStack s, float partial) {
        long end = ItemGun.reloadEnd(s), start = ItemGun.reloadStart(s);
        double now = mc.world.getTotalWorldTime() + partial;
        if (end > now && end > start) return MathHelper.clamp((float) ((now - start) / (end - start)), 0f, 1f);
        return -1f;
    }

    /** 0..1 while inspecting, -1 otherwise */
    static float inspectProgress() {
        if (inspectNano < 0) return -1f;
        float t = (System.nanoTime() - inspectNano) / 1e9f / INSPECT_SECONDS;
        return t >= 1f ? -1f : t;
    }

    // ------------------------------------------------------------ logic tick
    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        EntityPlayerSP p = mc.player;
        if (p == null || mc.world == null) { freeActive = false; inspectNano = -1; return; }
        ItemStack s = p.getHeldItemMainhand();
        boolean gun = s.getItem() instanceof ItemGun;
        boolean noGui = mc.currentScreen == null;
        long now = p.world.getTotalWorldTime();

        boolean want = FREELOOK.isKeyDown() && noGui && mc.gameSettings.thirdPersonView == 0;
        if (want && !freeActive) { lockYaw = p.rotationYaw; lockPitch = p.rotationPitch; }
        freeActive = want;

        boolean reloading = gun && ItemGun.reloadEnd(s) > now;
        boolean aim = gun && noGui && !reloading && !p.isSprinting() && inspectProgress() < 0f && mc.gameSettings.keyBindUseItem.isKeyDown();
        prevAds = ads;
        prevSprint = sprint;
        ads += ((aim ? 1f : 0f) - ads) * 0.45f;
        sprint += ((gun && p.isSprinting() ? 1f : 0f) - sprint) * 0.3f;

        if (!gun) { prevAttack = false; inspectNano = -1; while (INSPECT.isPressed()) { } while (RELOAD.isPressed()) { } return; }
        GunType t = ((ItemGun) s.getItem()).type;

        boolean down = noGui && mc.gameSettings.keyBindAttack.isKeyDown();
        boolean trigger = down && (t.auto || !prevAttack);
        prevAttack = down;
        if (down) mc.playerController.resetBlockRemoving();

        // inspect: N plays a short showcase, anything else cancels it
        while (INSPECT.isPressed()) {
            if (noGui && !reloading && !p.isSprinting() && ads < 0.1f && inspectNano < 0) {
                inspectNano = System.nanoTime();
                p.world.playSound(p.posX, p.posY, p.posZ, ModSounds.INSPECT, SoundCategory.PLAYERS, 0.8f, 1f, false);
            }
        }
        if (inspectNano >= 0 && (down || reloading || aim || p.isSprinting() || inspectProgress() < 0f)) inspectNano = -1;

        if (trigger && !p.isSprinting() && !reloading && now >= clientNext) {
            RustMod.NET.sendToServer(new PacketFire(ads > 0.5f));
            if (ItemGun.ammo(s) > 0) {
                inspectNano = -1;
                clientNext = now + t.delay;
                shotNano = System.nanoTime();
                shotCount++;
                if (now - lastShotWorld > t.delay + 8) shots = 0;
                shots++;
                lastShotWorld = now;
                float climb = Math.min(shots, 10) / 10f;
                float adsMul = 1f - 0.35f * ads;
                pendPitch += t.rPitch * (0.8f + 0.6f * climb) * adsMul;                                       // vertical climb
                pendYaw += (float) Math.sin(shots * 0.85) * t.rYaw * Math.min(1f, shots / 5f) * adsMul;       // lateral sway
                ClientFx.localShot(p, t);
            } else {
                clientNext = now + 6;
            }
        }
        while (RELOAD.isPressed()) {
            if (noGui) { inspectNano = -1; RustMod.NET.sendToServer(new PacketReload()); }
        }
    }

    // ------------------------------------------------------------ per frame
    @SubscribeEvent
    public static void render(TickEvent.RenderTickEvent e) {
        if (e.phase != TickEvent.Phase.START) return;
        long n = System.nanoTime();
        dt = Math.min((n - lastNano) / 1e9f, 0.1f);
        lastNano = n;
        pt = e.renderTickTime;
        EntityPlayerSP p = mc.player;
        if (p == null) return;
        if (pendPitch != 0f || pendYaw != 0f) {
            float f = 1f - (float) Math.exp(-dt * 20f);
            float dp = pendPitch * f, dy = pendYaw * f;
            pendPitch -= dp;
            pendYaw -= dy;
            if (Math.abs(pendPitch) < 0.001f) pendPitch = 0f;
            if (Math.abs(pendYaw) < 0.001f) pendYaw = 0f;
            p.rotationPitch = MathHelper.clamp(p.rotationPitch - dp, -90f, 90f);
            p.prevRotationPitch = MathHelper.clamp(p.prevRotationPitch - dp, -90f, 90f);
            p.rotationYaw += dy;
            p.prevRotationYaw += dy;
            if (freeActive) { lockYaw = p.rotationYaw; lockPitch = p.rotationPitch; }
        }
    }

    // ------------------------------------------------------------ ALT free-look
    @SubscribeEvent
    public static void camera(EntityViewRenderEvent.CameraSetup e) {
        EntityPlayerSP p = mc.player;
        if (p == null || e.getEntity() != p) return;
        if (freeActive) {
            float dY = MathHelper.wrapDegrees(p.rotationYaw - lockYaw);
            float dP = p.rotationPitch - lockPitch;
            freeYaw = MathHelper.clamp(freeYaw + dY, -FREE_MAX_YAW, FREE_MAX_YAW);
            freePitch = MathHelper.clamp(freePitch + dP, -FREE_MAX_PITCH, FREE_MAX_PITCH);
            // the body (real aim) stays locked
            p.rotationYaw = lockYaw;
            p.prevRotationYaw = lockYaw;
            p.rotationPitch = lockPitch;
            p.prevRotationPitch = lockPitch;
            e.setYaw(e.getYaw() - dY + freeYaw);
            e.setPitch(MathHelper.clamp(e.getPitch() - dP + freePitch, -90f, 90f));
        } else if (freeYaw != 0f || freePitch != 0f) {
            float k = (float) Math.exp(-dt * 14f);
            freeYaw *= k;
            freePitch *= k;
            if (Math.abs(freeYaw) < 0.05f) freeYaw = 0f;
            if (Math.abs(freePitch) < 0.05f) freePitch = 0f;
            e.setYaw(e.getYaw() + freeYaw);
            e.setPitch(MathHelper.clamp(e.getPitch() + freePitch, -90f, 90f));
        }
    }

    // ------------------------------------------------------------ ADS zoom
    @SubscribeEvent
    public static void fov(FOVUpdateEvent e) {
        ItemGun g = heldGun();
        if (g == null || e.getEntity() != mc.player) return;
        float a = smooth(prevAds + (ads - prevAds) * pt);
        e.setNewfov(e.getNewfov() * (1f + (g.type.zoom - 1f) * a));
    }

    // ------------------------------------------------------------ first person
    @SubscribeEvent
    public static void hand(RenderSpecificHandEvent e) {
        ItemGun g = heldGun();
        if (g == null) return;
        e.setCanceled(true);                                   // we draw the weapon and both arms ourselves
        if (e.getHand() != EnumHand.MAIN_HAND) return;
        GunRenderer.drawFirstPerson(mc.player, e.getItemStack(), g.type, e.getPartialTicks(), e.getEquipProgress());
    }

    // ------------------------------------------------------------ HUD
    @SubscribeEvent
    public static void hudPre(RenderGameOverlayEvent.Pre e) {
        if (e.getType() == RenderGameOverlayEvent.ElementType.CROSSHAIRS && heldGun() != null) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void hud(RenderGameOverlayEvent.Post e) {
        if (e.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        ItemGun g = heldGun();
        EntityPlayerSP p = mc.player;
        if (g == null || p == null || mc.currentScreen != null) return;
        GunType t = g.type;
        ItemStack s = p.getHeldItemMainhand();
        ScaledResolution r = e.getResolution();
        int w = r.getScaledWidth(), h = r.getScaledHeight(), cx = w / 2, cy = h / 2;
        float a = smooth(prevAds + (ads - prevAds) * e.getPartialTicks());

        if (t.bolt && a > 0.82f) {
            drawScope(w, h, cx, cy);
        } else if (a < 0.5f && inspectProgress() < 0f) {
            // survival-shooter style dot crosshair
            Gui.drawRect(cx - 2, cy - 2, cx + 2, cy + 2, 0x66000000);
            Gui.drawRect(cx - 1, cy - 1, cx + 1, cy + 1, 0xFFFFFFFF);
        }

        // ammo
        Item ai = t.rifle ? ModItems.AMMO_RIFLE : ModItems.AMMO_PISTOL;
        int reserve = 0;
        for (ItemStack st : p.inventory.mainInventory) if (st.getItem() == ai) reserve += st.getCount();
        int mag = ItemGun.ammo(s);
        FontRenderer f = mc.fontRenderer;
        GlStateManager.pushMatrix();
        GlStateManager.scale(2f, 2f, 1f);
        f.drawStringWithShadow(String.valueOf(mag), (w - 70) / 2f, (h - 40) / 2f, mag == 0 ? 0xFF5555 : 0xFFFFFF);
        GlStateManager.popMatrix();
        f.drawStringWithShadow("/ " + (p.capabilities.isCreativeMode ? "inf" : String.valueOf(reserve)), w - 40, h - 30, 0xAAAAAA);
        f.drawStringWithShadow(t.bolt ? "BOLT" : "AUTO", w - 70, h - 52, 0x88AAAAAA);

        float rp = reloadProgress(s, e.getPartialTicks());
        if (rp >= 0f) {
            Gui.drawRect(w - 110, h - 14, w - 10, h - 11, 0x66000000);
            Gui.drawRect(w - 110, h - 14, w - 110 + (int) (100 * rp), h - 11, 0xFFFFFFFF);
        }
    }

    private static void drawScope(int w, int h, int cx, int cy) {
        float rad = Math.min(w, h) * 0.46f;
        float far = (float) Math.hypot(w, h);
        GlStateManager.disableTexture2D();
        GlStateManager.disableCull();
        GlStateManager.enableBlend();
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder bb = tess.getBuffer();
        bb.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        int n = 72;
        for (int i = 0; i < n; i++) {
            double a0 = 2 * Math.PI * i / n, a1 = 2 * Math.PI * (i + 1) / n;
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0), c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            bb.pos(cx + c0 * rad, cy + s0 * rad, 0).color(0f, 0f, 0f, 1f).endVertex();
            bb.pos(cx + c0 * far, cy + s0 * far, 0).color(0f, 0f, 0f, 1f).endVertex();
            bb.pos(cx + c1 * far, cy + s1 * far, 0).color(0f, 0f, 0f, 1f).endVertex();
            bb.pos(cx + c1 * rad, cy + s1 * rad, 0).color(0f, 0f, 0f, 1f).endVertex();
        }
        tess.draw();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.enableCull();

        // duplex reticle + mil dots
        int ri = (int) rad;
        int black = 0xFF000000;
        Gui.drawRect(cx - ri, cy, cx - ri / 6, cy + 1, black);
        Gui.drawRect(cx + ri / 6, cy, cx + ri, cy + 1, black);
        Gui.drawRect(cx, cy - ri, cx + 1, cy - ri / 6, black);
        Gui.drawRect(cx, cy + ri / 6, cx + 1, cy + ri, black);
        Gui.drawRect(cx - ri, cy - 1, cx - ri * 2 / 5, cy + 2, black);
        Gui.drawRect(cx + ri * 2 / 5, cy - 1, cx + ri, cy + 2, black);
        Gui.drawRect(cx - 1, cy - ri, cx + 2, cy - ri * 2 / 5, black);
        Gui.drawRect(cx - 1, cy + ri * 2 / 5, cx + 2, cy + ri, black);
        for (int i = 1; i <= 4; i++) {
            int d = ri * i / 12;
            Gui.drawRect(cx - d - 1, cy - 1, cx - d + 1, cy + 2, black);
            Gui.drawRect(cx + d - 1, cy - 1, cx + d + 1, cy + 2, black);
            Gui.drawRect(cx - 1, cy + d - 1, cx + 2, cy + d + 1, black);
        }
        Gui.drawRect(cx, cy, cx + 1, cy + 1, 0xFFCC0000);
    }
}
