package com.aionemu.gameserver.ai.worlds.enshar;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;

/**
 * 核对恩斯哈尔三座黑暗军团传送门开启者的注册别名、钥匙和传送门配置。
 * Verifies registration aliases, keys and portal configuration for the three Enshar Dark Legion portal openers.
 */
class DarkLegionPortalOpenerAiTest {

	@Test
	void allOpenersStayRegisteredAndConfigured() throws ReflectiveOperationException {
		assertEquals("draidog, grimreoff, negarton",
			DarkLegionPortalOpenerAI2.class.getAnnotation(AIName.class).value());
		assertEquals(NpcAI2.class, DarkLegionPortalOpenerAI2.class.getSuperclass());

		Map<Integer, PortalOpeningView> expected = Map.of(
			804839, new PortalOpeningView(185000233, 1818.7255f, 2550.4365f, 300.012f, (byte) 71),
			804840, new PortalOpeningView(185000234, 1474.6984f, 1796.5096f, 330.69998f, (byte) 103),
			804841, new PortalOpeningView(185000235, 803.0243f, 1260.2048f, 252.79918f, (byte) 63));

		Map<?, ?> openings = (Map<?, ?>) constant("OPENINGS");
		assertEquals(expected.keySet(), openings.keySet());
		for (Map.Entry<Integer, PortalOpeningView> entry : expected.entrySet()) {
			Object opening = openings.get(entry.getKey());
			PortalOpeningView view = new PortalOpeningView((Integer) property(opening, "keyItemId"),
				(Float) property(opening, "x"), (Float) property(opening, "y"), (Float) property(opening, "z"),
				(Byte) property(opening, "heading"));
			assertEquals(entry.getValue(), view);
		}
	}

	@Test
	void sharedConstantsStayFixed() throws ReflectiveOperationException {
		assertEquals(10, constant("KEY_PRESENT_DIALOG_ID"));
		assertEquals(27, constant("KEY_MISSING_DIALOG_ID"));
		assertEquals(10000, constant("OPEN_PORTAL_DIALOG_ID"));
		assertEquals(0, constant("CLOSE_DIALOG_ID"));
		assertEquals(702721, constant("PORTAL_NPC_ID"));
		assertEquals(300_000L, constant("PORTAL_LIFETIME_MILLIS"));
	}

	private static Object property(Object value, String name) throws ReflectiveOperationException {
		Method accessor = value.getClass().getDeclaredMethod(name);
		accessor.setAccessible(true);
		return accessor.invoke(value);
	}

	private static Object constant(String name) throws ReflectiveOperationException {
		Field field = DarkLegionPortalOpenerAI2.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}

	private record PortalOpeningView(int keyItemId, float x, float y, float z, byte heading) {
	}
}
