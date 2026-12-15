package com.aionemu.gameserver.ai.event.conquestOffering;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对征服供奉活动首领的注册、传送门 ID 和共享奖励流程常量。
 * Verifies registrations, portal IDs and shared flow constants for Conquest Offering event bosses.
 */
class ConquestOfferingBossAiTest {

	private static final Path BASE_PATH = Path.of(
		"src/main/java/com/aionemu/gameserver/ai/event/conquestOffering/AbstractConquestOfferingBossAI2.java");

	@Test
	void bossesKeepTheirRegistrationsAndSecretPortals() throws ReflectiveOperationException {
		assertBoss(ConquestInggisonBossAI2.class, "conquest_inggison", 833018);
		assertBoss(ConquestGelkmarosBossAI2.class, "conquest_gelkmaros", 833021);
		assertEquals(21923, staticField("DEFENSE_SKILL_ID"));
		assertEquals(1, staticField("SKILL_LEVEL"));
		assertEquals(15, staticField("GUIDE_RANGE"));
		assertEquals(15_000, staticField("SECRET_PORTAL_SPAWN_DELAY_MILLIS"));
		assertEquals(300_000, staticField("SECRET_PORTAL_REMOVE_DELAY_MILLIS"));
		assertEquals((byte) 0, staticField("SECRET_PORTAL_HEADING"));
		assertEquals("Conquest_Offering", staticField("GUIDE_HTML"));
	}

	@Test
	void sharedDeathFlowKeepsTheGuideBeforePortalChoice() throws IOException {
		String source = Files.readString(BASE_PATH);
		String death = source.substring(
			source.indexOf("protected void handleDied()"), source.indexOf("private void spawnSecretPortal()"));
		assertTrue(death.indexOf("sendGuide()") < death.indexOf("Rnd.get(2)"));
		assertTrue(death.indexOf("Rnd.get(2)") < death.indexOf("spawnSecretPortal()"));
		assertTrue(death.indexOf("spawnSecretPortal()") < death.indexOf("super.handleDied()"));
	}

	private static void assertBoss(Class<?> type, String registrationName, int portalNpcId)
		throws ReflectiveOperationException {
		assertSame(AbstractConquestOfferingBossAI2.class, type.getSuperclass());
		assertEquals(registrationName, type.getAnnotation(AIName.class).value());
		AbstractConquestOfferingBossAI2 boss =
			(AbstractConquestOfferingBossAI2) type.getDeclaredConstructor().newInstance();
		assertEquals(portalNpcId, boss.secretPortalNpcId());
	}

	private static Object staticField(String name) throws ReflectiveOperationException {
		Field field = AbstractConquestOfferingBossAI2.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}
}
