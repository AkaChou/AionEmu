package com.aionemu.gameserver.ai.instance.fissureOfOblivion;

import java.util.List;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 忘却之裂缝第一间房间的等级触发器，按玩家等级刷新暗影 A。
 * Level trigger for the first Fissure of Oblivion room, spawning Shadow A for the player's level.
 */
@AIName("IDTransform_TransRoom_01")
public class TransformRoom01AI2 extends AbstractTransformRoomAI2 {

	private static final int FIRST_LEVEL_NPC_ID = 244454;
	private static final List<SpawnPoint> SHADOW_SPAWNS = List.of(
		new SpawnPoint(758.6982f, 516.9711f, 339.81848f, (byte) 100),
		new SpawnPoint(763.16156f, 510.3873f, 339.81848f, (byte) 41),
		new SpawnPoint(764.7666f, 516.008f, 339.81848f, (byte) 71),
		new SpawnPoint(757.1974f, 511.36588f, 339.81848f, (byte) 11));

	@Override
	protected int[] despawnNpcIds() {
		return new int[] {245869, 245870, 245871, 245872, 245419, 245420, 245421, 245422};
	}

	@Override
	protected List<RoomSpawn> immediateSpawns() {
		return List.of(
			new RoomSpawn(245402, 762.08215f, 514.16248f, 346.31735f, (byte) 0, 18),
			new RoomSpawn(245402, 762.08215f, 514.16248f, 346.31735f, (byte) 0, 107));
	}

	@Override
	protected List<RoomSpawn> delayedSpawns(int playerLevel) {
		return levelSpawns(FIRST_LEVEL_NPC_ID, playerLevel, SHADOW_SPAWNS);
	}
}
