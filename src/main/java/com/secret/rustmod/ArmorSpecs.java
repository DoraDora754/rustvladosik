package com.secret.rustmod;

/** Generated box specs for the Rust-style armor models (part, hinge xyz, offset xyz, size whd, inflate, rot xyz deg, texU, texV). */
final class ArmorSpecs {
    static final int TEX = 128;
    // parts: 0 head, 1 body, 2 right arm, 3 left arm, 4 right leg, 5 left leg

    static final float[][] FACEMASK = {
        {0f, 0f, 0f, 0f, -5f, -9.2f, -5f, 10f, 2f, 10f, 0f, 0f, 0f, 0f, 36f, 0f},  // dome
        {0f, 0f, 0f, 0f, -0.5f, -10.4f, -4.5f, 1f, 1f, 9f, 0f, 0f, 0f, 0f, 76f, 0f},  // ridge
        {0f, 0f, 0f, 0f, -5f, -7.2f, -5.7f, 10f, 2f, 1f, 0f, 0f, 0f, 0f, 26f, 15f},  // brow
        {0f, 0f, 0f, 0f, -1f, -5.2f, -5.9f, 2f, 4f, 1f, 0f, 0f, 0f, 0f, 116f, 0f},  // nose
        {0f, 0f, 0f, 0f, -4.5f, -3f, -5.3f, 9f, 3f, 1f, 0f, 0f, 0f, 0f, 6f, 15f},  // lower
        {0f, 0f, 0f, 0f, -3f, -2.4f, -6f, 6f, 2f, 1f, 0f, 0f, 0f, 0f, 48f, 15f},  // grille
        {0f, 0f, 0f, 0f, -3.5f, 0f, -4.6f, 7f, 1f, 1f, 0f, 0f, 0f, 0f, 78f, 15f},  // chin
        {0f, 0f, 0f, 0f, -5.6f, -7f, -4f, 1f, 7f, 8f, 0f, 0f, 0f, 0f, 0f, 0f},  // cheekR
        {0f, 0f, 0f, 0f, 4.6f, -7f, -4f, 1f, 7f, 8f, 0f, 0f, 0f, 0f, 18f, 0f},  // cheekL
        {0f, 0f, 0f, 0f, -4.5f, -8.2f, 4.3f, 9f, 8f, 1f, 0f, 0f, 0f, 0f, 96f, 0f},  // back
        {0f, 0f, 0f, 0f, -3.5f, -0.4f, 4f, 7f, 2f, 1f, 0f, 0f, 0f, 0f, 62f, 15f},  // nape
        {0f, 0f, 0f, 0f, -5f, -2.4f, -3.2f, 1f, 3f, 2f, 0f, 0f, 0f, 0f, 122f, 0f},  // strapR
        {0f, 0f, 0f, 0f, 4f, -2.4f, -3.2f, 1f, 3f, 2f, 0f, 0f, 0f, 0f, 0f, 15f},  // strapL
        {0f, 0f, 0f, 0f, -4.4f, -6.6f, -6.2f, 1f, 1f, 1f, -0.3f, 0f, 0f, 0f, 94f, 15f},  // rv1
        {0f, 0f, 0f, 0f, 3.4f, -6.6f, -6.2f, 1f, 1f, 1f, -0.3f, 0f, 0f, 0f, 98f, 15f},  // rv2
        {0f, 0f, 0f, 0f, -4f, -2.7f, -5.6f, 1f, 1f, 1f, -0.3f, 0f, 0f, 0f, 102f, 15f},  // rv3
        {0f, 0f, 0f, 0f, 3f, -2.7f, -5.6f, 1f, 1f, 1f, -0.3f, 0f, 0f, 0f, 106f, 15f},  // rv4
    };
    static final float[][] CHEST = {
        {1f, 0f, 0f, 0f, -4.5f, 0.4f, -3.5f, 9f, 7f, 1f, 0f, 0f, 0f, 0f, 98f, 0f},  // front
        {1f, 0f, 0f, 0f, -4f, 7.4f, -3.3f, 8f, 4f, 1f, 0f, 0f, 0f, 0f, 52f, 13f},  // belly
        {1f, 0f, 0f, 0f, -1f, 0.8f, -4.3f, 2f, 9f, 1f, 0f, 0f, 0f, 0f, 44f, 0f},  // sternum
        {1f, 0f, 0f, 0f, -4.5f, 0.4f, 2.5f, 9f, 10f, 1f, 0f, 0f, 0f, 0f, 24f, 0f},  // back
        {1f, 0f, 0f, 0f, -0.5f, 0.8f, 3.3f, 1f, 9f, 1f, 0f, 0f, 0f, 0f, 50f, 0f},  // spine
        {1f, 0f, 0f, 0f, -5.5f, 1f, -2.6f, 1f, 8f, 5f, 0f, 0f, 0f, 0f, 0f, 0f},  // sideR
        {1f, 0f, 0f, 0f, 4.5f, 1f, -2.6f, 1f, 8f, 5f, 0f, 0f, 0f, 0f, 12f, 0f},  // sideL
        {1f, 0f, 0f, 0f, -3.5f, -0.8f, -2.6f, 2f, 1f, 5f, 0f, 0f, 0f, 0f, 24f, 13f},  // strapR
        {1f, 0f, 0f, 0f, 1.5f, -0.8f, -2.6f, 2f, 1f, 5f, 0f, 0f, 0f, 0f, 38f, 13f},  // strapL
        {2f, 0f, 0f, 0f, -4.6f, -3.2f, -3.2f, 5f, 3f, 6f, 0f, 0f, 0f, 0f, 54f, 0f},  // padR
        {2f, 0f, 0f, 0f, -4.9f, -0.6f, -2.6f, 1f, 3f, 5f, 0f, 0f, 0f, 0f, 0f, 13f},  // padR2
        {3f, 0f, 0f, 0f, -0.4f, -3.2f, -3.2f, 5f, 3f, 6f, 0f, 0f, 0f, 0f, 76f, 0f},  // padL
        {3f, 0f, 0f, 0f, 3.9f, -0.6f, -2.6f, 1f, 3f, 5f, 0f, 0f, 0f, 0f, 12f, 13f},  // padL2
        {1f, 0f, 0f, 0f, -3.6f, 1.6f, -3.9f, 1f, 1f, 1f, -0.3f, 0f, 0f, 0f, 70f, 13f},  // rv1
        {1f, 0f, 0f, 0f, 2.6f, 1.6f, -3.9f, 1f, 1f, 1f, -0.3f, 0f, 0f, 0f, 74f, 13f},  // rv2
        {1f, 0f, 0f, 0f, -3.6f, 5.6f, -3.9f, 1f, 1f, 1f, -0.3f, 0f, 0f, 0f, 78f, 13f},  // rv3
        {1f, 0f, 0f, 0f, 2.6f, 5.6f, -3.9f, 1f, 1f, 1f, -0.3f, 0f, 0f, 0f, 82f, 13f},  // rv4
        {1f, 0f, 0f, 0f, -3f, 9.2f, -3.7f, 1f, 1f, 1f, -0.3f, 0f, 0f, 0f, 86f, 13f},  // rv5
        {1f, 0f, 0f, 0f, 2f, 9.2f, -3.7f, 1f, 1f, 1f, -0.3f, 0f, 0f, 0f, 90f, 13f},  // rv6
    };
    static final float[][] KILT = {
        {1f, 0f, 0f, 0f, -4.5f, 9.6f, -2.8f, 9f, 2f, 5f, 0f, 0f, 0f, 0f, 48f, 0f},  // belt
        {1f, 0f, 0f, 0f, -1.5f, 9.8f, -3.5f, 3f, 2f, 1f, 0f, 0f, 0f, 0f, 30f, 10f},  // buckle
        {1f, 0f, 11.5f, -3.1f, -4f, 0f, -0.5f, 8f, 6f, 1f, 0f, -8f, 0f, 0f, 76f, 0f},  // front
        {1f, 0f, 11.5f, 3f, -4f, 0f, -0.5f, 8f, 6f, 1f, 0f, 8f, 0f, 0f, 94f, 0f},  // back
        {1f, -4.5f, 11.5f, 0f, -0.5f, 0f, -2.5f, 1f, 5f, 5f, 0f, 0f, 0f, 8f, 0f, 0f},  // sideR
        {1f, 4.5f, 11.5f, 0f, -0.5f, 0f, -2.5f, 1f, 5f, 5f, 0f, 0f, 0f, -8f, 12f, 0f},  // sideL
        {4f, 0f, 0.4f, -2.3f, -2f, 0f, -0.5f, 4f, 5f, 1f, 0f, -6f, 0f, 0f, 112f, 0f},  // thighFR
        {5f, 0f, 0.4f, -2.3f, -2f, 0f, -0.5f, 4f, 5f, 1f, 0f, -6f, 0f, 0f, 0f, 10f},  // thighFL
        {4f, -2.4f, 0.4f, 0f, -0.5f, 0f, -2.4f, 1f, 5f, 5f, 0f, 0f, 0f, 7f, 24f, 0f},  // thighR
        {5f, 2.4f, 0.4f, 0f, -0.5f, 0f, -2.4f, 1f, 5f, 5f, 0f, 0f, 0f, -7f, 36f, 0f},  // thighL
        {4f, 0f, 0.4f, 2.3f, -2f, 0f, -0.5f, 4f, 5f, 1f, 0f, 6f, 0f, 0f, 10f, 10f},  // thighBR
        {5f, 0f, 0.4f, 2.3f, -2f, 0f, -0.5f, 4f, 5f, 1f, 0f, 6f, 0f, 0f, 20f, 10f},  // thighBL
    };
    static final float[][] BOOTS = {
        {4f, 0f, 0f, 0f, -2.6f, 8f, -2.6f, 5f, 4f, 5f, 0f, 0f, 0f, 0f, 0f, 0f},  // bootR
        {4f, 0f, 0f, 0f, -2.4f, 10f, -4.3f, 5f, 2f, 2f, 0f, 0f, 0f, 0f, 100f, 0f},  // toeR
        {4f, 0f, 0f, 0f, -2.4f, 10f, 2.2f, 5f, 2f, 1f, 0f, 0f, 0f, 0f, 0f, 9f},  // heelR
        {4f, 0f, 0f, 0f, -2.8f, 7.4f, -2.8f, 5f, 1f, 5f, 0.3f, 0f, 0f, 0f, 40f, 0f},  // strapR
        {4f, 0f, 0f, 0f, -2.2f, 4.5f, -2.9f, 4f, 4f, 1f, 0f, 0f, 0f, 0f, 80f, 0f},  // shinR
        {4f, 0f, 0f, 0f, -0.5f, 10.4f, -4.5f, 1f, 1f, 1f, -0.3f, 0f, 0f, 0f, 24f, 9f},  // rvR
        {5f, 0f, 0f, 0f, -2.6f, 8f, -2.6f, 5f, 4f, 5f, 0f, 0f, 0f, 0f, 20f, 0f},  // bootL
        {5f, 0f, 0f, 0f, -2.4f, 10f, -4.3f, 5f, 2f, 2f, 0f, 0f, 0f, 0f, 114f, 0f},  // toeL
        {5f, 0f, 0f, 0f, -2.4f, 10f, 2.2f, 5f, 2f, 1f, 0f, 0f, 0f, 0f, 12f, 9f},  // heelL
        {5f, 0f, 0f, 0f, -2.8f, 7.4f, -2.8f, 5f, 1f, 5f, 0.3f, 0f, 0f, 0f, 60f, 0f},  // strapL
        {5f, 0f, 0f, 0f, -2.2f, 4.5f, -2.9f, 4f, 4f, 1f, 0f, 0f, 0f, 0f, 90f, 0f},  // shinL
        {5f, 0f, 0f, 0f, -0.5f, 10.4f, -4.5f, 1f, 1f, 1f, -0.3f, 0f, 0f, 0f, 28f, 9f},  // rvL
    };

    private ArmorSpecs() {}
}
