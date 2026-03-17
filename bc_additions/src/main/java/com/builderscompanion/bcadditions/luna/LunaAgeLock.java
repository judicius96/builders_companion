package com.builderscompanion.bcadditions.luna;

public final class LunaAgeLock {
    private LunaAgeLock() {}

    /** PersistentData boolean key on the entity */
    public static final String TAG_AGE_LOCKED = "bcadditions_age_locked";

    /** AgeableMob baby age is negative; this is the “stuck baby” value */
    public static final int LOCKED_BABY_AGE = -24000; // vanilla default baby duration
}
