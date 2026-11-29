package ctn.stoneadventure.api.tool;

import java.util.Arrays;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class ResourceLocationTool {
   @NotNull
   public static ResourceLocation getResourceLocation(String id) {
      return getResourceLocation(id.split(":"));
   }

   @NotNull
   public static ResourceLocation getResourceLocation(String[] id) {
      if (id.length < 2) {
         throw new IllegalArgumentException("Invalid resource location: " + Arrays.toString((Object[])id));
      } else {
         return ResourceLocation.fromNamespaceAndPath(id[0], id[1]);
      }
   }
}
