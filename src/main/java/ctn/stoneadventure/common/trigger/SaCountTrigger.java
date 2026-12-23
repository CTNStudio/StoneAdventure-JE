package ctn.stoneadventure.common.trigger;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

import static ctn.stoneadventure.StoneAdventure.SA_ID;
import static ctn.stoneadventure.init.SaTriggerTypes.QUEST_COUNT_TRIGGER;

/**
 * 任务计数触发器。
 *
 * <p>原版判据只能表达“一次”行为，任务里的“击杀 50 只”“吃 100 个”需要累计。
 * 该触发器把计数写进玩家持久化数据，键为进度路径，满足次数后才判定完成。</p>
 */
public class SaCountTrigger extends SimpleCriterionTrigger<SaCountTrigger.TriggerInstance> {
	public static final String KILL = "kill";
	public static final String USE  = "use";
	public static final String HIT  = "hit";
	
	private static final String COUNTERS_KEY = SA_ID + ":quest_counters";
	
	@Override
	public @NotNull Codec<TriggerInstance> codec() {
		return TriggerInstance.CODEC;
	}
	
	public void triggerKill(ServerPlayer player, String entityId) {
		fire(player, KILL, entityId, ItemStack.EMPTY);
	}
	
	public void triggerUse(ServerPlayer player, ItemStack stack) {
		if (stack.isEmpty()) {
			return;
		}
		fire(player, USE, itemId(stack), stack);
	}
	
	public void triggerHit(ServerPlayer player, ItemStack stack) {
		if (stack.isEmpty()) {
			return;
		}
		fire(player, HIT, itemId(stack), stack);
	}
	
	private static String itemId(ItemStack stack) {
		return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
	}
	
	private void fire(ServerPlayer player, String type, String targetId, ItemStack stack) {
		this.trigger(player, instance -> {
			if (!instance.type().equals(type)) {
				return false;
			}
			if (!instance.matchesTarget(targetId, stack)) {
				return false;
			}
			return instance.increment(player);
		});
	}
	
	/**
	 * 计数条件。
	 *
	 * @param key    计数键（一般用进度路径）
	 * @param type   {@link #KILL}/{@link #USE}/{@link #HIT}
	 * @param target 目标：实体 id、物品 id，或 {@code #命名空间:标签}
	 * @param count  需要累计的次数
	 */
	public static Criterion<TriggerInstance> count(String key, String type, String target, int count) {
		return QUEST_COUNT_TRIGGER.get().createCriterion(new TriggerInstance(key, type, target, count, Optional.empty()));
	}
	
	public record TriggerInstance(String key, String type, String target, int count,
	                              Optional<ContextAwarePredicate> player) implements SimpleInstance {
		public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(
			instance -> instance.group(
					Codec.STRING.fieldOf("key").forGetter(TriggerInstance::key),
					Codec.STRING.fieldOf("type").forGetter(TriggerInstance::type),
					Codec.STRING.optionalFieldOf("target", "").forGetter(TriggerInstance::target),
					Codec.INT.optionalFieldOf("count", 1).forGetter(TriggerInstance::count),
					EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player))
				.apply(instance, TriggerInstance::new)
		);
		
		@Override
		public @NotNull Optional<ContextAwarePredicate> player() {
			return player;
		}
		
		public boolean matchesTarget(String targetId, ItemStack stack) {
			if (target.startsWith("#")) {
				if (stack.isEmpty()) {
					return false;
				}
				TagKey<Item> tag = TagKey.create(Registries.ITEM, ResourceLocation.parse(target.substring(1)));
				return stack.is(tag);
			}
			return target.equals(targetId);
		}
		
		public boolean increment(ServerPlayer player) {
			CompoundTag data = player.getPersistentData();
			CompoundTag counters = data.contains(COUNTERS_KEY, 10) ? data.getCompound(COUNTERS_KEY) : new CompoundTag();
			int current = counters.getInt(key) + 1;
			counters.putInt(key, current);
			data.put(COUNTERS_KEY, counters);
			return current >= count;
		}
	}
}