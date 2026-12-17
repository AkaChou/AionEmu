package com.aionemu.gameserver.instance.handlers.scripts.crucible;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.model.instance.StageType;

/**
 * 核对天界熔炉共享波次转换表覆盖原死亡处理器并保留每轮刷怪配置。
 * Verifies the shared Empyrean Crucible wave table covers the former death handlers and preserves each wave.
 */
class EmpyreanCrucibleWaveTableTest {

	@Test
	void stageOneKeepsBothFactionRoutesAndInstructors() throws ReflectiveOperationException {
		assertStageOneWave(217476, StageType.START_STAGE_1_ROUND_2, 217480);
		assertStageOneWave(217480, StageType.START_STAGE_1_ROUND_3, 205395);
		assertStageOneWave(205395, StageType.START_STAGE_1_ROUND_4, 205399);
		assertWaveTransition(205399, StageType.START_STAGE_1_ROUND_5, new int[] { 205399, 205400, 205401, 205402 },
			spawn(217484, 345.3899f, 349.10034f, 96.09097f, 0, 2_000));
		assertStageOneWave(217485, StageType.START_STAGE_1_ROUND_2, 217489);
		assertStageOneWave(217489, StageType.START_STAGE_1_ROUND_3, 205404);
		assertStageOneWave(205404, StageType.START_STAGE_1_ROUND_4, 205408);
		assertWaveTransition(205408, StageType.START_STAGE_1_ROUND_5, new int[] { 205408, 205409, 205410, 205411 },
			spawn(217493, 345.3899f, 349.10034f, 96.09097f, 0, 2_000));
	}

	@Test
	void spiritWavesKeepAllSpawns() throws ReflectiveOperationException {
		assertWaveTransition(217511, StageType.START_STAGE_3_ROUND_2,
			new int[] { 217511, 217512, 217513, 217514 },
			spawn(217515, 336.32092f, 345.0251f, 96.090935f, 0, 6_000),
			spawn(217516, 347.16144f, 361.89084f, 96.09093f, 0, 6_000),
			spawn(217518, 352.77557f, 360.97845f, 96.09091f, 0, 6_000),
			spawn(217518, 340.2231f, 351.10208f, 96.09098f, 0, 6_000),
			spawn(217517, 354.132f, 337.14255f, 96.09089f, 0, 6_000),
			spawn(217517, 353.7888f, 354.4324f, 96.091064f, 0, 6_000),
			spawn(217516, 350.0108f, 342.09482f, 96.090935f, 0, 6_000),
			spawn(217515, 349.16327f, 335.63864f, 96.09095f, 0, 6_000),
			spawn(217517, 341.23633f, 344.55603f, 96.09096f, 0, 6_000),
			spawn(217518, 354.66513f, 343.31537f, 96.091095f, 0, 6_000),
			spawn(217516, 334.60898f, 352.01447f, 96.09095f, 0, 6_000),
			spawn(217515, 348.87338f, 354.90146f, 96.09096f, 0, 6_000));
		assertWaveTransition(217515, StageType.START_STAGE_3_ROUND_3,
			new int[] { 217515, 217516, 217517, 217518 },
			spawn(217519, 351.08026f, 341.61298f, 96.090935f, 0, 2_000),
			spawn(217521, 333.4532f, 354.7357f, 96.09094f, 0, 2_000),
			spawn(217522, 342.1805f, 360.534f, 96.09092f, 0, 2_000),
			spawn(217520, 334.2686f, 342.60797f, 96.09091f, 0, 2_000),
			spawn(217522, 350.34537f, 356.18558f, 96.09094f, 0, 2_000),
			spawn(217520, 343.7485f, 336.2869f, 96.09092f, 0, 2_000));
		assertWaveTransition(217519, StageType.START_STAGE_3_ROUND_4,
			new int[] { 217519, 217520, 217521, 217522 },
			spawn(217524, 349.66446f, 341.4752f, 96.090965f, 0, 2_000),
			spawn(217525, 338.32742f, 356.29636f, 96.090935f, 0, 2_000),
			spawn(217526, 349.31473f, 358.43762f, 96.09096f, 0, 2_000),
			spawn(217523, 338.73138f, 342.35876f, 96.09094f, 0, 2_000));
		assertWaveTransition(217523, StageType.START_STAGE_3_ROUND_5,
			new int[] { 217523, 217524, 217525, 217526 },
			spawn(217527, 335.37524f, 346.34567f, 96.09094f, 0, 2_000),
			spawn(217528, 335.36105f, 353.16922f, 96.09094f, 0, 2_000));
	}

