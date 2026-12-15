package com.aionemu.gameserver.ai.rvr.asmodianWarshipInvasion;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 魔族战舰入侵的瓦萨德，75% 生命值时刷新指挥官瓦萨德。
 * Vasad in the Asmodian warship invasion, spawning Commander Vasad at 75% HP.
 */
@AIName("vasad")
public class VasadAI2 extends AbstractAsmodianCommanderSpawnAI2 {

	@Override
	protected int commanderNpcId() {
		return 240767;
	}
}
