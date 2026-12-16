package com.aionemu.gameserver.ai.instance.dredgionDefense;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.lang.reflect.Field;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对红鬃防御战四座炮塔的注册名、冷却剂、目标、炮塔 NPC 和共用攻击节奏。
 * Verifies registration names, coolant, targets, tower NPCs and shared attack cadence for all four defense towers.
 */
class DredgionDefenseTowerAiTest {

	@Test
	void towersKeepTheirRegistrationAndEntityConfiguration() {
		assertTower(new SanctumDefenseTower1AI2(), "Defence_Tower_Of_Sanctum_1", 185000284, 220966, 220816);
		assertTower(new SanctumDefenseTower2AI2(), "Defence_Tower_Of_Sanctum_2", 185000284, 220967, 221137);
		assertTower(new PandaemoniumDefenseTower1AI2(), "Defence_Tower_Of_Pandaemonium_1",
			185000285, 220966, 220818);
		assertTower(new PandaemoniumDefenseTower2AI2(), "Defence_Tower_Of_Pandaemonium_2",
			185000285, 220967, 221139);
	}

	@Test
	void sharedAttackAndAnnouncementConstantsStayFixed() throws ReflectiveOperationException {
		assertEquals(4_000, constant("ATTACK_INITIAL_DELAY_MILLIS"));
		assertEquals(10_000, constant("ATTACK_PERIOD_MILLIS"));
		assertEquals(300_000, constant("OVERHEAT_DELAY_MILLIS"));
		assertEquals(18311, constant("TURRET_ATTACK_SKILL_ID"));
		assertEquals(1403692, constant("COOLANT_REQUIRED_MESSAGE_ID"));
		assertEquals(1403951, constant("TURRET_COOLED_MESSAGE_ID"));
		assertEquals(1403709, constant("TURRET_ATTACKED_MESSAGE_ID"));
		assertEquals(1403710, constant("TURRET_DESTROYED_MESSAGE_ID"));
		assertEquals(1403947, constant("TURRET_OVERHEATED_MESSAGE_ID"));
	}

	private static void assertTower(AbstractDredgionDefenseTowerAI2 tower, String registrationName,
		int coolantItemId, int targetNpcId, int towerNpcId) {
		assertEquals(AbstractDredgionDefenseTowerAI2.class, tower.getClass().getSuperclass());
		assertEquals(registrationName, tower.getClass().getAnnotation(AIName.class).value());
		assertEquals(coolantItemId, tower.coolantItemId());
		assertEquals(targetNpcId, tower.targetNpcId());
		assertEquals(towerNpcId, tower.towerNpcId());
		assertFalse(tower.isMoveSupported());
	}

	private static Object constant(String name) throws ReflectiveOperationException {
		Field field = AbstractDredgionDefenseTowerAI2.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}
}
