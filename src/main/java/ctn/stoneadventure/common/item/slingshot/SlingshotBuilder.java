package ctn.stoneadventure.common.item.slingshot;

public final class SlingshotBuilder {
   int chargingTime = 20;
   float damageMultiplier = 1.0F;
   float damageBonus = 0.0F;
   float speedBonus = 0.0F;

   public SlingshotBuilder chargingTime(int chargingTime) {
      this.chargingTime = chargingTime;
      return this;
   }

   public SlingshotBuilder damageMultiplier(float damageMultiplier) {
      this.damageMultiplier = damageMultiplier;
      return this;
   }

   public SlingshotBuilder speedBonus(float speedBonus) {
      this.speedBonus = speedBonus;
      return this;
   }

   public SlingshotBuilder damageBonus(float damageBonus) {
      this.damageBonus = damageBonus;
      return this;
   }
}
