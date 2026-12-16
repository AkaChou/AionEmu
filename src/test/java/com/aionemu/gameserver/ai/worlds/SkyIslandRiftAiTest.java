package com.aionemu.gameserver.ai.worlds;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;

/**
 * 核对天空岛裂隙传送石的双阵营别名、全部传送目的地和共享常量。
 * Verifies both faction aliases, all teleport destinations and shared constants for the Sky Island Rift stones.
 */
class SkyIslandRiftAiTest {

	@Test
	void allRiftDestinationsStayRegisteredAndConfigured() throws ReflectiveOperationException {
		assertEquals("sky_island_rift_E, sky_island_rift_A",
			SkyIslandRiftAI2.class.getAnnotation(AIName.class).value());
		assertEquals(NpcAI2.class, SkyIslandRiftAI2.class.getSuperclass());

		Map<Integer, DestinationView> expected = Map.ofEntries(
			Map.entry(805897, new DestinationView(210100000, 2317.9f, 2258.29f, 1116.813f, (byte) 108)),
			Map.entry(805898, new DestinationView(210100000, 2642.66f, 2747.09f, 1117.5881f, (byte) 6)),
			Map.entry(805899, new DestinationView(210100000, 2581.79f, 1429.55f, 1116.9115f, (byte) 35)),
			Map.entry(805900, new DestinationView(210100000, 2571.52f, 499.2f, 1116.8452f, (byte) 16)),
			Map.entry(805901, new DestinationView(210100000, 1539.2189f, 311.21225f, 1067.249f, (byte) 8)),
			Map.entry(805902, new DestinationView(210100000, 715.2502f, 966.5452f, 1117.2305f, (byte) 67)),
			Map.entry(805903, new DestinationView(210100000, 305.39f, 435.61f, 1117.0474f, (byte) 4)),
			Map.entry(805904, new DestinationView(210100000, 500.43f, 1683.58f, 1117.03f, (byte) 1)),
			Map.entry(805905, new DestinationView(210100000, 677.18f, 2593.64f, 1116.9187f, (byte) 64)),
			Map.entry(805906, new DestinationView(210100000, 1651.76f, 2645.18f, 1116.8591f, (byte) 117)),
			Map.entry(805862, new DestinationView(220110000, 1971.852f, 1133.1721f, 876.35187f, (byte) 85)),
			Map.entry(805863, new DestinationView(220110000, 2540.828f, 238.66917f, 884.73773f, (byte) 19)),
			Map.entry(805864, new DestinationView(220110000, 2432.7473f, 2032.2451f, 845.83813f, (byte) 107)),
			Map.entry(805865, new DestinationView(220110000, 2230.0217f, 2939.4053f, 930.6146f, (byte) 34)),
			Map.entry(805866, new DestinationView(220110000, 1574.717f, 2993.7537f, 786.12787f, (byte) 110)),
			Map.entry(805867, new DestinationView(220110000, 803.5246f, 2422.3174f, 806.5194f, (byte) 103)),
			Map.entry(805868, new DestinationView(220110000, 218.0479f, 2862.6848f, 847.5248f, (byte) 2)),
			Map.entry(805869, new DestinationView(220110000, 398.20267f, 1621.8885f, 920.9332f, (byte) 114)),
			Map.entry(805870, new DestinationView(220110000, 558.4859f, 557.29987f, 921.48206f, (byte) 50)),
			Map.entry(805871, new DestinationView(220110000, 1678.5807f, 613.7282f, 955.04645f, (byte) 14)));

		Map<?, ?> destinations = (Map<?, ?>) constant("DESTINATIONS");
		assertEquals(expected.keySet(), destinations.keySet());
		for (Map.Entry<Integer, DestinationView> entry : expected.entrySet()) {
			Object destination = destinations.get(entry.getKey());
			DestinationView view = new DestinationView((Integer) property(destination, "worldId"),
				(Float) property(destination, "x"), (Float) property(destination, "y"),
				(Float) property(destination, "z"), (Byte) property(destination, "heading"));
			assertEquals(entry.getValue(), view);
		}
	}

	@Test
	void sharedConstantsStayFixed() throws ReflectiveOperationException {
		assertEquals(1011, constant("OPEN_DIALOG_ID"));
		assertEquals(10000, constant("TELEPORT_DIALOG_ID"));
		assertEquals(0, constant("CLOSE_DIALOG_ID"));
		assertEquals(3_600_000L, constant("LIFETIME_MILLIS"));
	}

	private static Object property(Object value, String name) throws ReflectiveOperationException {
		Method accessor = value.getClass().getDeclaredMethod(name);
		accessor.setAccessible(true);
		return accessor.invoke(value);
	}

	private static Object constant(String name) throws ReflectiveOperationException {
		Field field = SkyIslandRiftAI2.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}

	private record DestinationView(int worldId, float x, float y, float z, byte heading) {
	}
}
