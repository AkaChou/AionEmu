package com.aionemu.gameserver.ai.worlds;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.OptionalInt;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.worlds.panesterra.AbstractGuardianGeneralAI2;
import com.aionemu.gameserver.ai.worlds.panesterra.EnragedGuardianGeneralAI2;
import com.aionemu.gameserver.ai.worlds.panesterra.GuardianGeneralAI2;
import com.aionemu.gameserver.ai.worlds.reshanta.worldBoss.AbstractUnsealedWorldBossAI2;
import com.aionemu.gameserver.ai.worlds.reshanta.worldBoss.krotan.KrotanAuxiliaryGeneralAI2;
import com.aionemu.gameserver.ai.worlds.reshanta.worldBoss.kysis.KysisOverlordAI2;
import com.aionemu.gameserver.ai.worlds.reshanta.worldBoss.miren.MirenMasterGeneralAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai.siege.Treasure_Box_Success_BossAI2;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 核对世界首领宝箱、解封公告和泛用瑞亚守卫将军的共享流程配置。
 * Verifies shared world-boss treasure chests, unsealed announcements and Panesterra guardian general
 * configurations.
 */
class TreasureChestWorldBossAiTest {

	private static final Path AI_ROOT = Path.of("src/main/java/com/aionemu/gameserver/ai");

	@Test
	void treasureChestScheduleKeepsItsCountDelayAndRange() throws ReflectiveOperationException {
		assertEquals(701481, staticField(AbstractTreasureChestBossAI2.class, "TREASURE_CHEST_NPC_ID"));
		assertEquals(6, staticField(AbstractTreasureChestBossAI2.class, "TREASURE_CHEST_COUNT"));
		assertEquals(10_000, staticField(
			AbstractTreasureChestBossAI2.class, "TREASURE_CHEST_DELAY_MILLIS"));
		assertEquals(1, staticField(AbstractTreasureChestBossAI2.class, "MIN_SPAWN_DISTANCE"));
		assertEquals(4, staticField(AbstractTreasureChestBossAI2.class, "MAX_SPAWN_DISTANCE"));
	}

	@Test
	void guardianGeneralsKeepTheirNpcToCorridorMappings() throws ReflectiveOperationException {
		assertGuardian(GuardianGeneralAI2.class, "guardian_general", new int[][] {
			{277400, 802219}, {277405, 802219},
			{277415, 802221}, {277420, 802221},
			{277430, 802223}, {277435, 802223},
			{277445, 802225}, {277450, 802225}});
		assertGuardian(EnragedGuardianGeneralAI2.class, "enraged_guardian_general", new int[][] {
			{277410, 802219}, {277425, 802221}, {277440, 802223}, {277455, 802225}});
		assertTrue(advanceCorridorNpcIdFor(new GuardianGeneralAI2(), 279999).isEmpty());
	}

	@Test
	void guardianGeneralsKeepAllSevenCorridorAnnouncements() throws ReflectiveOperationException {
		@SuppressWarnings("unchecked")
		List<Object> announcements = (List<Object>) staticField(
			AbstractGuardianGeneralAI2.class, "CORRIDOR_ANNOUNCEMENTS");
		assertEquals(7, announcements.size());
		List<Integer> delays = List.of(0, 10_000, 120_000, 240_000, 360_000, 420_000, 480_000);
		List<SM_SYSTEM_MESSAGE> messages = List.of(
			SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_ALARM_01,
			SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_ALARM_02,
			SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_ALARM_03,
			SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_ALARM_04,
			SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_ALARM_05,
			SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_ALARM_06,
			SM_SYSTEM_MESSAGE.STR_MSG_GAB1_SUB_ALARM_08);
		for (int index = 0; index < announcements.size(); index++) {
			Object announcement = announcements.get(index);
			assertEquals(delays.get(index), invoke(announcement, "delayMillis"));
			assertSame(messages.get(index), invoke(announcement, "message"));
		}
	}

	@Test
	void unsealedWorldBossesKeepTheirRegistrationsAndAnnouncements() throws ReflectiveOperationException {
		assertUnsealed(MirenMasterGeneralAI2.class, "unsealed_miren",
			SM_SYSTEM_MESSAGE.STR_MSG_Ab1_Lamiren_Named_Spawn,
			SM_SYSTEM_MESSAGE.STR_MSG_1241_Boss_hide_Dispel, 30_000,
			Set.of(279247, 279541, 269911));
		assertUnsealed(KrotanAuxiliaryGeneralAI2.class, "unsealed_krotan",
			SM_SYSTEM_MESSAGE.STR_MSG_Ab1_Crotan_Named_Spawn,
			SM_SYSTEM_MESSAGE.STR_MSG_1221_Boss_hide_Dispel, 10_000,
			Set.of(279149, 279443, 267811));
		assertUnsealed(KysisOverlordAI2.class, "unsealed_kysis",
			SM_SYSTEM_MESSAGE.STR_MSG_Ab1_Dkisas_Named_Spawn,
			SM_SYSTEM_MESSAGE.STR_MSG_1231_Boss_hide_Dispel, 20_000,
			Set.of(279345, 279639, 269011));
	}

