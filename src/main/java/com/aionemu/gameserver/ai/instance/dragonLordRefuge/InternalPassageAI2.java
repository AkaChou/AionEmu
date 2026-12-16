package com.aionemu.gameserver.ai.instance.dragonLordRefuge;

import java.util.Map;
import java.util.Set;

import com.aionemu.gameserver.ai.ActionItemNpcAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.services.teleport.TeleportService2;

/**
 * 龙主避难所内外两组合并后的内部通道传送配置。
 * Shared internal passage teleport configuration for both Dragon Lord Refuge passage groups.
 */
@AIName("internal_passage_in, internal_passage_out")
public class InternalPassageAI2 extends ActionItemNpcAI2 {

	private static final Set<Integer> SUPPORTED_WORLD_IDS = Set.of(300520000, 300630000);
	private static final Map<Integer, TeleportPoint> TELEPORT_POINTS = Map.ofEntries(
		Map.entry(730673, new TeleportPoint(217.144f, 195.616f, 246.071f, (byte) 0)),
		Map.entry(730674, new TeleportPoint(785.866f, 197.713f, 246.071f, (byte) 0)),
		Map.entry(730675, new TeleportPoint(217.947f, 832.552f, 246.071f, (byte) 0)),
		Map.entry(730676, new TeleportPoint(779.178f, 833.055f, 246.071f, (byte) 0)),
		Map.entry(730633, new TeleportPoint(530.0911f, 480.24875f, 417.40436f, (byte) 103)),
		Map.entry(730634, new TeleportPoint(477.32306f, 549.42285f, 417.40436f, (byte) 43)),
		Map.entry(730635, new TeleportPoint(530.8401f, 549.626f, 417.40436f, (byte) 17)),
		Map.entry(730636, new TeleportPoint(504.3792f, 520.4297f, 417.40436f, (byte) 61)));

	@Override
	protected void handleUseItemFinish(Player player) {
		TeleportPoint point = TELEPORT_POINTS.get(getNpcId());
		if (point == null) {
			return;
		}
		int worldId = player.getWorldId();
		if (!SUPPORTED_WORLD_IDS.contains(worldId)) {
			return;
		}
		TeleportService2.teleportTo(player, worldId, point.x(), point.y(), point.z(), point.heading());
	}

	private record TeleportPoint(float x, float y, float z, byte heading) {
	}
}
