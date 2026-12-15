package com.aionemu.gameserver.ai.rvr.asmodianWarshipInvasion;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 魔族战舰入侵的苏米尼德，75% 生命值时刷新指挥官苏米尼德。
 * Suminid in the Asmodian warship invasion, spawning Commander Suminid at 75% HP.
 */
@AIName("suminid")
public class SuminidAI2 extends AbstractAsmodianCommanderSpawnAI2 {

	@Override
	protected int commanderNpcId() {
		return 240765;
	}
}
