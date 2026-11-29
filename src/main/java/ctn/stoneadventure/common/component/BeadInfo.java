package ctn.stoneadventure.common.component;

public record BeadInfo(String attributeId, String scope) {
   public static final String SCOPE_WEAPON = "weapon";
   public static final String SCOPE_ARMOR = "armor";
   public static final String SCOPE_HAMMER = "hammer";
   public static final String SCOPE_HEAD = "head";
   public static final String SCOPE_SWORD = "sword";
   public static final String SCOPE_LEGS = "legs";
   public static final String SCOPE_FEET = "feet";
   public static final String SCOPE_CHEST = "chest";
   public static final String SCOPE_SWORD_AND_AXE = "sword_and_axe";
}
