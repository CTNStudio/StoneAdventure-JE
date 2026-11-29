package ctn.stoneadventure.datagen.tool;

import java.util.LinkedHashMap;
import java.util.Map;

public class TextureMapBuilder {
   private static final String EMPTY_STRING = "";
   private static final float ROUNDING_FACTOR = 100.0F;
   private final Map<Float, String> textureMap;
   private final int maxCount;
   private final float correct;

   public TextureMapBuilder() {
      this(64);
   }

   public TextureMapBuilder(int maxCount) {
      if (maxCount <= 0) {
         throw new IllegalArgumentException("maxCount must be greater than 0");
      } else {
         this.textureMap = new LinkedHashMap<>();
         float correctValue = 1.0F;
         int i = 0;

         for (int j = String.valueOf(maxCount).length(); i < j; i++) {
            correctValue *= 0.1F;
         }

         this.correct = correctValue;

         for (int ix = 0; ix < maxCount; ix++) {
            this.textureMap.put(round(ix * correctValue), "");
         }

         this.maxCount = maxCount;
      }
   }

   public static float round(float value) {
      return Math.round(value * 100.0F) / 100.0F;
   }

   public TextureMapBuilder sharing(String[] names) {
      this.validateNamesArray(names);
      int count = (int)round((float)this.maxCount / names.length);
      if (count == 0) {
         count = 1;
      }

      int i = 0;
      int j = 0;

      for (int k = 0; i < this.maxCount; k++) {
         String name = names[j];
         if (k == count && i > 0) {
            j = Math.min(j + 1, names.length - 1);
            k = 0;
         }

         this.textureMap.put(round(i * this.correct), name);
         i++;
      }

      return this;
   }

   private void validateNamesArray(String[] names) {
      if (names == null || names.length == 0) {
         throw new IllegalArgumentException("names array cannot be null or empty");
      }
   }

   public TextureMapBuilder sharing(int sharingCount) {
      return this.sharingInternal("", sharingCount);
   }

   private TextureMapBuilder sharingInternal(String prefix, int sharingCount) {
      this.validateSharingCount(sharingCount);
      int count = Math.max(1, Math.round((float)this.maxCount / sharingCount));
      int i = 0;
      int j = 0;

      for (int k = 0; i < this.maxCount; k++) {
         if (k == count && i > 0) {
            j = Math.min(j + 1, sharingCount - 1);
            k = 0;
         }

         String name = j != 0 ? prefix + j : "";
         this.textureMap.put(round(i * this.correct), name);
         i++;
      }

      return this;
   }

   private void validateSharingCount(int sharingCount) {
      if (sharingCount <= 0) {
         throw new IllegalArgumentException("sharingCount must be greater than 0");
      }
   }

   public TextureMapBuilder sharing(String additional, int sharingCount) {
      if (additional == null) {
         additional = "";
      }

      return this.sharingInternal(additional, sharingCount);
   }

   public TextureMapBuilder sharingWithoutHeadAndTail(String[] names) {
      this.validateNamesArray(names);
      return this.maxCount <= 2 ? this : this.sharing(1, this.maxCount - 2, names);
   }

   public TextureMapBuilder sharing(int startIndex, int endIndex, String[] names) {
      this.validateNamesArray(names);
      this.validateIndexRange(startIndex, endIndex);
      int range = endIndex - startIndex + 1;
      int count = Math.max(1, Math.round((float)range / names.length));
      int i = startIndex;
      int j = 1;

      for (int k = 0; i <= endIndex; k++) {
         String name = names[j];
         if (k == count) {
            j++;
            k = 0;
         }

         this.textureMap.put(round(i * this.correct), name);
         i++;
      }

      return this;
   }

   private void validateIndexRange(int startIndex, int endIndex) {
      if (startIndex < 0 || endIndex >= this.maxCount || startIndex > endIndex) {
         throw new IllegalArgumentException("startIndex and endIndex must be valid range");
      }
   }

   public TextureMapBuilder sharingWithoutHeadAndTail(int sharingCount) {
      return this.sharingWithoutHeadAndTail("", sharingCount);
   }

   public TextureMapBuilder sharingWithoutHeadAndTail(String additional, int sharingCount) {
      if (additional == null) {
         additional = "";
      }

      return this.maxCount <= 2 ? this : this.sharing(1, this.maxCount - 2, additional, sharingCount);
   }

   public TextureMapBuilder sharing(int startIndex, int endIndex, String additional, int sharingCount) {
      if (additional == null) {
         additional = "";
      }

      return this.sharingInternal(startIndex, endIndex, additional, sharingCount);
   }

   private TextureMapBuilder sharingInternal(int startIndex, int endIndex, String prefix, int groupCount) {
      this.validateSharingCount(groupCount);
      this.validateIndexRange(startIndex, endIndex);
      int range = endIndex - startIndex + 1;
      int count = Math.max(1, Math.round((float)range / groupCount));
      int i = startIndex;
      int j = 1;

      for (int k = 0; i <= endIndex; k++) {
         if (k == count) {
            j++;
            k = 0;
         }

         String name = prefix + j;
         this.textureMap.put(round(i * this.correct), name);
         i++;
      }

      return this;
   }

   public TextureMapBuilder sharing(int startIndex, int endIndex, int sharingCount) {
      return this.sharingInternal(startIndex, endIndex, "", sharingCount);
   }

   public TextureMapBuilder head(String name) {
      this.textureMap.put(0.0F, name);
      return this;
   }

   public TextureMapBuilder tail(String name) {
      this.textureMap.put(round((this.maxCount - 1) * this.correct), name);
      return this;
   }

   public TextureMapBuilder set(float index1, float index2, String name) {
      if (index1 > index2) {
         float temp = index1;
         index1 = index2;
         index2 = temp;
      }

      int start = Math.round(index1 / this.correct);
      int end = Math.round(index2 / this.correct);

      for (int i = start; i < end; i++) {
         this.textureMap.put(round(i * this.correct), name);
      }

      return this;
   }

   public TextureMapBuilder set(int index, String name) {
      if (index < 0) {
         throw new IllegalArgumentException("index must be greater than or equal to 0");
      } else {
         return this.set(round(index * this.correct), name);
      }
   }

   public TextureMapBuilder set(float index, String name) {
      this.textureMap.put(index, name);
      return this;
   }

   public Map<Float, String> builder() {
      return this.textureMap;
   }
}
