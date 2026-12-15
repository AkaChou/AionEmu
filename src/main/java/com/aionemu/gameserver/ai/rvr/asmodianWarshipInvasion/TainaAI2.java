package com.aionemu.gameserver.ai.rvr.asmodianWarshipInvasion;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 魔族战舰入侵的泰娜，75% 生命值时刷新指挥官泰娜。
 * Taina in the Asmodian warship invasion, spawning Commander Taina at 75% HP.
 */
@AIName("taina")
public class TainaAI2 extends AbstractAsmodianCommanderSpawnAI2 {

	@Override
	protected int commanderNpcId() {
		return 240766;
	}
}
