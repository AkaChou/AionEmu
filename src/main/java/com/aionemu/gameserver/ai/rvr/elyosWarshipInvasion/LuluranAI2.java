package com.aionemu.gameserver.ai.rvr.elyosWarshipInvasion;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 天族战舰入侵的露露兰，75% 生命值时刷新指挥官露露兰。
 * Luluran in the Elyos warship invasion, spawning Commander Luluran at 75% HP.
 */
@AIName("luluran")
public class LuluranAI2 extends AbstractElyosCommanderSpawnAI2 {

	@Override
	protected int commanderNpcId() {
		return 240768;
	}
}
