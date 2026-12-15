package com.aionemu.gameserver.ai.instance.fissureOfOblivion;

import java.util.List;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 忘却之裂缝第四间房间的等级触发器，按玩家等级延迟刷新暗影首领。
 * Level trigger for the fourth Fissure of Oblivion room, spawning the Shadow boss after a delay.
 */
@AIName("IDTransform_TransRoom_04")
public class TransformRoom04AI2 extends AbstractTransformRoomAI2 {

	private static final int FIRST_LEVEL_NPC_ID = 244490;
	private static final List<SpawnPoint> BOSS_SPAWNS = List.of(
		new SpawnPoint(301.1525f, 512.97736f, 350.8281f, (byte) 0));

	@Override
	protected int[] despawnNpcIds() {
		return new int[] {244854, 244855, 244856, 244857, 245885, 245886, 245887, 245888};
	}

	@Override
	protected List<RoomSpawn> immediateSpawns() {
		return List.of(new RoomSpawn(245405, 301.12494f, 513.34650f, 352.99631f, (byte) 0, 33));
	}

	@Override
	protected List<RoomSpawn> delayedSpawns(int playerLevel) {
		return levelSpawns(FIRST_LEVEL_NPC_ID, playerLevel, BOSS_SPAWNS);
	}
}
