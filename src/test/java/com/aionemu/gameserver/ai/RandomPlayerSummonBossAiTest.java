package com.aionemu.gameserver.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.instance.aturamSkyFortress.PopuchinAI2;
import com.aionemu.gameserver.ai.instance.darkPoeta.EnragedInfernoDemonAI2;
import com.aionemu.gameserver.ai.instance.darkPoeta.InfernoDemonAI2;
import com.aionemu.gameserver.ai.instance.esoterrace.DaliaCharlandsAI2;
import com.aionemu.gameserver.ai.instance.fallenPoeta.ArtifactOverlordKrobanAI2;
import com.aionemu.gameserver.ai.instance.illuminaryObelisk.AbstractDynatoumAI2;
import com.aionemu.gameserver.ai.instance.illuminaryObelisk.RemodeledDynatoumAI2;
import com.aionemu.gameserver.ai.instance.illuminaryObelisk.TestWeaponDynatoumAI2;
import com.aionemu.gameserver.ai.instance.rentusBase.CaptainXastaAI2;
import com.aionemu.gameserver.ai.instance.trialsOfEternity.GaneshAI2;

/**
 * 核对炼狱恶魔与两种迪纳图姆复用的阈值、倒计时通告和增援配置。
 * Verifies the shared thresholds, countdown notices and helper configuration of Inferno and Dynatoum variants.
 */
class RandomPlayerSummonBossAiTest {

	@Test
	void variantsKeepTheirSharedBaseAndHealthThresholds() throws ReflectiveOperationException {
		assertEquals(AbstractPeriodicSummonBossAI2.class, InfernoDemonAI2.class.getSuperclass());
		assertEquals(InfernoDemonAI2.class, EnragedInfernoDemonAI2.class.getSuperclass());
		assertEquals(AbstractDynatoumAI2.class, RemodeledDynatoumAI2.class.getSuperclass());
		assertEquals(AbstractDynatoumAI2.class, TestWeaponDynatoumAI2.class.getSuperclass());

		assertEquals(95, invoke(InfernoDemonAI2.class, "phaseHealthPercent"));
		assertEquals(85, invoke(RemodeledDynatoumAI2.class, "phaseHealthPercent"));
		assertTrue((Boolean) invoke(InfernoDemonAI2.class, "resetsFirstAggroOnBackHome"));
		assertTrue((Boolean) invoke(RemodeledDynatoumAI2.class, "resetsFirstAggroOnBackHome"));
	}

	@Test
	void healthThresholdBossesKeepTheirHelperAndSkillConfiguration() throws ReflectiveOperationException {
		assertEquals(AbstractPeriodicSummonBossAI2.class, PopuchinAI2.class.getSuperclass());
		assertEquals(AbstractPeriodicSummonBossAI2.class, DaliaCharlandsAI2.class.getSuperclass());
		assertEquals(AbstractPeriodicSummonBossAI2.class, CaptainXastaAI2.class.getSuperclass());
		assertEquals(AbstractPeriodicSummonBossAI2.class, ArtifactOverlordKrobanAI2.class.getSuperclass());
		assertEquals(AbstractPeriodicSummonBossAI2.class, GaneshAI2.class.getSuperclass());

		assertEquals(90, invoke(PopuchinAI2.class, "phaseHealthPercent"));
		assertEquals(90, invoke(DaliaCharlandsAI2.class, "phaseHealthPercent"));
		assertEquals(90, invoke(CaptainXastaAI2.class, "phaseHealthPercent"));
		assertEquals(95, invoke(ArtifactOverlordKrobanAI2.class, "phaseHealthPercent"));
		assertEquals(90, invoke(GaneshAI2.class, "phaseHealthPercent"));
		assertTrue((Boolean) invoke(PopuchinAI2.class, "resetsFirstAggroOnBackHome"));
		assertTrue((Boolean) invoke(DaliaCharlandsAI2.class, "resetsFirstAggroOnBackHome"));
		assertTrue((Boolean) invoke(CaptainXastaAI2.class, "resetsFirstAggroOnBackHome"));
		assertTrue((Boolean) invoke(ArtifactOverlordKrobanAI2.class, "resetsFirstAggroOnBackHome"));
		assertTrue((Boolean) invoke(GaneshAI2.class, "resetsFirstAggroOnBackHome"));
		assertFalse((Boolean) invoke(CaptainXastaAI2.class, "cancelsPhaseTaskBeforeHelperCleanup"));

		assertEquals(126, constant(PopuchinAI2.class, "CHAMBER_DOOR_ID"));
		assertEquals(217374, constant(PopuchinAI2.class, "GUIDED_BOMB_NPC_ID"));
		assertEquals(217375, constant(PopuchinAI2.class, "THERMO_BOMB_NPC_ID"));
		assertEquals(217650, constant(DaliaCharlandsAI2.class, "WATCHER_NPC_ID"));
		assertEquals(282178, constant(DaliaCharlandsAI2.class, "ALARM_NPC_ID"));
		assertEquals(282604, constant(CaptainXastaAI2.class, "INHIBITOR_SIKAR_NPC_ID"));
		assertEquals(19729, constant(CaptainXastaAI2.class, "MANA_TREATMENT_SKILL_ID"));
		assertEquals(244038, constant(ArtifactOverlordKrobanAI2.class, "SUMMON_NPC_ID"));
		assertEquals(856597, constant(ArtifactOverlordKrobanAI2.class, "SUMMON_MARKER_NPC_ID"));
		assertEquals(246419, constant(GaneshAI2.class, "SUMMON_NPC_ID"));
		assertEquals(List.of(new EnergySpawn(246421, 408.66196f, 1013.1304f, 711.93115f, 177),
			new EnergySpawn(246422, 408.77426f, 1037.3873f, 711.90881f, 179),
			new EnergySpawn(246423, 386.68903f, 1037.3842f, 711.95770f, 181),
			new EnergySpawn(246424, 386.68146f, 1013.2744f, 711.93091f, 183)),
			energySpawns());
	}

