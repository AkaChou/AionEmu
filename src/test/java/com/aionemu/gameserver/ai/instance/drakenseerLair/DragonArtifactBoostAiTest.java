package com.aionemu.gameserver.ai.instance.drakenseerLair;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对龙识者巢穴三座神器强化装置的注册别名、血量阶段、刷新点和冲锋数据。
 * Verifies registration aliases, health phases, spawns and rush data for all three Drakenseer Lair artifact boosts.
 */
class DragonArtifactBoostAiTest {

	@Test
	void allBoostConfigurationsStayBoundToTheirNpcIds() throws ReflectiveOperationException {
		String registrations = DragonArtifactBoostAI2.class.getAnnotation(AIName.class).value();
		assertEquals(List.of("IDF6_Dragon_Artifact_Boost_A", "IDF6_Dragon_Artifact_Boost_B",
				"IDF6_Dragon_Artifact_Boost_C"),
			Arrays.stream(registrations.split(",")).map(String::trim).toList());
		assertEquals(Map.of(99, 1, 80, 2, 60, 3, 40, 4, 8, 5), constant("PHASE_BY_HP_PERCENT"));

		List<ProfileView> expected = List.of(
			new ProfileView(857974,
				new SpawnView(238.9179f, 292.35995f, 318.56708f, (byte) 111),
				new SpawnView(243.8898f, 288.99213f, 318.18826f, (byte) 115),
				new MoveView(272.1099f, 271.96097f, 318.85516f),
				List.of(220432, 220433, 220432, 220434, 220435, 220438)),
			new ProfileView(857975,
				new SpawnView(271.6446f, 200.95601f, 318.28824f, (byte) 18),
				new SpawnView(274.73267f, 204.81718f, 318.10443f, (byte) 18),
				new MoveView(292.63412f, 227.10744f, 318.7312f),
				List.of(220432, 220433, 220432, 220435, 220436, 220439)),
			new ProfileView(857976,
				new SpawnView(335.19684f, 323.7957f, 319.2191f, (byte) 82),
				new SpawnView(333.3891f, 319.6643f, 318.8283f, (byte) 82),
				new MoveView(312.16144f, 285.48962f, 318.85556f),
				List.of(220432, 220433, 220432, 220435, 220436, 220440)));

		for (ProfileView profile : expected) {
			assertEquals(profile, profileView(profile.npcId()));
		}
	}

	@Test
	void sharedAnnouncementAndPhaseConstantsStayFixed() throws ReflectiveOperationException {
		assertEquals(703159, constant("SHIELD_GATE_NPC_ID"));
		assertEquals(1, constant("WALKING_STATE"));
		assertEquals(0, constant("SHIELD_ANNOUNCEMENT_DELAY_MILLIS"));
		assertEquals(10_000, constant("FIRST_SHOUT_DELAY_MILLIS"));
		assertEquals(20_000, constant("SECOND_SHOUT_DELAY_MILLIS"));
		assertEquals(30_000, constant("THIRD_SHOUT_DELAY_MILLIS"));
		assertEquals(1402785, constant("FIRST_SHOUT_MESSAGE_ID"));
		assertEquals(1402833, constant("SECOND_SHOUT_MESSAGE_ID"));
		assertEquals(1402834, constant("THIRD_SHOUT_MESSAGE_ID"));
	}

	private static ProfileView profileView(int npcId) throws ReflectiveOperationException {
		Map<?, ?> profiles = (Map<?, ?>) constant("PROFILES");
		Object profile = profiles.get(npcId);
		return new ProfileView(npcId, spawnView(property(profile, "gateSpawn")),
			spawnView(property(profile, "reinforcementSpawn")), moveView(property(profile, "moveTarget")),
			integerList(property(profile, "reinforcementNpcIds")));
	}

	private static List<Integer> integerList(Object value) {
		return ((List<?>) value).stream().map(Integer.class::cast).toList();
	}

	private static SpawnView spawnView(Object spawn) throws ReflectiveOperationException {
		return new SpawnView((Float) property(spawn, "x"), (Float) property(spawn, "y"),
			(Float) property(spawn, "z"), (Byte) property(spawn, "heading"));
	}

	private static MoveView moveView(Object move) throws ReflectiveOperationException {
		return new MoveView((Float) property(move, "x"), (Float) property(move, "y"), (Float) property(move, "z"));
	}

	private static Object property(Object value, String name) throws ReflectiveOperationException {
		Method accessor = value.getClass().getDeclaredMethod(name);
		accessor.setAccessible(true);
		return accessor.invoke(value);
	}

	private static Object constant(String name) throws ReflectiveOperationException {
		Field field = DragonArtifactBoostAI2.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}

	private record ProfileView(int npcId, SpawnView gateSpawn, SpawnView reinforcementSpawn,
		MoveView moveTarget, List<Integer> reinforcementNpcIds) {
	}

	private record SpawnView(float x, float y, float z, byte heading) {
	}

	private record MoveView(float x, float y, float z) {
	}
}
