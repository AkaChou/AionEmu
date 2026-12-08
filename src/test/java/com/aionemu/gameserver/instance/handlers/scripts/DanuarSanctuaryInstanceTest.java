package com.aionemu.gameserver.instance.handlers.scripts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * 核对两版达努亚尔圣所共用的掉落表与各自的完成条件。
 * Verifies the shared Danuar Sanctuary tables and the differing completion rules.
 */
class DanuarSanctuaryInstanceTest {
	private static final Path REGULAR = Path.of(
		"src/main/java/com/aionemu/gameserver/instance/handlers/scripts/DanuarSanctuaryInstance.java");
	private static final Path SEIZED = Path.of(
		"src/main/java/com/aionemu/gameserver/instance/handlers/scripts/SeizedDanuarSanctuaryInstance.java");

	@Test
	void profilesKeepTheirOriginalDropsAndBosses() throws Exception {
		AbstractDanuarSanctuaryInstance.SanctuaryProfile regular = profileOf(new DanuarSanctuaryInstance());
		assertEquals(235600, regular.cannonChiefNpcId());
		assertEquals(235658, regular.bodyguardNpcId());
		assertEquals(List.of(235624, 235625, 235626), regular.bossNpcIds());
		assertEquals(List.of(188052572, 188053998), regular.bossRewardIds());

		AbstractDanuarSanctuaryInstance.SanctuaryProfile seized = profileOf(new SeizedDanuarSanctuaryInstance());
		assertEquals(235574, seized.cannonChiefNpcId());
		assertEquals(235655, seized.bodyguardNpcId());
		assertEquals(List.of(235619, 235620, 235621), seized.bossNpcIds());
		assertEquals(List.of(188053495, 188053083), seized.bossRewardIds());
	}

	@Test
	void seizedMapWaitsForAllThreeBosses() throws IOException {
		String regular = Files.readString(REGULAR);
		String seized = Files.readString(SEIZED);

		assertTrue(regular.contains("spawnExit();"));
		assertFalse(regular.contains("defeatedBossCount"));
		assertTrue(seized.contains("defeatedBossCount"));
		assertTrue(seized.contains("BOSS_NPC_IDS.size()"));
		assertTrue(seized.contains("702658") && seized.contains("702659"));
	}

	private static AbstractDanuarSanctuaryInstance.SanctuaryProfile profileOf(
			AbstractDanuarSanctuaryInstance instance) throws Exception {
		Method method = AbstractDanuarSanctuaryInstance.class.getDeclaredMethod("profile");
		method.setAccessible(true);
		return (AbstractDanuarSanctuaryInstance.SanctuaryProfile) method.invoke(instance);
	}
}
