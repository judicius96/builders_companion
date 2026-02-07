package com.builderscompanion.bcadditions.ectoplasm;

import com.builderscompanion.bcadditions.BCAdditions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public class EctoplasmWorldData extends SavedData {

    private static final String NAME = BCAdditions.MODID + "_ectoplasm";
    private boolean dragonDefeated = false;

    public static EctoplasmWorldData get(ServerLevel overworld) {
        return overworld.getDataStorage().computeIfAbsent(EctoplasmWorldData::load, EctoplasmWorldData::new, NAME);
    }

    public static EctoplasmWorldData load(CompoundTag tag) {
        EctoplasmWorldData data = new EctoplasmWorldData();
        data.dragonDefeated = tag.getBoolean("DragonDefeated");
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("DragonDefeated", dragonDefeated);
        return tag;
    }

    public boolean isDragonDefeated() {
        return dragonDefeated;
    }

    public void setDragonDefeated(boolean defeated) {
        if (this.dragonDefeated != defeated) {
            this.dragonDefeated = defeated;
            this.setDirty();
        }
    }
}
