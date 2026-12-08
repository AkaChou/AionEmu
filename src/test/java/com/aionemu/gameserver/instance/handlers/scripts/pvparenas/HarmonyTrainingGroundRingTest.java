package com.aionemu.gameserver.instance.handlers.scripts.pvparenas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.lang.reflect.Field;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * 核对和谐与团结训练场共享的 36 个飞行环数据。
 * Verifies the 36 flying rings shared by Harmony and Unity Training Grounds.
 */
class HarmonyTrainingGroundRingTest {

	@Test
	void bothTrainingGroundsShareTheRingImplementation() {
		assertSame(AbstractHarmonyTrainingGroundInstance.class, HarmonyTrainingGroundInstance.class.getSuperclass());
		assertSame(AbstractHarmonyTrainingGroundInstance.class, UnityTrainingGroundInstance.class.getSuperclass());
	}

	@Test
	void ringTableKeepsEveryNameAndRewardCoordinate() throws ReflectiveOperationException {
		Field field = AbstractHarmonyTrainingGroundInstance.class.getDeclaredField("TRAINING_RINGS");
		field.setAccessible(true);
		List<?> rings = (List<?>) field.get(null);

		assertEquals(36, rings.size());
		assertRing(rings.get(0), "PVP_ARENA_1", 526.5524f, 1799.9530f, 177.3270f);
		assertRing(rings.get(7), "PVP_ARENA_8", 453.2310f, 1774.9258f, 177.3975f);
		assertRing(rings.get(35), "PVP_ARENA_36", 451.9798f, 1789.6945f, 154.4945f);
	}

	private static void assertRing(Object ring, String name, float x, float y, float z)
		throws ReflectiveOperationException {
		assertEquals(name, invoke(ring, "name"));
		Object point = invoke(ring, "rewardPoint");
		assertEquals(x, invoke(point, "x"));
		assertEquals(y, invoke(point, "y"));
		assertEquals(z, invoke(point, "z"));
	}

	private static Object invoke(Object target, String name) throws ReflectiveOperationException {
		var method = target.getClass().getDeclaredMethod(name);
		method.setAccessible(true);
		return method.invoke(target);
	}
}
