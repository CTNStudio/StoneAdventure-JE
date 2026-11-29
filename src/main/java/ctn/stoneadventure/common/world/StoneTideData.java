package ctn.stoneadventure.common.world;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;

public class StoneTideData extends SavedData {
   private static final String DATA_NAME = "stoneadventure_stone_tide";
   private static final String TAG_TOTEM_DEFEATED = "TotemDefeated";
   private static final String TAG_TIDE_ACTIVE = "TideActive";
   private boolean totemDefeated;
   private boolean tideActive;

   public static StoneTideData get(ServerLevel level) {
      return (StoneTideData)level.getDataStorage().computeIfAbsent(new Factory<>(StoneTideData::new, StoneTideData::load), "stoneadventure_stone_tide");
   }

   private static StoneTideData load(CompoundTag tag, Provider registries) {
      StoneTideData data = new StoneTideData();
      data.totemDefeated = tag.getBoolean("TotemDefeated");
      data.tideActive = tag.getBoolean("TideActive");
      return data;
   }

   public CompoundTag save(CompoundTag tag, Provider registries) {
      tag.putBoolean("TotemDefeated", this.totemDefeated);
      tag.putBoolean("TideActive", this.tideActive);
      return tag;
   }

   public boolean isTotemDefeated() {
      return this.totemDefeated;
   }

   public void setTotemDefeated(boolean totemDefeated) {
      if (this.totemDefeated != totemDefeated) {
         this.totemDefeated = totemDefeated;
         this.setDirty();
      }
   }

   public boolean isTideActive() {
      return this.tideActive;
   }

   public void setTideActive(boolean tideActive) {
      if (this.tideActive != tideActive) {
         this.tideActive = tideActive;
         this.setDirty();
      }
   }
}