	@Test
	void laterWavesKeepTheirDelaysAndTransitions() throws ReflectiveOperationException {
		assertWaveTransition(217529, StageType.START_STAGE_5_ROUND_2, new int[] { 217529 },
			spawn(217530, 1263.1987f, 778.4129f, 358.6056f, 30, 4_000),
			spawn(217531, 1260.1381f, 778.84644f, 358.60562f, 30, 4_000),
			spawn(217530, 1257.3065f, 778.35016f, 358.60562f, 30, 4_000));
		assertWaveTransition(217530, StageType.START_STAGE_5_ROUND_3, new int[] { 217530, 217531 },
			spawn(217543, 1260.0372f, 796.80334f, 358.60562f, 30, 4_000));
		assertWaveTransition(217532, StageType.START_STAGE_5_ROUND_5,
			new int[] { 217532, 217533, 217534, 217535, 217536 },
			spawn(217544, 1260.0372f, 796.80334f, 358.60562f, 30, 4_000));
		assertWaveTransition(217600, StageType.START_STAGE_10_ROUND_2,
			new int[] { 217600, 217601, 217602 },
			spawn(217603, 1744.6332f, 1280.0349f, 394.3f, 9, 2_000),
			spawn(217604, 1756.2661f, 1305.561f, 394.3f, 97, 6_000),
			spawn(217605, 1763.1177f, 1268.2404f, 394.3f, 22, 8_000),
			spawn(217606, 1765.2681f, 1306.5621f, 394.3f, 89, 10_000));
		assertWaveTransition(217603, StageType.START_STAGE_10_ROUND_3,
			new int[] { 217603, 217604, 217605, 217606 },
			spawn(700441, 1742.39f, 1289.59f, 394.237f, 9, 2_000),
			spawn(700441, 1782.32f, 1272.74f, 394.237f, 36, 2_000),
			spawn(217607, 1771.2675f, 1304.7964f, 394.3f, 82, 2_000));
	}

	@Test
	void everyTransitionDefeatedNpcHasAHandler() throws ReflectiveOperationException {
		List<?> transitions = (List<?>) constant("WAVE_TRANSITIONS");
		Map<?, ?> handlers = (Map<?, ?>) constant("DEATH_HANDLERS");

		assertEquals(17, transitions.size());
		for (Object transition : transitions) {
			for (int npcId : (int[]) property(transition, "defeatedNpcIds")) {
				assertNotNull(handlers.get(npcId), "Missing death handler for " + npcId);
			}
		}
	}

	private static void assertStageOneWave(int firstDefeated, StageType nextStage, int firstNext)
		throws ReflectiveOperationException {
		assertWaveTransition(firstDefeated, nextStage,
			new int[] { firstDefeated, firstDefeated + 1, firstDefeated + 2, firstDefeated + 3 },
			spawn(firstNext, 336.585f, 341.21777f, 96.090935f, 11, 2_000),
			spawn(firstNext + 1, 333.94592f, 349.2856f, 96.090935f, 119, 3_000),
			spawn(firstNext + 2, 335.89075f, 356.3005f, 96.090935f, 109, 4_000),
			spawn(firstNext + 3, 346.5103f, 336.82236f, 96.090935f, 29, 5_000));
	}

	private static void assertWaveTransition(int firstDefeated, StageType nextStage, int[] defeatedNpcIds,
		SpawnView... expectedSpawns) throws ReflectiveOperationException {
		Object transition = transition(firstDefeated);
		assertArrayEquals(defeatedNpcIds, (int[]) property(transition, "defeatedNpcIds"));
		assertEquals(nextStage, property(transition, "nextStage"));

		List<SpawnView> actual = new ArrayList<>();
		for (Object nextSpawn : (List<?>) property(transition, "nextWave")) {
			actual.add(new SpawnView((Integer) property(nextSpawn, "npcId"), (Float) property(nextSpawn, "x"),
				(Float) property(nextSpawn, "y"), (Float) property(nextSpawn, "z"),
				((Byte) property(nextSpawn, "heading")).intValue(), (Integer) property(nextSpawn, "delayMillis")));
		}
		assertEquals(List.of(expectedSpawns), actual);
	}

	private static Object transition(int firstDefeated) throws ReflectiveOperationException {
		for (Object transition : (List<?>) constant("WAVE_TRANSITIONS")) {
			int[] defeated = (int[]) property(transition, "defeatedNpcIds");
			if (defeated.length > 0 && defeated[0] == firstDefeated) {
				return transition;
			}
		}
		throw new AssertionError("Missing wave transition starting at " + firstDefeated);
	}

	private static Object constant(String name) throws ReflectiveOperationException {
		Field field = EmpyreanCrucibleInstance.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}

	private static Object property(Object target, String name) throws ReflectiveOperationException {
		Method method = target.getClass().getDeclaredMethod(name);
		method.setAccessible(true);
		return method.invoke(target);
	}

	private static SpawnView spawn(int npcId, float x, float y, float z, int heading, int delayMillis) {
		return new SpawnView(npcId, x, y, z, heading, delayMillis);
	}

	private record SpawnView(int npcId, float x, float y, float z, int heading, int delayMillis) {
	}
}
