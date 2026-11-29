package ctn.stoneadventure.api.tool;

import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.NotNull;

public class NbtTool {
   @NotNull
   public static CompoundTag getOrCreateCompoundTag(CompoundTag nbt, String nbtName) {
      if (!nbt.contains(nbtName)) {
         nbt.put(nbtName, new CompoundTag());
      }

      return nbt.getCompound(nbtName);
   }
}
