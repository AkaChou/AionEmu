package com.aionemu.gameserver.ai.rvr.asmodianWarshipInvasion;

import com.aionemu.gameserver.ai.rvr.AbstractWarshipCommanderSpawnAI2;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 魔族战舰入侵低阶首领共用的指挥官刷新点与公告。
 * Shared commander spawn point and notice for Asmodian warship invasion lower-tier bosses.
 */
abstract class AbstractAsmodianCommanderSpawnAI2 extends AbstractWarshipCommanderSpawnAI2 {

	private static final CommanderSpawn COMMANDER_SPAWN =
		commanderSpawn(1409.9818f, 1369.7706f, 1336.7855f, (byte) 60);

	@Override
	protected CommanderSpawn commanderSpawn() {
		return COMMANDER_SPAWN;
	}

	@Override
	protected SM_SYSTEM_MESSAGE spawnMessage() {
		return SM_SYSTEM_MESSAGE.STR_MSG_LF6_G1_Boss_Spawn_01;
	}
}
