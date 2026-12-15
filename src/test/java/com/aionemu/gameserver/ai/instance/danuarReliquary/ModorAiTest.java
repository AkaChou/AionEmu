package com.aionemu.gameserver.ai.instance.danuarReliquary;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Method;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.instance.danuarReliquary.AbstractModorAI2.SpawnPoint;
import com.aionemu.gameserver.ai.instance.danuarReliquary.AbstractModorAI2.TeleportPoint;
import com.aionemu.gameserver.ai.instance.infernalDanuarReliquary.CrazedModorAI2;
import com.aionemu.gameserver.ai.instance.infernalDanuarReliquary.VengefulModorAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对丹努亚尔圣物匣六种莫多尔 AI 的阶段阈值、技能、提示、召唤和传送配置。
 * Verifies phase thresholds, skills, notices, summons and teleports across all six Modor AI variants.
 */
class ModorAiTest {

	private static final List<Integer> CURSED_THRESHOLDS = List.of(75, 70, 65, 60, 50);
	private static final List<Integer> ENRAGED_THRESHOLDS =
		List.of(90, 85, 75, 70, 65, 60, 50, 45, 40, 35, 30, 25, 20, 15, 10, 5);

	@Test
	void bossesKeepTheirPhaseThresholdsSkillsAndResetBehavior() throws ReflectiveOperationException {
		List<Variant> variants = List.of(
			new Variant(CursedQueenModorAI2.class, "danuar_reliquary_cursed_queen_modor", CURSED_THRESHOLDS,
				5000, 21229, 0, true, true, false, List.of()),
			new Variant(VengefulModorAI2.class, "vengeful_modor", CURSED_THRESHOLDS,
				5000, 21229, 0, true, false, false, List.of()),
			new Variant(com.aionemu.gameserver.ai.instance.luckyDanuarReliquary.CursedQueenModorAI2.class,
				"cursed_queen_modor", CURSED_THRESHOLDS, 5000, 21229, 1500745, false, false, false, List.of()),
			new Variant(EnragedQueenModorAI2.class, "danuar_reliquary_enraged_queen_modor", ENRAGED_THRESHOLDS,
				4000, 21176, 0, false, true, true, List.of(284659, 284660, 284661, 284662, 284663, 284664)),
			new Variant(CrazedModorAI2.class, "crazed_modor", ENRAGED_THRESHOLDS,
				4000, 21176, 0, false, false, true, List.of(284659, 284660, 284662, 284663, 284664)),
			new Variant(com.aionemu.gameserver.ai.instance.luckyDanuarReliquary.EnragedQueenModorAI2.class,
				"enraged_queen_modor", ENRAGED_THRESHOLDS, 4000, 21176, 1500745, false, false, true,
				List.of(284659, 284660, 284662, 284663, 284664)));

		for (Variant variant : variants) {
			AbstractModorAI2 ai = variant.type().getDeclaredConstructor().newInstance();
			assertEquals(variant.registrationName(), ai.getClass().getAnnotation(AIName.class).value());
			assertEquals(variant.thresholds(), invoke(ai, "healthThresholds"));
			int initialDelayMillis = invoke(ai, "initialSkillDelayMillis");
			int secondarySkillId = invoke(ai, "secondaryPeriodicSkillId");
			int periodicMessageId = invoke(ai, "periodicSkillMessageId");
			assertEquals(variant.initialDelayMillis(), initialDelayMillis);
			assertEquals(variant.secondarySkillId(), secondarySkillId);
			assertEquals(variant.periodicMessageId(), periodicMessageId);
			assertEquals(variant.approachDialogue(), invoke(ai, "playsApproachDialogue"));
			assertEquals(variant.announcesBossReset(), invoke(ai, "announcesBossReset"));
			assertEquals(variant.cancelsSkillTaskOnReset(), invoke(ai, "cancelsSkillTaskOnReset"));
			assertEquals(variant.deathSummonNpcIds(), invoke(ai, "deathSummonNpcIds"));
		}
	}

