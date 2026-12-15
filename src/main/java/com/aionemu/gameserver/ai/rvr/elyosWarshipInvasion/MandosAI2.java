package com.aionemu.gameserver.ai.rvr.elyosWarshipInvasion;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 天族战舰入侵的曼多斯，75% 生命值时刷新指挥官曼多斯。
 * Mandos in the Elyos warship invasion, spawning Commander Mandos at 75% HP.
 */
@AIName("mandos")
public class MandosAI2 extends AbstractElyosCommanderSpawnAI2 {

	@Override
	protected int commanderNpcId() {
		return 240770;
	}
}
