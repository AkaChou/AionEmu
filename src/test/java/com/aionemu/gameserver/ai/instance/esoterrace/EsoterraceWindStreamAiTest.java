package com.aionemu.gameserver.ai.instance.esoterrace;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;

/**
 * 核对埃索塔拉克四座风道控制器的注册别名、风道状态表和共享坐标。
 * Verifies registration aliases, windstream state tables and shared coordinates for the four Esoterrace windstream
 * controllers.
 */
class EsoterraceWindStreamAiTest {

	@Test
	void allControllersKeepTheirRegistrationAndConfiguration() throws ReflectiveOperationException {
		String registrations = EsoterraceWindStreamAI2.class.getAnnotation(AIName.class).value();
		assertEquals(List.of("Esoterrace_WindStream_1", "Esoterrace_WindStream_2", "Esoterrace_WindStream_3",
				"Esoterrace_WindStream_4"),
			Arrays.stream(registrations.split(",")).map(String::trim).toList());
		assertEquals(NpcAI2.class, EsoterraceWindStreamAI2.class.getSuperclass());

		Map<?, ?> profiles = (Map<?, ?>) constant("PROFILES");
		assertEquals(4, profiles.size());
		assertProfile(profiles.get(703052), 703053, 160, 1);
		assertProfile(profiles.get(703054), 703055, 159, 0);
		assertProfile(profiles.get(703056), 703057, 161, 1);
		assertProfile(profiles.get(703058), 703059, 160, 0);
	}

	@Test
	void sharedConstantsStayFixed() throws ReflectiveOperationException {
		assertEquals(300250000, constant("WORLD_ID"));
		assertEquals(392.27563f, constant("X_COORD"));
		assertEquals(543.89026f, constant("Y_COORD"));
		assertEquals(318.3265f, constant("Z_COORD"));
		assertEquals((byte) 18, constant("HEADING"));
		assertEquals(1, constant("SPAWN_INSTANCE_ID"));
		assertEquals(1, constant("ANNOUNCE_TYPE"));
		assertEquals(0, constant("INITIAL_STATE"));
		assertEquals(5_000, constant("SWITCH_DELAY_MILLIS"));
	}

	private static void assertProfile(Object profile, int spawnedNpcId, int windId, int activeState)
		throws ReflectiveOperationException {
		assertNotNull(profile);
		assertEquals(spawnedNpcId, property(profile, "spawnedNpcId"));
		assertEquals(windId, property(profile, "windId"));
		assertEquals(activeState, property(profile, "activeState"));
	}

	private static Object property(Object value, String name) throws ReflectiveOperationException {
		Method accessor = value.getClass().getDeclaredMethod(name);
		accessor.setAccessible(true);
		return accessor.invoke(value);
	}

	private static Object constant(String name) throws ReflectiveOperationException {
		Field field = EsoterraceWindStreamAI2.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}
}
