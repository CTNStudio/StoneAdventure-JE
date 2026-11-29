package ctn.stoneadventure.common.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record ForgeData(Map<String, Integer> attributes, int expansionTimes, int advancedExpansionTimes, List<String> solidified) {
   public static final ForgeData EMPTY = new ForgeData(Map.of(), 0, 0, List.of());
   public static final Codec<ForgeData> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            Codec.unboundedMap(Codec.STRING, Codec.INT).fieldOf("attributes").forGetter(ForgeData::attributes),
            Codec.INT.fieldOf("expansion_times").forGetter(ForgeData::expansionTimes),
            Codec.INT.fieldOf("advanced_expansion_times").orElse(0).forGetter(ForgeData::advancedExpansionTimes),
            Codec.STRING.listOf().fieldOf("solidified").orElse(List.of()).forGetter(ForgeData::solidified)
         )
         .apply(instance, ForgeData::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, ForgeData> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_INT),
      ForgeData::attributes,
      ByteBufCodecs.VAR_INT,
      ForgeData::expansionTimes,
      ByteBufCodecs.VAR_INT,
      ForgeData::advancedExpansionTimes,
      ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()),
      ForgeData::solidified,
      ForgeData::new
   );

   public int getLevel(String attributeId) {
      return this.attributes.getOrDefault(attributeId, 0);
   }

   public int getUsedSlots() {
      int total = 0;

      for (Entry<String, Integer> entry : this.attributes.entrySet()) {
         if (entry.getValue() > 0) {
            total += this.solidified.contains(entry.getKey()) ? 1 : entry.getValue();
         }
      }

      return total;
   }

   public int getMaxSlots() {
      int normal = 3 + Math.min(this.expansionTimes, 3) * 2;
      int advanced = Math.min(this.advancedExpansionTimes, 1) * 3;
      return normal + advanced;
   }

   public int getSolidifiableMaxSlots() {
      return 3 + Math.min(this.expansionTimes, 3) * 2;
   }

   public ForgeData withLevel(String attributeId, int level) {
      Map<String, Integer> newMap = new HashMap<>(this.attributes);
      newMap.put(attributeId, level);
      return new ForgeData(newMap, this.expansionTimes, this.advancedExpansionTimes, this.solidified);
   }

   public ForgeData withExpansion() {
      return new ForgeData(this.attributes, this.expansionTimes + 1, this.advancedExpansionTimes, this.solidified);
   }

   public ForgeData withAdvancedExpansion() {
      return new ForgeData(this.attributes, this.expansionTimes, this.advancedExpansionTimes + 1, this.solidified);
   }

   public ForgeData withSolidified() {
      List<String> solidifiedList = new ArrayList<>(this.solidified);
      int solidifiableMax = this.getSolidifiableMaxSlots();
      List<String> keys = new ArrayList<>(this.attributes.keySet());
      keys.sort(String::compareTo);
      int originalUsed = 0;

      for (String key : keys) {
         int level = this.attributes.get(key);
         if (level > 0) {
            if (originalUsed + level <= solidifiableMax && !solidifiedList.contains(key)) {
               solidifiedList.add(key);
            }

            originalUsed += level;
         }
      }

      return new ForgeData(this.attributes, this.expansionTimes, this.advancedExpansionTimes, solidifiedList);
   }
}