	@Test
	void sharedTeleportAndSummonTablesStayFixed() {
		assertEquals(2000, AbstractModorAI2.TELEPORT_DELAY_MILLIS);
		assertEquals(4000, AbstractModorAI2.SUMMON_DELAY_MILLIS);
		assertEquals(11000, AbstractModorAI2.ORB_SPAWN_DELAY_MILLIS);
		assertEquals(List.of(
			new TeleportPoint(232.426f, 263.818f, 248.6419f, (byte) 115),
			new TeleportPoint(271.426f, 230.243f, 250.9022f, (byte) 38),
			new TeleportPoint(240.130f, 235.219f, 251.1553f, (byte) 17)),
			AbstractModorAI2.THREE_POINT_TELEPORTS);
		assertEquals(List.of(
			new TeleportPoint(245.426f, 261.818f, 242.1f, (byte) 114),
			new TeleportPoint(251.426f, 247.243f, 242.1f, (byte) 20),
			new TeleportPoint(261.130f, 247.219f, 242.1f, (byte) 40),
			new TeleportPoint(267.426f, 260.243f, 242.1f, (byte) 65),
			new TeleportPoint(256.426f, 269.243f, 242.1f, (byte) 90)),
			AbstractModorAI2.FIVE_POINT_TELEPORTS);
		assertEquals(new TeleportPoint(256.4457f, 257.6867f, 242.30f, (byte) 115),
			AbstractModorAI2.FIXED_TELEPORT_POINT);
		assertEquals(new TeleportPoint(256, 258, 242, (byte) 10), AbstractModorAI2.CENTER_TELEPORT_POINT);
		assertEquals(new TeleportPoint(232, 263, 249, (byte) 115), AbstractModorAI2.FEAR_TELEPORT_POINT);
		assertEquals(new TeleportPoint(284.34036f, 262.9162f, 248.851f, (byte) 63),
			AbstractModorAI2.BODYGUARD_ARRIVAL_POINT);
		assertEquals(new TeleportPoint(284, 262, 249, (byte) 63), AbstractModorAI2.ENRAGED_ARRIVAL_POINT);
		assertEquals(List.of(
			new SpawnPoint(284380, 244.12497f, 276.17401f, 242.625f, (byte) 0),
			new SpawnPoint(284381, 263.12497f, 276.17401f, 242.625f, (byte) 0),
			new SpawnPoint(284382, 253.12497f, 277.17401f, 242.625f, (byte) 0)),
			AbstractCursedModorAI2.BODYGUARD_SPAWNS);
		assertEquals(List.of(new SpawnPoint(284443, 256.45197f, 257.91986f, 241.78688f, (byte) 90)),
			AbstractEnragedModorAI2.ORB_SPAWNS);
		assertEquals(List.of(
			new SpawnPoint(1, 271.12497f, 247.17401f, 242.625f, (byte) 90),
			new SpawnPoint(2, 244.12497f, 245.17401f, 242.625f, (byte) 90),
			new SpawnPoint(3, 243.12497f, 270.17401f, 242.625f, (byte) 90),
			new SpawnPoint(4, 268.12497f, 271.17401f, 242.625f, (byte) 90)),
			AbstractEnragedModorAI2.summonGroup(1, 2, 3, 4));
	}

	@Test
	void enragedVariantsKeepTheirAlternatingSummonGroups() throws ReflectiveOperationException {
		List<List<Integer>> standardGroups = List.of(
			List.of(284659, 284660, 284661, 284662), List.of(284661, 284662, 284663, 284664));
		List<List<Integer>> alternateGroups = List.of(
			List.of(284659, 284660, 284664, 284660), List.of(284663, 284662, 284664, 284663));

		assertSummonGroups(EnragedQueenModorAI2.class, standardGroups);
		assertSummonGroups(CrazedModorAI2.class, alternateGroups);
		assertSummonGroups(com.aionemu.gameserver.ai.instance.luckyDanuarReliquary.EnragedQueenModorAI2.class,
			alternateGroups);
	}

