package com.aionemu.gameserver.ai.rvr;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.ActionItemNpcAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对 RvR 两阵营探索区域旗帜的注册别名、生成物表和防御据点表。
 * Verifies registration aliases, spawn tables and redoubt tables for both RvR exploration-area flags.
 */
class ExplorationAreaFlagAiTest {

	@Test
	void bothFlagFactionsKeepTheirRegistrationAndSpawnTables() throws ReflectiveOperationException {
		assertEquals("battlefield_trigger_asmodians, battlefield_trigger_elyos",
			ExplorationAreaFlagAI2.class.getAnnotation(AIName.class).value());
		assertEquals(ActionItemNpcAI2.class, ExplorationAreaFlagAI2.class.getSuperclass());

		Map<?, ?> asmodianFlags = (Map<?, ?>) constant("ASMODIAN_FLAGS");
		Map<?, ?> elyosFlags = (Map<?, ?>) constant("ELYOS_FLAGS");
		assertEquals(12, asmodianFlags.size());
		assertEquals(12, elyosFlags.size());
		assertFlag(asmodianFlags.get(805854), 805855, 1279.7623f, 2054.3877f, 182.72609f, 215, null);
		assertFlag(asmodianFlags.get(805924), 805925, 1265.1541f, 2072.4131f, 184.76331f, 211, null);
		assertFlag(asmodianFlags.get(805932), 805933, 1291.6405f, 2098.4895f, 185.14610f, 131, null);
		assertFlag(asmodianFlags.get(805856), 805857, 1767.1818f, 2499.2625f, 212.46266f, 881, null);
		assertFlag(asmodianFlags.get(805926), 805927, 1789.3649f, 2473.3726f, 213.40018f, 860, null);
		assertFlag(asmodianFlags.get(805934), 805935, 1764.2432f, 2447.4143f, 213.45287f, 874, null);
		assertFlag(asmodianFlags.get(805858), 805859, 1525.2533f, 1594.7480f, 202.64267f, 1143, null);
		assertFlag(asmodianFlags.get(805928), 805929, 1550.8925f, 1570.4790f, 201.36314f, 1145, null);
		assertFlag(asmodianFlags.get(805936), 805937, 1553.7285f, 1615.7953f, 203.65607f, 890, null);
		assertFlag(asmodianFlags.get(805860), 805861, 1971.6879f, 1701.5045f, 224.99850f, 220, null);
		assertFlag(asmodianFlags.get(805930), 805931, 2026.8665f, 1712.7850f, 227.54637f, 107, null);
		assertFlag(asmodianFlags.get(805938), 805939, 1962.8475f, 1737.5066f, 224.86259f, 216, null);
		assertFlag(elyosFlags.get(805889), 805890, 1308.3436f, 1031.3064f, 320.10107f, 625, 11);
		assertFlag(elyosFlags.get(805940), 805941, 1256.1188f, 980.66156f, 322.22174f, 500, 12);
		assertFlag(elyosFlags.get(805948), 805949, 1264.2919f, 1046.5237f, 323.42804f, 579, 13);
		assertFlag(elyosFlags.get(805891), 805892, 1706.7684f, 875.67474f, 305.81323f, 1846, 21);
		assertFlag(elyosFlags.get(805942), 805943, 1736.994f, 792.06250f, 309.298130f, 2276, 22);
		assertFlag(elyosFlags.get(805950), 805951, 1755.5957f, 872.9082f, 307.162750f, 494, 23);
		assertFlag(elyosFlags.get(805893), 805894, 1477.2379f, 1783.2937f, 315.10504f, 696, 31);
		assertFlag(elyosFlags.get(805944), 805945, 1533.2758f, 1782.7814f, 313.42178f, 353, 32);
		assertFlag(elyosFlags.get(805952), 805953, 1542.8401f, 1835.7413f, 316.32877f, 47, 33);
		assertFlag(elyosFlags.get(805895), 805896, 1887.7408f, 1454.496f, 291.563420f, 425, 41);
		assertFlag(elyosFlags.get(805946), 805947, 1934.3413f, 1449.7533f, 291.42267f, 427, 42);
		assertFlag(elyosFlags.get(805954), 805955, 1913.5474f, 1388.1427f, 295.92883f, 466, 43);

		Map<?, ?> redoubtSpawns = (Map<?, ?>) constant("REDOUBT_SPAWNS");
		assertEquals(12, redoubtSpawns.size());
		assertRedoubt(redoubtSpawns.get(11), List.of(
			new SpawnView(240579, 1306.3539f, 1028.4309f, 319.90192f, (byte) 73),
			new SpawnView(240580, 1303.2139f, 1032.4003f, 320.0f, (byte) 72),
			new SpawnView(240582, 1303.6835f, 1029.6238f, 319.875f, (byte) 72)));
		assertRedoubt(redoubtSpawns.get(43), List.of(
			new SpawnView(240579, 1912.2007f, 1386.4188f, 295.875f, (byte) 67),
			new SpawnView(240580, 1910.654f, 1390.4042f, 295.875f, (byte) 67),
			new SpawnView(240582, 1909.7693f, 1387.8267f, 295.875f, (byte) 67)));
	}

	@Test
	void sharedConstantsStayFixed() throws ReflectiveOperationException {
		assertEquals(0, constant("DEFENSE_COUNTDOWN_START_MILLIS"));
		assertEquals(300_000, constant("DEFENSE_COUNTDOWN_FIVE_MINUTES_MILLIS"));
		assertEquals(540_000, constant("DEFENSE_COUNTDOWN_ONE_MINUTE_MILLIS"));
		assertEquals(600_000, constant("DEFENSE_ESTABLISHED_MILLIS"));
	}

	private static void assertFlag(Object flag, int spawnedNpcId, float x, float y, float z, int entityId,
		Integer redoubtId) throws ReflectiveOperationException {
		assertEquals(spawnedNpcId, property(flag, "spawnedNpcId"));
		assertEquals(x, property(flag, "x"));
		assertEquals(y, property(flag, "y"));
		assertEquals(z, property(flag, "z"));
		assertEquals(entityId, property(flag, "entityId"));
		assertEquals(redoubtId, property(flag, "redoubtId"));
	}

	private static void assertRedoubt(Object spawns, List<SpawnView> expected) throws ReflectiveOperationException {
		List<?> actual = (List<?>) spawns;
		assertEquals(expected.size(), actual.size());
		for (int index = 0; index < expected.size(); index++) {
			Object spawn = actual.get(index);
			SpawnView expectedSpawn = expected.get(index);
			assertEquals(expectedSpawn.npcId(), property(spawn, "npcId"));
			assertEquals(expectedSpawn.x(), property(spawn, "x"));
			assertEquals(expectedSpawn.y(), property(spawn, "y"));
			assertEquals(expectedSpawn.z(), property(spawn, "z"));
			assertEquals(expectedSpawn.heading(), property(spawn, "heading"));
		}
	}

	private static Object property(Object value, String name) throws ReflectiveOperationException {
		Method accessor = value.getClass().getDeclaredMethod(name);
		accessor.setAccessible(true);
		return accessor.invoke(value);
	}

	private static Object constant(String name) throws ReflectiveOperationException {
		Field field = ExplorationAreaFlagAI2.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}

	private record SpawnView(int npcId, float x, float y, float z, byte heading) {
	}
}
