package com.aionemu.gameserver.ai.instance.trialsOfEternity;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 永恒试炼第三位 Kontesius 巡逻守卫的路径与延迟配置。
 * Path and delay configuration for the third Kontesius patrol guard in Trials of Eternity.
 */
@AIName("IDEternity_03_Event_Guard_03")
public class KontesiusGampt3AI2 extends AbstractKontesiusGamptAI2 {

	private static final String WALKER_ID = "3015600003";
	private static final int DESPAWN_DELAY_MILLIS = 20_000;

	@Override
	protected String walkerId() {
		return WALKER_ID;
	}

	@Override
	protected int despawnDelayMillis() {
		return DESPAWN_DELAY_MILLIS;
	}
}
