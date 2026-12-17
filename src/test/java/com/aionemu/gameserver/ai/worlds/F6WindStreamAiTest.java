package com.aionemu.gameserver.ai.worlds;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.worlds.iluma.LF6_WindStreamAI2;
import com.aionemu.gameserver.ai.worlds.norsvold.DF6_WindStreamAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对伊鲁玛与诺斯沃德 F6 风道控制器的注册名、共享流程和原始配置。
 * Verifies Iluma and Norsvold F6 windstream controller registrations, shared flow and original setups.
 */
class F6WindStreamAiTest {

	@Test
	void bothZonesKeepRegistrationAndShareRuntimeFlow() {
		assertEquals(AbstractF6WindStreamAI2.class, LF6_WindStreamAI2.class.getSuperclass());
		assertEquals(AbstractF6WindStreamAI2.class, DF6_WindStreamAI2.class.getSuperclass());
		assertEquals("LF6_WindStream", LF6_WindStreamAI2.class.getAnnotation(AIName.class).value());
		assertEquals("DF6_WindStream", DF6_WindStreamAI2.class.getAnnotation(AIName.class).value());
		assertTrue(Arrays.stream(AbstractF6WindStreamAI2.class.getDeclaredMethods())
			.anyMatch(method -> method.getName().equals("announceWindStream")));
		assertEquals(1, Arrays.stream(LF6_WindStreamAI2.class.getDeclaredMethods())
			.filter(method -> method.getName().equals("afterStartScheduled")).count());
	}

	@Test
	void bothZonesKeepTheirOriginalSpawnAndReplacementCoordinates() throws ReflectiveOperationException {
		assertSetup(LF6_WindStreamAI2.class, 210100000, 857862, 857863, 1494.05f, 1411.85f, 335.94f, 1494.4084f,
			1411.7194f, 331.51108f, 1281, 302);
		assertSetup(DF6_WindStreamAI2.class, 220110000, 857864, 857865, 1661.18f, 1956.75f, 197.8f, 1661.0259f,
			1956.8621f, 200.32886f, 2449, 301);
	}

	private static void assertSetup(Class<?> controller, int worldId, int oldNpcId, int spawnedNpcId, float spawnedX,
		float spawnedY, float spawnedZ, float replacementX, float replacementY, float replacementZ, int entityId,
		int windStreamId) throws ReflectiveOperationException {
		Field field = controller.getDeclaredField("SETUP");
		field.setAccessible(true);
		Object setup = field.get(null);

		assertEquals(worldId, property(setup, "worldId"));
		assertEquals(oldNpcId, property(setup, "oldNpcId"));
		assertEquals(spawnedNpcId, property(setup, "spawnedNpcId"));
		assertEquals(spawnedX, property(setup, "spawnedX"));
		assertEquals(spawnedY, property(setup, "spawnedY"));
		assertEquals(spawnedZ, property(setup, "spawnedZ"));
		assertEquals(replacementX, property(setup, "replacementX"));
		assertEquals(replacementY, property(setup, "replacementY"));
		assertEquals(replacementZ, property(setup, "replacementZ"));
		assertEquals(entityId, property(setup, "entityId"));
		assertEquals(windStreamId, property(setup, "windStreamId"));
	}

	private static Object property(Object target, String name) throws ReflectiveOperationException {
		Method method = target.getClass().getDeclaredMethod(name);
		method.setAccessible(true);
		return method.invoke(target);
	}
}
