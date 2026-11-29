package ctn.stoneadventure.client;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

/** 客户端的石化百分比缓存，按实体 ID 保存，由 SaPetrifySyncPayload 写入。 */
@EventBusSubscriber(modid = SA_ID, value = Dist.CLIENT)
public final class SaPetrifyVisualData {
	private static final Map<Integer, Integer> PERCENT = new ConcurrentHashMap<>();

	private SaPetrifyVisualData() {
	}

	/** 写入某实体的石化百分比，归零时直接移出缓存 */
	public static void set(int entityId, int percent) {
		int value = Mth.clamp(percent, 0, 100);
		if (value <= 0) {
			PERCENT.remove(entityId);
		} else {
			PERCENT.put(entityId, value);
		}
	}

	public static int getPercent(LivingEntity entity) {
		return entity == null ? 0 : PERCENT.getOrDefault(entity.getId(), 0);
	}

	/** 取 0~1 的石化比例 */
	public static float getRatio(LivingEntity entity) {
		return getPercent(entity) / 100.0F;
	}

	/** 清理已经消失的实体，防止实体 id 复用后残留石化外观 */
	public static void retain(Set<Integer> aliveIds) {
		PERCENT.keySet().removeIf(id -> !aliveIds.contains(id));
	}

	@SubscribeEvent
	public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
		PERCENT.clear();
	}

	/** 重生后新旧玩家 ID 都清掉，避免残留的 100% 跟着新角色 */
	@SubscribeEvent
	public static void onClone(ClientPlayerNetworkEvent.Clone event) {
		PERCENT.remove(event.getOldPlayer().getId());
		PERCENT.remove(event.getNewPlayer().getId());
	}
}
