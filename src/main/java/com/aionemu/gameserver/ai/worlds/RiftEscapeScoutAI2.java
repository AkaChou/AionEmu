package com.aionemu.gameserver.ai.worlds;

import java.util.Map;

import com.aionemu.commons.utils.Rnd;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.services.NpcShoutsService;
import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * 伊鲁玛与诺斯沃德共用的侦察兵呼喊、随机方向裂隙生成和定时清理流程。
 * Shared scout shouts, random-direction rift spawning and timed cleanup flow for Iluma and Norsvold.
 */
@AIName("tunes_of_splendor_scout, archon_shadow_scout")
public class RiftEscapeScoutAI2 extends NpcAI2 {

	private static final int OWNER_LIFETIME_MILLIS = 10_000;
	private static final int RIFT_SPAWN_DELAY_MILLIS = 2_500;
	private static final int RIFT_DESPAWN_DELAY_MILLIS = 12_500;
	private static final int FIRST_SHOUT_DELAY_MILLIS = 5_000;
	private static final int SECOND_SHOUT_DELAY_MILLIS = 8_000;
	private static final int FIRST_SHOUT_MESSAGE_ID = 1501533;
	private static final int SECOND_SHOUT_MESSAGE_ID = 1501532;
	private static final int MIN_RANDOM_DIRECTION = 1;
	private static final int MAX_RANDOM_DIRECTION = 3;

	private static final Map<Integer, Integer> RIFT_NPC_IDS = Map.of(
		806236, 701132,
		806237, 701131);

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		Integer riftNpcId = RIFT_NPC_IDS.get(getNpcId());
		if (riftNpcId == null) {
			return;
		}
		ThreadPoolManager.getInstance().schedule(() -> AI2Actions.deleteOwner(RiftEscapeScoutAI2.this),
			OWNER_LIFETIME_MILLIS);
		ThreadPoolManager.getInstance().schedule(() -> spawnRiftEscape(riftNpcId), RIFT_SPAWN_DELAY_MILLIS);
		ThreadPoolManager.getInstance().schedule(() -> despawnNpc(riftNpcId), RIFT_DESPAWN_DELAY_MILLIS);
		sendMsg(FIRST_SHOUT_MESSAGE_ID, getObjectId(), FIRST_SHOUT_DELAY_MILLIS);
		sendMsg(SECOND_SHOUT_MESSAGE_ID, getObjectId(), SECOND_SHOUT_DELAY_MILLIS);
	}

	private void spawnRiftEscape(int npcId) {
		spawnAtRandomDirection(npcId, Rnd.get(MIN_RANDOM_DIRECTION, MAX_RANDOM_DIRECTION));
	}

	private void sendMsg(int messageId, int objectId, int delayMillis) {
		NpcShoutsService.getInstance().sendMsg(getPosition().getWorldMapInstance(), messageId, objectId, false, 0,
			delayMillis);
	}
}
