package ctn.stoneadventure.client;

public final class PaleMartyrBindingClientData {
   private static boolean bound;

   private PaleMartyrBindingClientData() {
   }

   public static boolean isBound() {
      return bound;
   }

   public static void setBound(boolean value) {
      bound = value;
   }
}
