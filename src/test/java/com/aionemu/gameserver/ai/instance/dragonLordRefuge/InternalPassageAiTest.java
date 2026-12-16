package com.aionemu.gameserver.ai.instance.dragonLordRefuge;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对龙主避难所内部通道的两个注册名、有效地图和全部传送点。
 * Verifies both registrations, supported worlds and all teleport points for Dragon Lord Refuge passages.
 */
class InternalPassageAiTest {

	@Test
	void bothPassageGroupsShareTheirRegistrationAndSupportedWorlds() throws ReflectiveOperationException {
		String registrations = InternalPassageAI2.class.getAnnotation(AIName.class).value();
		assertEquals(List.of("internal_passage_in", "internal_passage_out"),
			Arrays.stream(registrations.split(",")).map(String::trim).toList());
		assertEquals(Set.of(300520000, 300630000), constant("SUPPORTED_WORLD_IDS"));
	}

	@Test
	void teleportTableKeepsEveryNpcAndDestination() throws ReflectiveOperationException {
		List<PointView> expected = List.of(
			new PointView(730673, 217.144f, 195.616f, 246.071f, (byte) 0),
			new PointView(730674, 785.866f, 197.713f, 246.071f, (byte) 0),
			new PointView(730675, 217.947f, 832.552f, 246.071f, (byte) 0),
			new PointView(730676, 779.178f, 833.055f, 246.071f, (byte) 0),
			new PointView(730633, 530.0911f, 480.24875f, 417.40436f, (byte) 103),
			new PointView(730634, 477.32306f, 549.42285f, 417.40436f, (byte) 43),
			new PointView(730635, 530.8401f, 549.626f, 417.40436f, (byte) 17),
			new PointView(730636, 504.3792f, 520.4297f, 417.40436f, (byte) 61));

		Map<?, ?> teleportPoints = (Map<?, ?>) constant("TELEPORT_POINTS");
		assertEquals(expected.size(), teleportPoints.size());
		for (PointView point : expected) {
			Object actual = teleportPoints.get(point.npcId());
			assertEquals(point, new PointView(point.npcId(), (Float) property(actual, "x"),
				(Float) property(actual, "y"), (Float) property(actual, "z"),
				(Byte) property(actual, "heading")));
		}
	}

	private static Object property(Object value, String name) throws ReflectiveOperationException {
		Method accessor = value.getClass().getDeclaredMethod(name);
		accessor.setAccessible(true);
		return accessor.invoke(value);
	}

	private static Object constant(String name) throws ReflectiveOperationException {
		Field field = InternalPassageAI2.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}

	private record PointView(int npcId, float x, float y, float z, byte heading) {
	}
}
