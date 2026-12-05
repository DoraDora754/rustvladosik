package com.secret.rustmod;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Sound events. Files live in assets/rustmod/sounds, mapping in sounds.json. */
@Mod.EventBusSubscriber(modid = RustMod.MODID)
public class ModSounds {
    public static final SoundEvent AK47_SHOT = make("ak47_shot");
    public static final SoundEvent THOMPSON_SHOT = make("thompson_shot");
    public static final SoundEvent MP5_SHOT = make("mp5_shot");
    public static final SoundEvent BOLT_SHOT = make("bolt_shot");
    public static final SoundEvent AK47_RELOAD = make("ak47_reload");
    public static final SoundEvent THOMPSON_RELOAD = make("thompson_reload");
    public static final SoundEvent MP5_RELOAD = make("mp5_reload");
    public static final SoundEvent BOLT_RELOAD = make("bolt_reload");
    public static final SoundEvent BOLT_CYCLE = make("bolt_cycle");
    public static final SoundEvent DRY_FIRE = make("dry_fire");
    public static final SoundEvent INSPECT = make("inspect");

    private static final SoundEvent[] ALL = {AK47_SHOT, THOMPSON_SHOT, MP5_SHOT, BOLT_SHOT, AK47_RELOAD, THOMPSON_RELOAD,
            MP5_RELOAD, BOLT_RELOAD, BOLT_CYCLE, DRY_FIRE, INSPECT};

    private static SoundEvent make(String name) {
        ResourceLocation rl = new ResourceLocation(RustMod.MODID, name);
        SoundEvent e = new SoundEvent(rl);
        e.setRegistryName(rl);
        return e;
    }

    public static SoundEvent shot(GunType t) {
        switch (t) {
            case THOMPSON: return THOMPSON_SHOT;
            case MP5: return MP5_SHOT;
            case BOLT: return BOLT_SHOT;
            default: return AK47_SHOT;
        }
    }

    public static SoundEvent reload(GunType t) {
        switch (t) {
            case THOMPSON: return THOMPSON_RELOAD;
            case MP5: return MP5_RELOAD;
            case BOLT: return BOLT_RELOAD;
            default: return AK47_RELOAD;
        }
    }

    @SubscribeEvent
    public static void register(RegistryEvent.Register<SoundEvent> e) {
        e.getRegistry().registerAll(ALL);
    }
}
