package com.aionemu.gameserver.ai.instance.fissureOfOblivion;

import java.util.List;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 忘却之裂缝第三间房间的等级触发器，按玩家等级刷新暗影 C。
 * Level trigger for the third Fissure of Oblivion room, spawning Shadow C for the player's level.
 */
@AIName("IDTransform_TransRoom_03")
public class TransformRoom03AI2 extends AbstractTransformRoomAI2 {

	private static final int FIRST_LEVEL_NPC_ID = 244454;
	private static final List<SpawnPoint> SHADOW_SPAWNS = List.of(
		new SpawnPoint(384.56375f, 515.2426f, 350.37335f, (byte) 91),
		new SpawnPoint(382.34543f, 513.1757f, 350.37335f, (byte) 0),
		new SpawnPoint(384.6212f, 510.97125f, 350.37335f, (byte) 30),
		new SpawnPoint(386.9315f, 513.2064f, 350.37335f, (byte) 60));

	@Override
	protected int[] despawnNpcIds() {
		return new int[] {245877, 245878, 245879, 245880, 245427, 245428, 245429, 245430};
	}

	@Override
	protected List<RoomSpawn> immediateSpawns() {
		return List.of(
			new RoomSpawn(245404, 385.26727f, 513.22351f, 353.75681f, (byte) 0, 22),
			new RoomSpawn(245404, 385.26727f, 513.22351f, 353.75681f, (byte) 0, 116));
	}

	@Override
	protected List<RoomSpawn> delayedSpawns(int playerLevel) {
		return levelSpawns(FIRST_LEVEL_NPC_ID, playerLevel, SHADOW_SPAWNS);
	}
}