	@Test
	void cursedVariantsKeepTheirSplitBossPositions() throws ReflectiveOperationException {
		assertSplit(com.aionemu.gameserver.ai.instance.luckyDanuarReliquary.CursedQueenModorAI2.class, 231304,
			List.of(
				new SpawnPoint(284383, 255.12497f, 293.17401f, 257.625f, (byte) 22),
				new SpawnPoint(284383, 284.12497f, 262.17401f, 249.625f, (byte) 0),
				new SpawnPoint(284383, 271.12497f, 230.17401f, 251.625f, (byte) 0),
				new SpawnPoint(284383, 240.12497f, 235.17401f, 252.625f, (byte) 0),
				new SpawnPoint(284383, 232.12497f, 263.17401f, 249.625f, (byte) 0)));
		assertSplit(VengefulModorAI2.class, 234690, List.of(
			new SpawnPoint(855244, 255.12497f, 293.17401f, 257.625f, (byte) 22),
			new SpawnPoint(855244, 284.12497f, 262.17401f, 249.625f, (byte) 0),
			new SpawnPoint(855244, 271.12497f, 230.17401f, 251.625f, (byte) 0),
			new SpawnPoint(855244, 240.12497f, 235.17401f, 252.625f, (byte) 0),
			new SpawnPoint(855244, 232.12497f, 263.17401f, 249.625f, (byte) 0)));
		assertSplit(CursedQueenModorAI2.class, 231304, List.of(
			new SpawnPoint(284383, 255.53348f, 293.31943f, 253.80542f, (byte) 89),
			new SpawnPoint(284383, 232.61987f, 263.7199f, 248.63794f, (byte) 114),
			new SpawnPoint(284383, 240.3703f, 235.24257f, 251.1346f, (byte) 18),
			new SpawnPoint(284383, 271.17352f, 230.53893f, 250.95367f, (byte) 42),
			new SpawnPoint(284383, 284.42993f, 262.8276f, 248.76474f, (byte) 63)));
	}

	private static void assertSummonGroups(Class<? extends AbstractEnragedModorAI2> type,
		List<List<Integer>> expectedGroups) throws ReflectiveOperationException {
		AbstractEnragedModorAI2 ai = type.getDeclaredConstructor().newInstance();
		assertEquals(expectedGroups.get(0), npcIds(invoke(ai, "firstSummonGroup")));
		assertEquals(expectedGroups.get(1), npcIds(invoke(ai, "secondSummonGroup")));
	}

	private static void assertSplit(Class<? extends AbstractCursedModorAI2> type, int expectedNpcId,
		List<SpawnPoint> expectedSpawns) throws ReflectiveOperationException {
		AbstractCursedModorAI2 ai = type.getDeclaredConstructor().newInstance();
		int npcId = invoke(ai, "splitBossNpcId");
		assertEquals(expectedNpcId, npcId);
		assertEquals(expectedSpawns, invoke(ai, "splitBossSpawns"));
	}

	private static List<Integer> npcIds(List<SpawnPoint> spawns) {
		return spawns.stream().map(SpawnPoint::npcId).toList();
	}

	private static <T> T invoke(Object target, String methodName) throws ReflectiveOperationException {
		Class<?> type = target.getClass();
		while (type != null) {
			try {
				Method method = type.getDeclaredMethod(methodName);
				method.setAccessible(true);
				@SuppressWarnings("unchecked")
				T result = (T) method.invoke(target);
				return result;
			} catch (NoSuchMethodException ignored) {
				type = type.getSuperclass();
			}
		}
		throw new NoSuchMethodException(methodName);
	}

	private record Variant(Class<? extends AbstractModorAI2> type, String registrationName,
		List<Integer> thresholds, int initialDelayMillis, int secondarySkillId, int periodicMessageId,
		boolean approachDialogue, boolean announcesBossReset, boolean cancelsSkillTaskOnReset,
		List<Integer> deathSummonNpcIds) {
	}
}
