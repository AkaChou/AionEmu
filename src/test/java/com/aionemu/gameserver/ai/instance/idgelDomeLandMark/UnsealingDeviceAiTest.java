package com.aionemu.gameserver.ai.instance.idgelDomeLandMark;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.ActionItemNpcAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对伊德格尔地标解封装置的双阵营别名、首次使用技能和全部生成配置。
 * Verifies both faction aliases, the first-use behavior and all spawn configurations for the Idgel Dome Land Mark
 * unsealing devices.
 */
class UnsealingDeviceAiTest {

	@Test
	void allDeviceSpawnsStayRegisteredAndConfigured() throws ReflectiveOperationException {
		assertEquals("Unsealing_Device_Elyos, Unsealing_Device_Asmodians",
			UnsealingDeviceAI2.class.getAnnotation(AIName.class).value());
		assertEquals(ActionItemNpcAI2.class, UnsealingDeviceAI2.class.getSuperclass());
		assertFalse(new UnsealingDeviceAI2().isMoveSupported());

		Map<Integer, List<SpawnView>> expected = Map.of(
			806343, List.of(spawn(806327, 264.12469f, 273.46167f, 85.796768f, 77),
				spawn(806279, 264.74783f, 259.22983f, 88.351212f, 200)),
			806344, List.of(spawn(806279, 264.74783f, 259.22983f, 89.924179f, 201),
				spawn(806328, 265.26395f, 245.08080f, 85.796768f, 101)),
			806345, List.of(spawn(806279, 264.74783f, 259.22983f, 91.488808f, 202),
				spawn(806329, 250.50882f, 258.67883f, 85.796768f, 78)),
			806346, List.of(spawn(806330, 278.85132f, 259.72498f, 85.796768f, 103)),
			806375, List.of(spawn(806359, 264.12469f, 273.46167f, 85.796768f, 154),
				spawn(806280, 264.74783f, 259.22983f, 88.351212f, 194)),
			806376, List.of(spawn(806280, 264.74783f, 259.22983f, 89.924179f, 195),
				spawn(806360, 265.26395f, 245.08080f, 85.796768f, 106)),
			806377, List.of(spawn(806280, 264.74783f, 259.22983f, 91.488808f, 196),
				spawn(806361, 250.50882f, 258.67883f, 85.796768f, 153)),
			806378, List.of(spawn(806362, 278.85132f, 259.72498f, 85.796768f, 104)));

		Field field = UnsealingDeviceAI2.class.getDeclaredField("DEVICE_SPAWNS");
		field.setAccessible(true);
		Map<?, ?> deviceSpawns = (Map<?, ?>) field.get(null);
		assertEquals(expected.keySet(), deviceSpawns.keySet());
		for (Map.Entry<Integer, List<SpawnView>> entry : expected.entrySet()) {
			List<?> spawns = (List<?>) deviceSpawns.get(entry.getKey());
			assertEquals(entry.getValue(), spawnViews(spawns));
		}
	}

	private static List<SpawnView> spawnViews(List<?> spawns) throws ReflectiveOperationException {
		List<SpawnView> views = new ArrayList<>();
		for (Object spawn : spawns) {
			views.add(new SpawnView((Integer) property(spawn, "npcId"), (Float) property(spawn, "x"),
				(Float) property(spawn, "y"), (Float) property(spawn, "z"), (Integer) property(spawn, "entityId")));
		}
		return views;
	}

	private static SpawnView spawn(int npcId, float x, float y, float z, int entityId) {
		return new SpawnView(npcId, x, y, z, entityId);
	}

	private static Object property(Object value, String name) throws ReflectiveOperationException {
		Method accessor = value.getClass().getDeclaredMethod(name);
		accessor.setAccessible(true);
		return accessor.invoke(value);
	}

	private record SpawnView(int npcId, float x, float y, float z, int entityId) {
	}
}
