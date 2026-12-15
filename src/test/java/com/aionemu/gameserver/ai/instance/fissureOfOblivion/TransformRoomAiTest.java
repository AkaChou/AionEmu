package com.aionemu.gameserver.ai.instance.fissureOfOblivion;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.instance.fissureOfOblivion.AbstractTransformRoomAI2.RoomSpawn;
import com.aionemu.gameserver.ai.instance.fissureOfOblivion.AbstractTransformRoomAI2.SpawnPoint;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对忘却之裂缝四间房间的注册名、清理列表、控制器与按等级刷怪配置。
 * Verifies registration names, cleanup lists, controllers and level-based spawns for all four Fissure
 * of Oblivion rooms.
 */
class TransformRoomAiTest {

	private static final int FIRST_PLAYER_LEVEL = 66;
	private static final int LAST_PLAYER_LEVEL = 75;
	private static final int LEVEL_NPC_STEP = 41;

	private static final List<RoomConfig> ROOMS = List.of(
		new RoomConfig(TransformRoom01AI2.class, "IDTransform_TransRoom_01",
			new int[] {245869, 245870, 245871, 245872, 245419, 245420, 245421, 245422},
			List.of(
				new RoomSpawn(245402, 762.08215f, 514.16248f, 346.31735f, (byte) 0, 18),
				new RoomSpawn(245402, 762.08215f, 514.16248f, 346.31735f, (byte) 0, 107)),
			244454,
			List.of(
				new SpawnPoint(758.6982f, 516.9711f, 339.81848f, (byte) 100),
				new SpawnPoint(763.16156f, 510.3873f, 339.81848f, (byte) 41),
				new SpawnPoint(764.7666f, 516.008f, 339.81848f, (byte) 71),
				new SpawnPoint(757.1974f, 511.36588f, 339.81848f, (byte) 11))),
		new RoomConfig(TransformRoom02AI2.class, "IDTransform_TransRoom_02",
			new int[] {245873, 245874, 245875, 245876, 245423, 245424, 245425, 245426},
			List.of(
				new RoomSpawn(245403, 610.10956f, 602.11737f, 362.29523f, (byte) 0, 15),
				new RoomSpawn(245403, 610.10956f, 602.11737f, 362.29523f, (byte) 0, 111)),
			244454,
			List.of(
				new SpawnPoint(609.6464f, 607.68384f, 354.69708f, (byte) 90),
				new SpawnPoint(609.82184f, 597.31396f, 354.69708f, (byte) 30),
				new SpawnPoint(615.1253f, 602.52295f, 354.69708f, (byte) 59),
				new SpawnPoint(604.41425f, 602.0602f, 354.69708f, (byte) 1))),
		new RoomConfig(TransformRoom03AI2.class, "IDTransform_TransRoom_03",
			new int[] {245877, 245878, 245879, 245880, 245427, 245428, 245429, 245430},
			List.of(
				new RoomSpawn(245404, 385.26727f, 513.22351f, 353.75681f, (byte) 0, 22),
				new RoomSpawn(245404, 385.26727f, 513.22351f, 353.75681f, (byte) 0, 116)),
			244454,
			List.of(
				new SpawnPoint(384.56375f, 515.2426f, 350.37335f, (byte) 91),
				new SpawnPoint(382.34543f, 513.1757f, 350.37335f, (byte) 0),
				new SpawnPoint(384.6212f, 510.97125f, 350.37335f, (byte) 30),
				new SpawnPoint(386.9315f, 513.2064f, 350.37335f, (byte) 60))),
		new RoomConfig(TransformRoom04AI2.class, "IDTransform_TransRoom_04",
			new int[] {244854, 244855, 244856, 244857, 245885, 245886, 245887, 245888},
			List.of(new RoomSpawn(245405, 301.12494f, 513.34650f, 352.99631f, (byte) 0, 33)),
			244490,
			List.of(new SpawnPoint(301.1525f, 512.97736f, 350.8281f, (byte) 0))));

	@Test
	void roomsKeepTheirRegistrationCleanupControllersAndLevelSpawns() throws ReflectiveOperationException {
		for (RoomConfig config : ROOMS) {
			AbstractTransformRoomAI2 room = config.type().getDeclaredConstructor().newInstance();
			assertSame(AbstractTransformRoomAI2.class, config.type().getSuperclass());
			assertEquals(config.registrationName(), config.type().getAnnotation(AIName.class).value());
			assertArrayEquals(config.despawnNpcIds(), room.despawnNpcIds());
			assertEquals(config.immediateSpawns(), room.immediateSpawns());
			for (int level = FIRST_PLAYER_LEVEL; level <= LAST_PLAYER_LEVEL; level++) {
				assertEquals(config.expectedDelayedSpawns(level), room.delayedSpawns(level));
			}
		}
	}

	private record RoomConfig(Class<? extends AbstractTransformRoomAI2> type, String registrationName,
		int[] despawnNpcIds, List<RoomSpawn> immediateSpawns, int firstLevelNpcId,
		List<SpawnPoint> delayedPoints) {

		List<RoomSpawn> expectedDelayedSpawns(int playerLevel) {
			int baseNpcId = firstLevelNpcId + (playerLevel - FIRST_PLAYER_LEVEL) * LEVEL_NPC_STEP;
			return IntStream.range(0, delayedPoints.size())
				.mapToObj(index -> {
					SpawnPoint point = delayedPoints.get(index);
					return new RoomSpawn(baseNpcId + index, point.x(), point.y(), point.z(), point.heading(), 0);
				})
				.toList();
		}
	}
}
