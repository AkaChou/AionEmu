package com.aionemu.gameserver.ai.rvr.elyosWarshipInvasion;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 天族战舰入侵的娜娜贝尔，75% 生命值时刷新指挥官娜娜贝尔。
 * Nanabel in the Elyos warship invasion, spawning Commander Nanabel at 75% HP.
 */
@AIName("nanabel")
public class NanabelAI2 extends AbstractElyosCommanderSpawnAI2 {

	@Override
	protected int commanderNpcId() {
		return 240769;
	}
}
