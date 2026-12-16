package com.aionemu.gameserver.ai.instance.dredgionDefense;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对红鬃防御战十座风道控制器的注册别名、世界配置和共享常量。
 * Verifies registration aliases, world configuration and shared constants for the ten Dredgion Defense
 * windstream controllers.
 */
class WindStreamAiTest {

	@Test
	void allWindStreamControllersStayRegisteredAndConfigured() throws ReflectiveOperationException {
		String registrations = WindStreamAI2.class.getAnnotation(AIName.class).value();
		assertEquals(List.of("WindStream_01_Da", "WindStream_01_Li", "WindStream_02_Da", "WindStream_02_Li",
				"WindStream_03_Da", "WindStream_03_Li", "WindStream_04_Da", "WindStream_04_Li",
				"WindStream_05_Da", "WindStream_05_Li"),
			Arrays.stream(registrations.split(",")).map(String::trim).toList());

		Map<Integer, ProfileView> expected = Map.of(
			220974, new ProfileView(302300000, 1275.5642f, 1408.0000f, 208.47737f, 367, 1270),
			220968, new ProfileView(302200000, 1519.9136f, 1559.5645f, 573.25140f, 360, 563),
			220975, new ProfileView(302300000, 1328.5240f, 1360.0000f, 208.47737f, 368, 1271),
			220969, new ProfileView(302200000, 1570.5824f, 1537.7861f, 573.25537f, 361, 658),
			220976, new ProfileView(302300000, 1306.0000f, 1319.3477f, 204.75140f, 370, 1282),
			220971, new ProfileView(302200000, 1520.0000f, 1463.0000f, 573.25000f, 363, 744),
			220977, new ProfileView(302300000, 1223.5588f, 1358.0000f, 208.47737f, 366, 1283),
			220972, new ProfileView(302200000, 1455.0000f, 1511.5394f, 573.43011f, 359, 749),
			220981, new ProfileView(302300000, 1245.9900f, 1319.3500f, 204.75000f, 369, 1284),
			220973, new ProfileView(302200000, 1569.3729f, 1484.9878f, 573.33221f, 362, 762));

		Map<?, ?> profiles = (Map<?, ?>) constant("PROFILES");
		assertEquals(expected.keySet(), profiles.keySet());
		for (Map.Entry<Integer, ProfileView> entry : expected.entrySet()) {
			assertEquals(entry.getValue(), profileView(profiles.get(entry.getKey())));
		}
	}

	@Test
	void sharedConstantsStayFixed() throws ReflectiveOperationException {
		assertEquals(220970, constant("WINDSTREAM_NPC_ID"));
		assertEquals(1, constant("WINDSTREAM_TYPE"));
		assertEquals(0, constant("WINDSTREAM_STATE_CLOSED"));
		assertEquals(1, constant("WINDSTREAM_STATE_OPEN"));
		assertEquals(1, constant("INITIAL_SPAWN_INSTANCE_ID"));
		assertEquals(5_000L, constant("SWITCH_DELAY_MILLIS"));
	}

	private static ProfileView profileView(Object profile) throws ReflectiveOperationException {
		return new ProfileView((Integer) property(profile, "worldId"), (Float) property(profile, "x"),
			(Float) property(profile, "y"), (Float) property(profile, "z"), (Integer) property(profile, "windId"),
			(Integer) property(profile, "entityId"));
	}

	private static Object property(Object value, String name) throws ReflectiveOperationException {
		Method accessor = value.getClass().getDeclaredMethod(name);
		accessor.setAccessible(true);
		return accessor.invoke(value);
	}

	private static Object constant(String name) throws ReflectiveOperationException {
		Field field = WindStreamAI2.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}

	private record ProfileView(int worldId, float x, float y, float z, int windId, int entityId) {
	}
}
