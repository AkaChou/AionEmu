package com.aionemu.gameserver.ai.rvr.elyosWarshipInvasion;

import com.aionemu.gameserver.ai.rvr.AbstractWarshipCommanderSpawnAI2;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 天族战舰入侵低阶首领共用的指挥官刷新点与公告。
 * Shared commander spawn point and notice for Elyos warship invasion lower-tier bosses.
 */
abstract class AbstractElyosCommanderSpawnAI2 extends AbstractWarshipCommanderSpawnAI2 {

	private static final CommanderSpawn COMMANDER_SPAWN =
		commanderSpawn(1391.9735f, 1615.5792f, 1010.55457f, (byte) 25);

	@Override
	protected CommanderSpawn commanderSpawn() {
		return COMMANDER_SPAWN;
	}

	@Override
	protected SM_SYSTEM_MESSAGE spawnMessage() {
		return SM_SYSTEM_MESSAGE.STR_MSG_DF6_G1_Boss_Spawn_01;
	}
}
