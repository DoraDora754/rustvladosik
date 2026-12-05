package com.secret.rustmod;

/**
 * Client-side layout data per gun, in blocks, relative to the model pivot (the pistol grip).
 * Gun space: +x = muzzle direction, +y = up, +z = right side of the gun.
 * hip / ads are view-space positions of the pivot (x right, y up, -z forward).
 */
final class GunView {
    final float[] hip, ads, muzzle, eject, rHand, trigger, lHand, mag;
    final boolean verticalForegrip;
    final float flashSize;

    private GunView(float[] hip, float[] ads, float[] muzzle, float[] eject, float[] rHand, float[] trigger,
                    float[] lHand, float[] mag, boolean verticalForegrip, float flashSize) {
        this.hip = hip; this.ads = ads; this.muzzle = muzzle; this.eject = eject; this.rHand = rHand; this.trigger = trigger;
        this.lHand = lHand; this.mag = mag; this.verticalForegrip = verticalForegrip; this.flashSize = flashSize;
    }

    private static final GunView AK = new GunView(
            new float[]{0.17f, -0.27f, -0.52f}, new float[]{0f, -0.131f, -0.10f},
            new float[]{0.585f, 0.08f, 0f}, new float[]{0.10f, 0.09f, 0.02f},
            new float[]{-0.007f, -0.010f, 0f}, new float[]{0.072f, 0.016f, 0f},
            new float[]{0.28f, 0.058f, 0f}, new float[]{0.20f, -0.04f, 0f}, false, 0.30f);
    private static final GunView TOMMY = new GunView(
            new float[]{0.17f, -0.27f, -0.50f}, new float[]{0f, -0.122f, -0.28f},
            new float[]{0.49f, 0.082f, 0f}, new float[]{0.11f, 0.10f, 0.02f},
            new float[]{-0.015f, -0.015f, 0f}, new float[]{0.088f, 0.024f, 0f},
            new float[]{0.24f, -0.010f, 0f}, new float[]{0.178f, -0.05f, 0f}, true, 0.26f);
    private static final GunView SMG = new GunView(
            new float[]{0.16f, -0.26f, -0.45f}, new float[]{0f, -0.112f, -0.36f},
            new float[]{0.455f, 0.07f, 0f}, new float[]{0.15f, 0.09f, 0.02f},
            new float[]{-0.005f, -0.025f, 0f}, new float[]{0.061f, -0.001f, 0f},
            new float[]{0.29f, 0.052f, 0f}, new float[]{0.16f, -0.05f, 0f}, false, 0.22f);
    private static final GunView BOLT = new GunView(
            new float[]{0.17f, -0.27f, -0.52f}, new float[]{0f, -0.138f, -0.18f},
            new float[]{0.88f, 0.074f, 0f}, new float[]{0.10f, 0.074f, 0.02f},
            new float[]{0.005f, -0.025f, 0f}, new float[]{0.102f, 0.024f, 0f},
            new float[]{0.25f, 0.030f, 0f}, new float[]{0.12f, 0.0f, 0f}, false, 0.38f);

    static GunView get(GunType t) {
        switch (t) {
            case THOMPSON: return TOMMY;
            case MP5: return SMG;
            case BOLT: return BOLT;
            default: return AK;
        }
    }
}
