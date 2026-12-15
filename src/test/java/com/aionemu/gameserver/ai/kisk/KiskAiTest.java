package com.aionemu.gameserver.ai.kisk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.player.Player;

/**
 * 核对普通与隐藏复活石的注册、共享流程和隐藏延迟。
 * Verifies registrations, shared flow and hiding delay for normal and hidden kisks.
 */
class KiskAiTest {

	@Test
	void kisksKeepTheirRegistrationsAndSpecializations() {
		assertKisk(KiskAI2.class, "kisk");
		assertKisk(HiddenKiskAI2.class, "hidden_kisk");
		assertEquals(0, KiskAI2.class.getDeclaredMethods().length);
		List<String> hiddenMethods = Arrays.stream(HiddenKiskAI2.class.getDeclaredMethods())
			.filter(method -> !method.isSynthetic())
			.map(Method::getName)
			.sorted()
			.toList();
		assertEquals(List.of("handleSpawned"), hiddenMethods);
	}

	@Test
	void sharedBaseKeepsItsDialogRangeAndFixedDamage() throws ReflectiveOperationException {
		assertEquals(9, staticField(AbstractKiskAI2.class, "INTERACTION_RANGE"));
		assertEquals(1, staticField(AbstractKiskAI2.class, "FIXED_DAMAGE"));
		assertEquals(180_000, staticField(HiddenKiskAI2.class, "HIDE_DELAY_MILLIS"));
		for (Class<?> kisk : List.of(KiskAI2.class, HiddenKiskAI2.class)) {
			assertThrows(NoSuchMethodException.class,
				() -> kisk.getDeclaredMethod("handleDialogStart", Player.class));
		}
	}

	private static void assertKisk(Class<?> type, String registrationName) {
		assertSame(AbstractKiskAI2.class, type.getSuperclass());
		assertEquals(registrationName, type.getAnnotation(AIName.class).value());
	}

	private static Object staticField(Class<?> type, String name) throws ReflectiveOperationException {
		Field field = type.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}
}
