package com.aionemu.gameserver.ai.instance.fissureOfOblivion;

import java.util.List;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 忘却之裂缝第二间房间的等级触发器，按玩家等级刷新暗影 B。
 * Level trigger for the second Fissure of Oblivion room, spawning Shadow B for the player's level.
 */
@AIName("IDTransform_TransRoom_02")
public class TransformRoom02AI2 extends AbstractTransformRoomAI2 {

	private static final int FIRST_LEVEL_NPC_ID = 244454;
	private static final List<SpawnPoint> SHADOW_SPAWNS = List.of(
		new SpawnPoint(609.6464f, 607.68384f, 354.69708f, (byte) 90),
		new SpawnPoint(609.82184f, 597.31396f, 354.69708f, (byte) 30),
		new SpawnPoint(615.1253f, 602.52295f, 354.69708f, (byte) 59),
		new SpawnPoint(604.41425f, 602.0602f, 354.69708f, (byte) 1));

	@Override
	protected int[] despawnNpcIds() {
		return new int[] {245873, 245874, 245875, 245876, 245423, 245424, 245425, 245426};
	}

	@Override
	protected List<RoomSpawn> immediateSpawns() {
		return List.of(
			new RoomSpawn(245403, 610.10956f, 602.11737f, 362.29523f, (byte) 0, 15),
			new RoomSpawn(245403, 610.10956f, 602.11737f, 362.29523f, (byte) 0, 111));
	}

	@Override
	protected List<RoomSpawn> delayedSpawns(int playerLevel) {
		return levelSpawns(FIRST_LEVEL_NPC_ID, playerLevel, SHADOW_SPAWNS);
	}
}
