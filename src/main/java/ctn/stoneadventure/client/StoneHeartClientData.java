package ctn.stoneadventure.client;

public class StoneHeartClientData {
   private static float value = 0.0F;
   private static float max = 0.0F;

   public static float get() {
      return value;
   }

   public static void set(float v) {
      value = v;
   }

   public static float getMax() {
      return max;
   }

   public static void setMax(float v) {
      max = v;
   }
}
