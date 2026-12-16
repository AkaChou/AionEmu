package com.aionemu.gameserver.ai.instance.bastionOfSouls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对灵魂堡垒两位队长的注册、保护目标、波次数据和共用行为常量。
 * Verifies registrations, protected targets, wave tables and shared behavior constants for both Bastion captains.
 */
class DetachmentCaptainAiTest {

	@Test
	void captainsKeepTheirRegistrationsAndProtectedTargets() {
		assertCaptain(new DetachmentCaptainBastielAI2(), "Bastiel_Terrarium", 806702);
		assertCaptain(new DetachmentCaptainBastikanAI2(), "Vatiskhan_Terrarium", 806703);
		for (Class<?> type : List.of(DetachmentCaptainBastielAI2.class, DetachmentCaptainBastikanAI2.class)) {
			List<String> methods = Arrays.stream(type.getDeclaredMethods())
				.filter(method -> !method.isSynthetic())
				.map(Method::getName)
				.toList();
			assertEquals(List.of("invulnerableCaptainNpcId"), methods);
			assertThrows(NoSuchFieldException.class, () -> type.getDeclaredField("isInstanceDestroyed"));
		}
		assertEquals(0, Arrays.stream(AbstractDetachmentCaptainAI2.class.getDeclaredMethods())
			.filter(method -> method.getName().equals("onInstanceDestroy"))
			.count());
	}

	@Test
	void sharedDialogProtectionAndWaveConstantsStayFixed() throws ReflectiveOperationException {
		assertEquals(66, constant("MINIMUM_DIALOG_LEVEL"));
		assertEquals(1011, constant("OPEN_DIALOG_ID"));
		assertEquals(10_000, constant("BATTLE_DIALOG_ID"));
		assertEquals(0, constant("CLOSE_DIALOG_ID"));
		assertEquals(50, constant("INVULNERABILITY_RANGE"));
		assertEquals(5, constant("CAPTAIN_START_HP_PERCENT"));
		assertEquals(1, constant("WALKING_STATE"));
		assertEquals(1_000, constant("FIRST_WAVE_DELAY_MILLIS"));
		assertEquals(30_000, constant("SECOND_WAVE_DELAY_MILLIS"));
		assertEquals(238.8924f, (Float) constant("PURSUIT_TARGET_X"));
		assertEquals(748.75555f, (Float) constant("PURSUIT_TARGET_Y"));
		assertEquals(421.254f, (Float) constant("PURSUIT_TARGET_Z"));
	}

	@Test
	void waveTableKeepsAllSpawnsAndOrder() throws ReflectiveOperationException {
		List<WaveView> expected = List.of(
			new WaveView(246520, 260.62317f, 753.64874f, 421.74033f, (byte) 67),
			new WaveView(246521, 229.63022f, 773.9174f, 421.83142f, (byte) 94),
			new WaveView(246522, 220.49199f, 743.5425f, 421.625f, (byte) 14),
			new WaveView(246523, 244.47363f, 733.99384f, 421.38748f, (byte) 33));

		assertEquals(expected, waveSpawns());
	}

	private static void assertCaptain(AbstractDetachmentCaptainAI2 captain, String registrationName,
		int protectedCaptainNpcId) {
		assertSame(AbstractDetachmentCaptainAI2.class, captain.getClass().getSuperclass());
		assertEquals(registrationName, captain.getClass().getAnnotation(AIName.class).value());
		assertEquals(protectedCaptainNpcId, captain.invulnerableCaptainNpcId());
	}

	private static List<WaveView> waveSpawns() throws ReflectiveOperationException {
		Field field = AbstractDetachmentCaptainAI2.class.getDeclaredField("WAVE_SPAWNS");
		field.setAccessible(true);
		List<?> entries = (List<?>) field.get(null);
		List<WaveView> views = new ArrayList<>();
		for (Object entry : entries) {
			views.add(new WaveView((Integer) property(entry, "npcId"), (Float) property(entry, "x"),
				(Float) property(entry, "y"), (Float) property(entry, "z"),
				(Byte) property(entry, "heading")));
		}
		return views;
	}

	private static Object property(Object value, String name) throws ReflectiveOperationException {
		Method accessor = value.getClass().getDeclaredMethod(name);
		accessor.setAccessible(true);
		return accessor.invoke(value);
	}

	private static Object constant(String name) throws ReflectiveOperationException {
		Field field = AbstractDetachmentCaptainAI2.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}

	private record WaveView(int npcId, float x, float y, float z, byte heading) {
	}
}