	@Test
	void infernoAndDynatoumKeepTheirHelperAndNoticeConfiguration() throws ReflectiveOperationException {
		assertEquals(237374, constant(InfernoDemonAI2.class, "MUTATED_INTRUDER_NPC_ID"));
		assertEquals(237381, constant(InfernoDemonAI2.class, "WARY_INTRUDER_NPC_ID"));
		assertEquals(856597, constant(InfernoDemonAI2.class, "INTRUDER_SUMMON_NPC_ID"));
		assertEquals(19567, constant(InfernoDemonAI2.class, "GRAVITATIONAL_SHIFT_SKILL_ID"));
		assertEquals(46, constant(InfernoDemonAI2.class, "GRAVITATIONAL_SHIFT_SKILL_LEVEL"));
		assertEquals(1000, constant(InfernoDemonAI2.class, "INTRUDER_SPAWN_DELAY_MILLIS"));
		assertEquals(284861, constant(AbstractDynatoumAI2.class, "MAINTENANCE_DEVICE_NPC_ID"));
		assertEquals(List.of(new Notice(1402425, 0), new Notice(1402426, 60000),
			new Notice(1402427, 300000), new Notice(1402428, 360000)),
			countdownNotices(RemodeledDynatoumAI2.class));
		assertEquals(List.of(new Notice(1402143, 0), new Notice(1402144, 60000),
			new Notice(1402145, 300000), new Notice(1402146, 360000)),
			countdownNotices(TestWeaponDynatoumAI2.class));
		assertEquals(360000, invoke(RemodeledDynatoumAI2.class, "detonationDelayMillis"));
		assertEquals(360000, invoke(TestWeaponDynatoumAI2.class, "detonationDelayMillis"));
	}

	private static Object constant(Class<?> type, String name) throws ReflectiveOperationException {
		Field field = type.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}

	private static Object invoke(Class<?> type, String name) throws ReflectiveOperationException {
		Object instance = type.getDeclaredConstructor().newInstance();
		Class<?> declaringType = type;
		while (declaringType != null) {
			try {
				Method method = declaringType.getDeclaredMethod(name);
				method.setAccessible(true);
				return method.invoke(instance);
			} catch (NoSuchMethodException ignored) {
				declaringType = declaringType.getSuperclass();
			}
		}
		throw new NoSuchMethodException(name);
	}

	private static List<Notice> countdownNotices(Class<?> type) throws ReflectiveOperationException {
		List<?> notices = (List<?>) invoke(type, "countdownNotices");
		List<Notice> result = new ArrayList<>();
		for (Object notice : notices) {
			Method messageId = notice.getClass().getDeclaredMethod("messageId");
			Method elapsedMillis = notice.getClass().getDeclaredMethod("elapsedMillis");
			messageId.setAccessible(true);
			elapsedMillis.setAccessible(true);
			result.add(new Notice((Integer) messageId.invoke(notice), (Integer) elapsedMillis.invoke(notice)));
		}
		return result;
	}

	private static List<EnergySpawn> energySpawns() throws ReflectiveOperationException {
		List<?> spawns = (List<?>) constant(GaneshAI2.class, "ENERGY_SPAWNS");
		List<EnergySpawn> result = new ArrayList<>();
		for (Object spawn : spawns) {
			result.add(new EnergySpawn((Integer) access(spawn, "npcId"), (Float) access(spawn, "x"),
				(Float) access(spawn, "y"), (Float) access(spawn, "z"), (Integer) access(spawn, "entityId")));
		}
		return result;
	}

	private static Object access(Object target, String name) throws ReflectiveOperationException {
		Method method = target.getClass().getDeclaredMethod(name);
		method.setAccessible(true);
		return method.invoke(target);
	}

	private record Notice(int messageId, int elapsedMillis) {
	}

	private record EnergySpawn(int npcId, float x, float y, float z, int entityId) {
	}
}
