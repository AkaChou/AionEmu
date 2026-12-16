package com.aionemu.gameserver.ai.worlds;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.worlds.pandaemonium.OublietteAI2;
import com.aionemu.gameserver.ai.worlds.sanctum.LatriAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.Race;

/**
 * 核对秘密图书馆传送 NPC 的对话目标、阵营、任务和目的地配置。
 * Verifies dialog target, race, quest and destination settings for Secret Library teleport NPCs.
 */
class SecretLibraryTeleportAiTest {

	@Test
	void oublietteTeleportsAsmodianPlayersAfterSecretLibraryQuest() throws ReflectiveOperationException {
		assertNpc(OublietteAI2.class, "Oubliette", 204267, Race.ASMODIANS, 2938,
			new Destination(120010000, 1403.8525f, 1063.2379f, 206.02371f, (byte) 89));
	}

	@Test
	void latriTeleportsElyosPlayersAfterSecretLibraryQuest() throws ReflectiveOperationException {
		assertNpc(LatriAI2.class, "Latri", 203894, Race.ELYOS, 1926,
			new Destination(110010000, 2034.6422f, 1473.8812f, 592.22534f, (byte) 1));
	}

	private static <T extends AbstractSecretLibraryTeleportAI2> void assertNpc(Class<T> type,
		String registrationName, int dialogNpcId, Race requiredRace, int requiredQuestId, Destination destination)
		throws ReflectiveOperationException {
		T ai = type.getDeclaredConstructor().newInstance();
		assertEquals(AbstractSecretLibraryTeleportAI2.class, type.getSuperclass());
		assertEquals(registrationName, type.getAnnotation(AIName.class).value());
		assertEquals(dialogNpcId, ai.dialogNpcId());
		assertEquals(requiredRace, ai.requiredRace());
		assertEquals(requiredQuestId, ai.requiredQuestId());
		assertEquals(destination, Destination.from(ai.destination()));
	}

	private record Destination(int worldId, float x, float y, float z, byte heading) {

		private static Destination from(AbstractSecretLibraryTeleportAI2.TeleportPoint point) {
			return new Destination(point.worldId(), point.x(), point.y(), point.z(), point.heading());
		}
	}
}
