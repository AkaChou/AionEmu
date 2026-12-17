package com.aionemu.gameserver.ai.worlds.inggison;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对 Inggison 风道首领 AI 的注册名、六个风箱站点和实体配置。
 * Verifies the Inggison Boss Windstream AI registration, six wind-box sites and entity IDs.
 */
class BossWindstreamAiTest {

	@Test
	void keepsRegistrationAndRemovesTheUnusedObjectMap() throws ReflectiveOperationException {
		assertEquals(AggressiveNpcAI2.class, Boss_WindstreamAI2.class.getSuperclass());
		assertEquals("boss_windstream", Boss_WindstreamAI2.class.getAnnotation(AIName.class).value());
		assertFalse(Arrays.stream(Boss_WindstreamAI2.class.getDeclaredFields())
			.anyMatch(field -> field.getName().equals("objects")));
		assertEquals(6, spawnMap().size());
	}

	@Test
	void keepsAllSixWindBoxCoordinatesAndEntityIds() throws ReflectiveOperationException {
		Map<?, ?> spawns = spawnMap();

		assertSpawn(spawns.get(215584), 338.26440f, 573.72168f, 458.27939f, 755);
		assertSpawn(spawns.get(216849), 2602.6992f, 1526.0367f, 258.13651f, 754);
		assertSpawn(spawns.get(216848), 1745.8660f, 1716.3790f, 226.37808f, 1039);
		assertSpawn(spawns.get(217071), 2288.1091f, 1067.0475f, 285.73407f, 2311);
		assertSpawn(spawns.get(217072), 1660.0439f, 928.57129f, 404.99213f, 2292);
		assertSpawn(spawns.get(216846), 1719.2194f, 2301.7344f, 318.70938f, 1821);
	}

	private static void assertSpawn(Object spawn, float x, float y, float z, int entityId)
		throws ReflectiveOperationException {
		assertEquals(x, property(spawn, "x"));
		assertEquals(y, property(spawn, "y"));
		assertEquals(z, property(spawn, "z"));
		assertEquals(entityId, property(spawn, "entityId"));
	}

	private static Map<?, ?> spawnMap() throws ReflectiveOperationException {
		Field field = Boss_WindstreamAI2.class.getDeclaredField("WIND_BOX_SPAWNS");
		field.setAccessible(true);
		return (Map<?, ?>) field.get(null);
	}

	private static Object property(Object target, String name) throws ReflectiveOperationException {
		Method method = target.getClass().getDeclaredMethod(name);
		method.setAccessible(true);
		return method.invoke(target);
	}
}
