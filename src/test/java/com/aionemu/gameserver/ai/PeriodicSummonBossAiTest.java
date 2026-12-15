package com.aionemu.gameserver.ai;

import com.aionemu.gameserver.ai.beritraInvasion.TumonAI2;
import com.aionemu.gameserver.ai.instance.IDAb1_Heroes.IDAb1_Heroes_Boss_73_AhAI2;
import com.aionemu.gameserver.ai.instance.cradleOfEternity.Fallen_Sea_JotunAI2;
import com.aionemu.gameserver.ai.instance.drakenseerLair.Akhal_The_OracleAI2;
import com.aionemu.gameserver.ai.instance.drakenspireDepths.BeritraAI2;
import com.aionemu.gameserver.ai.instance.draupnirCave.AkhalAI2;
import com.aionemu.gameserver.ai.instance.theobomosLab.CorruptedIfritAI2;
import com.aionemu.gameserver.ai.instance.theobomosTestChamber.DesecratedIfritAI2;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 核对周期召唤首领共用基类的触发阈值、周期与各首领的增援和技能配置。
 * Verifies shared timing and the reinforcement and skill configuration of periodic summon bosses.
 */
class PeriodicSummonBossAiTest {

	@Test
	void sharedSchedulingAndTriggerConstantsStayFixed() throws ReflectiveOperationException {
		assertEquals(95, constant(AbstractPeriodicSummonBossAI2.class, "PHASE_HP_PERCENT"));
		assertEquals(20000, constant(AbstractPeriodicSummonBossAI2.class, "PHASE_INITIAL_DELAY_MILLIS"));
		assertEquals(40000, constant(AbstractPeriodicSummonBossAI2.class, "PHASE_PERIOD_MILLIS"));
		assertEquals(6, constant(AbstractPeriodicSummonBossAI2.class, "MIN_PLAYERS_FOR_RANDOM_SELECTION"));
		assertEquals(3000, constant(AbstractPeriodicSummonBossAI2.class, "HELPER_SPAWN_DELAY_MILLIS"));
	}

	@Test
	void periodicBossesKeepTheirSkillsAndHelpers() throws ReflectiveOperationException {
		for (Class<?> type : new Class<?>[] {TumonAI2.class, IDAb1_Heroes_Boss_73_AhAI2.class,
			BeritraAI2.class, AkhalAI2.class, Akhal_The_OracleAI2.class, Fallen_Sea_JotunAI2.class}) {
			assertEquals(AbstractPeriodicSummonBossAI2.class, type.getSuperclass());
		}
		assertEquals(AbstractIfritAI2.class, DesecratedIfritAI2.class.getSuperclass());
		assertEquals(AbstractIfritAI2.class, CorruptedIfritAI2.class.getSuperclass());

		assertEquals(287261, constant(TumonAI2.class, "CANNON_BALL_NPC_ID"));
		assertArrayEquals(new int[] {248026, 248027, 248028, 248029},
			(int[]) constant(IDAb1_Heroes_Boss_73_AhAI2.class, "SUMMON_NPC_IDS"));
		assertEquals(220426, constant(DesecratedIfritAI2.class, "BOSS_NPC_ID"));
		assertEquals(237251, constant(CorruptedIfritAI2.class, "BOSS_NPC_ID"));
		assertArrayEquals(new int[] {21610, 21611, 21612},
			(int[]) constant(BeritraAI2.class, "SPAWN_SKILL_IDS"));
		assertArrayEquals(new int[] {855444, 855445, 855446},
			(int[]) constant(BeritraAI2.class, "SUMMON_NPC_IDS"));
		assertEquals(22772, constant(AkhalAI2.class, "STONE_SKIN_SKILL_ID"));
		assertArrayEquals(new int[] {220452, 220453},
			(int[]) constant(Akhal_The_OracleAI2.class, "SUMMON_NPC_IDS"));
		assertEquals(220537, constant(Fallen_Sea_JotunAI2.class, "AREA_NPC_ID"));
		assertEquals(220535, constant(Fallen_Sea_JotunAI2.class, "SUMMON_NPC_ID"));
	}

	private static Object constant(Class<?> type, String name) throws ReflectiveOperationException {
		Field field = type.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}
}
