package com.aionemu.gameserver.ai.instance.pvpArenas;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Set;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对 PvP 竞技场祝福与诅咒遗物的注册名和重新刷新 NPC 集合。
 * Verifies registration names and respawn NPC sets for blessed and cursed PvP arena relics.
 */
class RelicsAiTest {

	@Test
	void blessedRelicsKeepTheirRespawnNpcIds() throws ReflectiveOperationException {
		assertNpc(BlessedRelicsAI2.class, "blessed_relics", Set.of(701173, 701187, 701201, 701834));
	}

	@Test
	void cursedRelicsKeepTheirRespawnNpcIds() throws ReflectiveOperationException {
		assertNpc(CursedRelicsAI2.class, "cursed_relics", Set.of(701174, 701188, 701202, 701835));
	}

	private static <T extends AbstractRelicsAI2> void assertNpc(Class<T> type, String registrationName,
		Set<Integer> respawnNpcIds) throws ReflectiveOperationException {
		T ai = type.getDeclaredConstructor().newInstance();
		assertEquals(AbstractRelicsAI2.class, type.getSuperclass());
		assertEquals(registrationName, type.getAnnotation(AIName.class).value());
		assertEquals(respawnNpcIds, ai.respawnNpcIds());
	}
}
