package com.aionemu.gameserver.instance.handlers.scripts;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.world.WorldMapInstance;

/**
 * 核对两版欧比斯碎片的注册、配置表和共享基类所有权。
 * Verifies registrations, configuration tables and shared-base ownership for both Abyssal Splinter maps.
 */
class AbyssalSplinterSharedBaseTest {

	@Test
	void bothMapsKeepTheirInstanceIdsAndProfiles() {
		assertProfile(new AbyssalSplinterInstance(), 300220000,
			new AbstractAbyssalSplinterInstance.EncounterNpcIds(
				216945, 216948, 216949, 216950, 216951, 216952, 216960, 281909),
			new AbstractAbyssalSplinterInstance.TreasureBoxIds(
				700934, 700936, 700935, 700860, 700937, 700938),
			AbstractAbyssalSplinterInstance.PazuzuTreasureOrder.GENESIS_FIRST, true);
		assertProfile(new UnstableAbyssalSplinterInstance(), 300600000,
			new AbstractAbyssalSplinterInstance.EncounterNpcIds(
				219548, 219551, 219552, 219553, 219554, 219555, 219563, 219570),
			new AbstractAbyssalSplinterInstance.TreasureBoxIds(
				701576, 701578, 701577, 701575, 701579, 701580),
			AbstractAbyssalSplinterInstance.PazuzuTreasureOrder.SPECIAL_FIRST, false);
	}

	@Test
	void sharedLifecycleAndRewardMethodsAreDeclaredOnlyByTheBase() throws NoSuchMethodException {
		assertSharedMethod("onInstanceCreate", WorldMapInstance.class);
		assertSharedMethod("onEnterInstance", Player.class);
		assertSharedMethod("onDropRegistered", Npc.class);
		assertSharedMethod("onDie", Npc.class);
		assertSharedMethod("onPlayerLogOut", Player.class);
		assertSharedMethod("onLeaveInstance", Player.class);
		assertSharedMethod("onInstanceDestroy");
	}

	@Test
	void sharedSpawnAndDeathTablesKeepEveryOriginalValue() throws ReflectiveOperationException {
		assertPoints("RUKRIL_TREASURE_BOXES", List.of(
			new BoxView(408.10938f, 650.9015f, 439.28332f, 66),
			new BoxView(402.40375f, 655.55237f, 439.26288f, 33),
			new BoxView(406.74445f, 655.5914f, 439.2548f, 100)));
		assertPoint("RUKRIL_ABYSS_TREASURE_BOX", 404.891f, 650.2943f, 439.2548f, 130);
		assertPoints("KALUVA_TREASURE_BOXES", List.of(
			new BoxView(601.2931f, 584.66705f, 422.9955f, 6),
			new BoxView(597.2156f, 583.95416f, 423.3474f, 66),
			new BoxView(602.9586f, 589.2678f, 422.8296f, 100)));
		assertPoint("KALUVA_ABYSS_TREASURE_BOX", 598.82776f, 588.25946f, 422.7739f, 113);
		assertPoints("PAZUZU_TREASURE_BOXES", List.of(
			new BoxView(651.53204f, 357.085f, 466.1315f, 66),
			new BoxView(647.00446f, 357.2484f, 465.8960f, 0),
			new BoxView(653.8384f, 360.39508f, 466.4391f, 100)));
		assertPoint("PAZUZU_ABYSS_TREASURE_BOX", 649.24286f, 361.33755f, 466.0427f, 33);
		assertPoint("PAZUZU_BONUS_TREASURE_BOX", 661.061f, 357.587f, 465.991f, 100);
		assertPoints("FINAL_TREASURE_BOXES", List.of(
			new BoxView(326.978f, 729.8414f, 197.7078f, 16),
			new BoxView(326.5296f, 735.13324f, 197.6681f, 66),
			new BoxView(329.8462f, 738.41095f, 197.7329f, 3)));
		assertPoint("FINAL_ABYSS_TREASURE_BOX", 330.891f, 733.2943f, 197.6404f, 113);
		assertPoint("SPLINTER_EXIT_POINT", 308.19241f, 756.48370f, 196.75534f, 0);
		assertArrayEquals(new int[] {15, 16, 18, 69}, (int[]) constant("WATCHER_DOOR_IDS"));
		assertArrayEquals(new int[] {1400689, 1400690, 1400691},
			(int[]) constant("HUGE_FRAGMENT_DESTRUCTION_MESSAGE_IDS"));
	}

	private static void assertProfile(AbstractAbyssalSplinterInstance handler, int mapId,
		AbstractAbyssalSplinterInstance.EncounterNpcIds encounterNpcIds,
		AbstractAbyssalSplinterInstance.TreasureBoxIds treasureBoxIds,
		AbstractAbyssalSplinterInstance.PazuzuTreasureOrder pazuzuTreasureOrder,
		boolean spawnsBonusPazuzuTreasureBox) {
		assertEquals(mapId, handler.getClass().getAnnotation(InstanceID.class).value());
		assertEquals(AbstractAbyssalSplinterInstance.class, handler.getClass().getSuperclass());
		assertEquals(new AbstractAbyssalSplinterInstance.SplinterProfile(encounterNpcIds, treasureBoxIds,
			pazuzuTreasureOrder, spawnsBonusPazuzuTreasureBox), handler.profile());
	}

	private static void assertSharedMethod(String name, Class<?>... parameterTypes) throws NoSuchMethodException {
		for (Class<? extends AbstractAbyssalSplinterInstance> type : List.of(
			AbyssalSplinterInstance.class, UnstableAbyssalSplinterInstance.class)) {
			Method method = type.getMethod(name, parameterTypes);
			assertEquals(AbstractAbyssalSplinterInstance.class, method.getDeclaringClass());
		}
	}

	private static void assertPoints(String fieldName, List<BoxView> expected) throws ReflectiveOperationException {
		Object[] points = (Object[]) constant(fieldName);
		assertEquals(expected.size(), points.length);
		for (int index = 0; index < expected.size(); index++) {
			assertEquals(expected.get(index), view(points[index]));
		}
	}

	private static void assertPoint(String fieldName, float x, float y, float z, int heading)
		throws ReflectiveOperationException {
		assertEquals(new BoxView(x, y, z, heading), view(constant(fieldName)));
	}

	private static Object constant(String name) throws ReflectiveOperationException {
		Field field = AbstractAbyssalSplinterInstance.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}

	private static BoxView view(Object point) throws ReflectiveOperationException {
		return new BoxView((Float) property(point, "x"), (Float) property(point, "y"),
			(Float) property(point, "z"), Byte.toUnsignedInt((Byte) property(point, "heading")));
	}

	private static Object property(Object value, String name) throws ReflectiveOperationException {
		Method accessor = value.getClass().getDeclaredMethod(name);
		accessor.setAccessible(true);
		return accessor.invoke(value);
	}

	private record BoxView(float x, float y, float z, int heading) {
	}
}
