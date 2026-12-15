package com.aionemu.gameserver.ai.rvr;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.lang.reflect.Field;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.rvr.AbstractWarshipCommanderAI2.BattleShout;
import com.aionemu.gameserver.ai.rvr.AbstractWarshipCommanderSpawnAI2.CommanderSpawn;
import com.aionemu.gameserver.ai.rvr.asmodianWarshipInvasion.SuminidAI2;
import com.aionemu.gameserver.ai.rvr.asmodianWarshipInvasion.SuminidCommanderAI2;
import com.aionemu.gameserver.ai.rvr.asmodianWarshipInvasion.TainaAI2;
import com.aionemu.gameserver.ai.rvr.asmodianWarshipInvasion.TainaCommanderAI2;
import com.aionemu.gameserver.ai.rvr.asmodianWarshipInvasion.VasadAI2;
import com.aionemu.gameserver.ai.rvr.asmodianWarshipInvasion.VasadCommanderAI2;
import com.aionemu.gameserver.ai.rvr.elyosWarshipInvasion.LuluranAI2;
import com.aionemu.gameserver.ai.rvr.elyosWarshipInvasion.LuluranCommanderAI2;
import com.aionemu.gameserver.ai.rvr.elyosWarshipInvasion.MandosAI2;
import com.aionemu.gameserver.ai.rvr.elyosWarshipInvasion.MandosCommanderAI2;
import com.aionemu.gameserver.ai.rvr.elyosWarshipInvasion.NanabelAI2;
import com.aionemu.gameserver.ai.rvr.elyosWarshipInvasion.NanabelCommanderAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 核对战舰入侵低阶首领与指挥官的注册、刷新点、公告和喊话序列。
 * Verifies registrations, spawn points, notices and shout sequences for warship invasion bosses and
 * commanders.
 */
class WarshipCommanderAiTest {

	private static final CommanderSpawn ELYOS_SPAWN =
		AbstractWarshipCommanderSpawnAI2.commanderSpawn(
			1391.9735f, 1615.5792f, 1010.55457f, (byte) 25);
	private static final CommanderSpawn ASMODIAN_SPAWN =
		AbstractWarshipCommanderSpawnAI2.commanderSpawn(
			1409.9818f, 1369.7706f, 1336.7855f, (byte) 60);

	@Test
	void lowerTierBossesKeepTheirRegistrationsAndCommanderIds() throws ReflectiveOperationException {
		assertBoss(LuluranAI2.class, "luluran", 240768, ELYOS_SPAWN,
			SM_SYSTEM_MESSAGE.STR_MSG_DF6_G1_Boss_Spawn_01);
		assertBoss(MandosAI2.class, "mandos", 240770, ELYOS_SPAWN,
			SM_SYSTEM_MESSAGE.STR_MSG_DF6_G1_Boss_Spawn_01);
		assertBoss(NanabelAI2.class, "nanabel", 240769, ELYOS_SPAWN,
			SM_SYSTEM_MESSAGE.STR_MSG_DF6_G1_Boss_Spawn_01);
		assertBoss(SuminidAI2.class, "suminid", 240765, ASMODIAN_SPAWN,
			SM_SYSTEM_MESSAGE.STR_MSG_LF6_G1_Boss_Spawn_01);
		assertBoss(TainaAI2.class, "taina", 240766, ASMODIAN_SPAWN,
			SM_SYSTEM_MESSAGE.STR_MSG_LF6_G1_Boss_Spawn_01);
		assertBoss(VasadAI2.class, "vasad", 240767, ASMODIAN_SPAWN,
			SM_SYSTEM_MESSAGE.STR_MSG_LF6_G1_Boss_Spawn_01);
	}

	@Test
	void commandersKeepTheirRegistrationsRvrIndexesAndShoutSequences() throws ReflectiveOperationException {
		List<BattleShout> elyosShouts = List.of(
			AbstractWarshipCommanderAI2.battleShout(1501537, 3000),
			AbstractWarshipCommanderAI2.battleShout(1501538, 9000),
			AbstractWarshipCommanderAI2.battleShout(1501539, 15000),
			AbstractWarshipCommanderAI2.battleShout(1501541, 21000));
		assertCommander(LuluranCommanderAI2.class, "luluran_comander", 4, elyosShouts);
		assertCommander(MandosCommanderAI2.class, "mandos_comander", 4, elyosShouts);
		assertCommander(NanabelCommanderAI2.class, "nanabel_comander", 4, elyosShouts);

		List<BattleShout> asmodianShouts = List.of(
			AbstractWarshipCommanderAI2.battleShout(1501534, 3000),
			AbstractWarshipCommanderAI2.battleShout(1501535, 9000),
			AbstractWarshipCommanderAI2.battleShout(1501536, 15000),
			AbstractWarshipCommanderAI2.battleShout(1501540, 21000));
		assertCommander(SuminidCommanderAI2.class, "suminid_comander", 3, asmodianShouts);
		assertCommander(TainaCommanderAI2.class, "taina_comander", 3, asmodianShouts);
		assertCommander(VasadCommanderAI2.class, "vasad_comander", 3, asmodianShouts);
	}

	@Test
	void sharedBasesKeepTheThresholdTriggerAndVortex() throws ReflectiveOperationException {
		assertSame(AbstractWarshipCommanderSpawnAI2.class, LuluranAI2.class.getSuperclass()
			.getSuperclass());
		assertSame(AbstractWarshipCommanderAI2.class, LuluranCommanderAI2.class.getSuperclass()
			.getSuperclass());
		assertEquals(75, staticField(AbstractWarshipCommanderSpawnAI2.class, "SPAWN_HP_PERCENT"));
		assertEquals(15, staticField(AbstractWarshipCommanderAI2.class, "TRIGGER_RANGE"));
		assertEquals(833766, staticField(AbstractWarshipCommanderAI2.class, "VORTEX_NPC_ID"));
	}

	private static void assertBoss(Class<?> type, String registrationName, int commanderNpcId,
		CommanderSpawn expectedSpawn, SM_SYSTEM_MESSAGE expectedMessage) throws ReflectiveOperationException {
		assertEquals(registrationName, type.getAnnotation(AIName.class).value());
		AbstractWarshipCommanderSpawnAI2 boss =
			(AbstractWarshipCommanderSpawnAI2) type.getDeclaredConstructor().newInstance();
		assertEquals(commanderNpcId, boss.commanderNpcId());
		assertEquals(expectedSpawn, boss.commanderSpawn());
		assertSame(expectedMessage, boss.spawnMessage());
	}

	private static void assertCommander(Class<?> type, String registrationName, int rvrIndex,
		List<BattleShout> expectedShouts) throws ReflectiveOperationException {
		assertEquals(registrationName, type.getAnnotation(AIName.class).value());
		AbstractWarshipCommanderAI2 commander =
			(AbstractWarshipCommanderAI2) type.getDeclaredConstructor().newInstance();
		assertEquals(rvrIndex, commander.rvrIndex());
		assertEquals(expectedShouts, commander.battleShouts());
	}

	private static Object staticField(Class<?> type, String name) throws ReflectiveOperationException {
		Field field = type.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}
}
