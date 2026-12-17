package com.aionemu.gameserver.instance.handlers.scripts.pvparenas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.Npc;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.instancereward.HarmonyArenaReward;
import com.aionemu.gameserver.model.instance.instancereward.PvPArenaReward;
import com.aionemu.gameserver.model.instance.playerreward.PvPArenaPlayerReward;
import com.aionemu.gameserver.world.WorldMapInstance;

/**
 * 核对 PvP 与和谐竞技场共用生命周期，并保留各自的计分落点。
 * Verifies PvP and Harmony arenas share their lifecycle while keeping separate score targets.
 */
class PvPArenaSharedFlowTest {
	private static final Path ARENAS =
		Path.of("src/main/java/com/aionemu/gameserver/instance/handlers/scripts/pvparenas");
	private static final Path SHARED = ARENAS.resolve("AbstractPvPArenaInstance.java");
	private static final Path HARMONY = ARENAS.resolve("HarmonyArenaInstance.java");
	private static final Path PVP = ARENAS.resolve("PvPArenaInstance.java");

	@Test
	void bothArenaFamiliesUseTheSharedLifecycleBase() throws ReflectiveOperationException {
		assertSame(AbstractPvPArenaInstance.class, HarmonyArenaInstance.class.getSuperclass());
		assertSame(AbstractPvPArenaInstance.class, PvPArenaInstance.class.getSuperclass());
		assertSharedLifecycleIsNotRedeclared(HarmonyArenaInstance.class);
		assertSharedLifecycleIsNotRedeclared(PvPArenaInstance.class);
		assertNotNull(HarmonyArenaInstance.class.getDeclaredMethod("changeZoneFor", Player.class));
		assertNotNull(PvPArenaInstance.class.getDeclaredMethod("changeZoneFor", Player.class));
		assertNotNull(HarmonyArenaInstance.class.getDeclaredMethod("reward"));
		assertNotNull(PvPArenaInstance.class.getDeclaredMethod("reward"));
	}

	@Test
	void sharedTimelineKeepsPreparationThreeRoundsAndMessages() throws IOException, ReflectiveOperationException {
		assertEquals(120_000, constant("PREPARATION_DELAY_MS"));
		assertEquals(180_000, constant("ROUND_DURATION_MS"));
		assertEquals(1_000, constant("ZONE_CHANGE_DELAY_MS"));
		assertEquals(2, constant("MINIMUM_PLAYERS"));
		assertEquals(1401181, constant("RECRUITMENT_CLOSED_MESSAGE_ID"));
		assertEquals(1401491, constant("HIGHER_RANK_BONUS_MESSAGE_ID"));
		assertEquals(1403045, constant("SOLO_UNAVAILABLE_MESSAGE_ID"));

		String shared = Files.readString(SHARED);
		String harmony = Files.readString(HARMONY);
		String pvp = Files.readString(PVP);

		assertTrue(shared.contains("scheduleArenaAction(this::startSecondRound, ROUND_DURATION_MS);"));
		assertTrue(shared.contains("scheduleArenaAction(this::startThirdRound, ROUND_DURATION_MS);"));
		assertTrue(shared.contains("scheduleArenaAction(this::finishArena, ROUND_DURATION_MS);"));
		assertTrue(shared.contains("scheduleArenaAction(this::startArenaIfReady, PREPARATION_DELAY_MS);"));
		assertFalse(harmony.contains("instanceReward.setRound(2)"));
		assertFalse(pvp.contains("instanceReward.setRound(2)"));
		assertFalse(harmony.contains("instanceReward.setRound(3)"));
		assertFalse(pvp.contains("instanceReward.setRound(3)"));
	}

	@Test
	void arenaSpecificPacketsAndRewardCleanupStayInTheConcreteClasses() throws IOException {
		String harmony = Files.readString(HARMONY);
		String pvp = Files.readString(PVP);

		assertTrue(harmony.contains("sendScorePacket(GROUP_SCORE_SECTION, null)"));
		assertTrue(harmony.contains("sendScorePacket(ROUND_SCORE_SECTION, null)"));
		assertTrue(harmony.contains("sendScorePacket(END_SCORE_SECTION, null)"));
		assertTrue(harmony.contains("finishReward(true)"));
		assertTrue(pvp.contains("finishReward(false)"));
		assertTrue(pvp.contains("spawnBlessedRelics(RELIC_RESPAWN_DELAY_MS)"));
		assertTrue(pvp.contains("spawnCursedRelics(RELIC_RESPAWN_DELAY_MS)"));
		assertTrue(pvp.contains("applyItemUseReward(player, npc)"));
		assertTrue(harmony.contains("applyItemUseReward(player, npc)"));
	}

	@Test
	void playerRewardRegistrationKeepsTheOriginalArenaDifference() {
		HarmonyRewardProbe harmonyReward = new HarmonyRewardProbe();
		HarmonyArenaInstance harmony = new HarmonyArenaInstance();
		harmony.instanceReward = harmonyReward;
		assertNull(harmony.playerReward(10001));
		assertEquals(0, harmonyReward.registrationCalls);

		PvPRewardProbe pvpReward = new PvPRewardProbe();
		PvPArenaInstance pvp = new PvPArenaInstance();
		pvp.instanceReward = pvpReward;
		assertNull(pvp.playerReward(10001));
		assertEquals(1, pvpReward.registrationCalls);
	}

	private static void assertSharedLifecycleIsNotRedeclared(Class<?> type) {
		assertNoDeclaredMethod(type, "onInstanceCreate", WorldMapInstance.class);
		assertNoDeclaredMethod(type, "onEnterInstance", Player.class);
		assertNoDeclaredMethod(type, "onLeaveInstance", Player.class);
		assertNoDeclaredMethod(type, "onExitInstance", Player.class);
		assertNoDeclaredMethod(type, "onReviveEvent", Player.class);
		assertNoDeclaredMethod(type, "onInstanceDestroy");
		assertNoDeclaredMethod(type, "onDie", Npc.class);
		assertNoDeclaredMethod(type, "onDie", Player.class, Creature.class);
		assertNoDeclaredMethod(type, "updatePoints", Creature.class);
		assertNoDeclaredMethod(type, "sendSystemMsg", Player.class, Creature.class, int.class);
		assertNoDeclaredMethod(type, "useSkill", Npc.class, Player.class, int.class, int.class);
	}

	private static void assertNoDeclaredMethod(Class<?> type, String name, Class<?>... parameters) {
		assertThrows(NoSuchMethodException.class, () -> type.getDeclaredMethod(name, parameters));
	}

	private static int constant(String name) throws ReflectiveOperationException {
		Field field = AbstractPvPArenaInstance.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.getInt(null);
	}

	private static final class HarmonyRewardProbe extends HarmonyArenaReward {
		private int registrationCalls;

		private HarmonyRewardProbe() {
			super(300450000, 1, null);
		}

		@Override
		public void regPlayerReward(Integer object) {
			registrationCalls++;
		}
	}

	private static final class PvPRewardProbe extends PvPArenaReward {
		private int registrationCalls;

		private PvPRewardProbe() {
			super(300350000, 1, null);
		}

		@Override
		public void regPlayerReward(Integer object) {
			registrationCalls++;
		}

		@Override
		public PvPArenaPlayerReward getPlayerReward(Integer object) {
			return null;
		}
	}
}