	@Test
	void siegeBossKeepsItsTreasureChestDropTable() throws IOException {
		assertSame(AbstractTreasureChestBossAI2.class, Treasure_Box_Success_BossAI2.class.getSuperclass());
		String source = Files.readString(AI_ROOT.resolve("siege/Treasure_Box_Success_BossAI2.java"));
		assertTrue(source.contains("STANDARD_DROP_CHANCE = 15"));
		assertTrue(source.contains("GOBLET_DROP_CHANCE = 25"));
		List<String> standardDrops = List.of(
			"186000053", "186000065", "186000061",
			"152014016", "152014017", "152014018",
			"186000052", "186000056", "186000064", "186000060", "186000199",
			"186000054", "186000058", "186000066", "186000062",
			"186000051", "186000055", "186000063", "186000059",
			"186000469", "152013034", "152013031", "152013028");
		for (String itemId : standardDrops) {
			assertTrue(source.contains(
				"new DropChance(" + itemId + ", SINGLE_ITEM_COUNT, STANDARD_DROP_CHANCE)"), itemId);
		}
		assertTrue(source.contains(
			"new DropChance(186000057, SINGLE_ITEM_COUNT, GOBLET_DROP_CHANCE)"));
	}

	@Test
	void sharedFlowsKeepTheAnnouncementAndSpawnOrder() throws IOException {
		String guardian = Files.readString(AI_ROOT.resolve(
			"worlds/panesterra/AbstractGuardianGeneralAI2.java"));
		String guardianDeath = methodBody(guardian, "protected void handleDied()");
		assertTrue(guardianDeath.indexOf("announceAdvanceCorridorOpening()")
			< guardianDeath.indexOf("scheduleTreasureChestSpawns()"));
		assertTrue(guardianDeath.indexOf("scheduleTreasureChestSpawns()")
			< guardianDeath.indexOf("ADVANCE_CORRIDOR_DELAY_MILLIS"));
		assertTrue(guardianDeath.indexOf("ADVANCE_CORRIDOR_DELAY_MILLIS")
			< guardianDeath.indexOf("super.handleDied()"));
		String unsealed = Files.readString(AI_ROOT.resolve(
			"worlds/reshanta/worldBoss/AbstractUnsealedWorldBossAI2.java"));
		String unsealedDeath = methodBody(unsealed, "protected void handleDied()");
		assertTrue(unsealedDeath.indexOf("announceTreasureChestAppearance()")
			< unsealedDeath.indexOf("scheduleTreasureChestSpawns()"));
		assertTrue(unsealedDeath.indexOf("scheduleTreasureChestSpawns()")
			< unsealedDeath.indexOf("super.handleDied()"));
		String siegeBoss = Files.readString(AI_ROOT.resolve("siege/Treasure_Box_Success_BossAI2.java"));
		String spawn = methodBody(siegeBoss, "protected void spawnTreasureChest()");
		assertTrue(spawn.indexOf("spawnAtRandomDirection(TREASURE_CHEST_NPC_ID, distance)")
			< spawn.indexOf("onDropRegistered(chest)"));
	}

	private static void assertGuardian(Class<?> type, String registrationName, int[][] mappings)
		throws ReflectiveOperationException {
		assertSame(AbstractGuardianGeneralAI2.class, type.getSuperclass());
		assertEquals(registrationName, type.getAnnotation(AIName.class).value());
		for (int[] mapping : mappings) {
			OptionalInt corridorNpcId = advanceCorridorNpcIdFor(
				(AbstractGuardianGeneralAI2) type.getDeclaredConstructor().newInstance(), mapping[0]);
			assertTrue(corridorNpcId.isPresent());
			assertEquals(mapping[1], corridorNpcId.getAsInt());
		}
	}

	private static OptionalInt advanceCorridorNpcIdFor(AbstractGuardianGeneralAI2 guardian, int npcId)
		throws ReflectiveOperationException {
		Method method = AbstractGuardianGeneralAI2.class.getDeclaredMethod(
			"advanceCorridorNpcIdFor", int.class);
		method.setAccessible(true);
		return (OptionalInt) method.invoke(guardian, npcId);
	}

	private static void assertUnsealed(Class<?> type, String registrationName,
		SM_SYSTEM_MESSAGE spawnMessage, SM_SYSTEM_MESSAGE hideMessage, int hideDelayMillis,
		Set<Integer> treasureChestNpcIds) throws ReflectiveOperationException {
		assertSame(AbstractUnsealedWorldBossAI2.class, type.getSuperclass());
		assertEquals(registrationName, type.getAnnotation(AIName.class).value());
		AbstractUnsealedWorldBossAI2 boss =
			(AbstractUnsealedWorldBossAI2) type.getDeclaredConstructor().newInstance();
		assertSame(spawnMessage, invoke(boss, "spawnMessage"));
		assertSame(hideMessage, invoke(boss, "hideMessage"));
		assertEquals(hideDelayMillis, invoke(boss, "hideDelayMillis"));
		assertEquals(treasureChestNpcIds, invoke(boss, "treasureChestNpcIds"));
	}

	private static Object invoke(Object target, String methodName) throws ReflectiveOperationException {
		Class<?> type = target.getClass();
		while (type != null) {
			try {
				Method method = type.getDeclaredMethod(methodName);
				method.setAccessible(true);
				return method.invoke(target);
			} catch (NoSuchMethodException exception) {
				type = type.getSuperclass();
			}
		}
		throw new NoSuchMethodException(methodName);
	}

	private static Object staticField(Class<?> type, String name) throws ReflectiveOperationException {
		Field field = type.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}

	private static String methodBody(String source, String signature) {
		int start = source.indexOf(signature);
		assertTrue(start >= 0, signature + " must exist");
		int brace = source.indexOf('{', start);
		int depth = 0;
		for (int i = brace; i < source.length(); i++) {
			char ch = source.charAt(i);
			if (ch == '{') {
				depth++;
			} else if (ch == '}') {
				depth--;
				if (depth == 0) {
					return source.substring(brace + 1, i);
				}
			}
		}
		throw new AssertionError(signature + " was not closed");
	}
}
