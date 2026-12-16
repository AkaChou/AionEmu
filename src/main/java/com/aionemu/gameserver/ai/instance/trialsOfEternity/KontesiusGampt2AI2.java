package com.aionemu.gameserver.ai.instance.trialsOfEternity;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 永恒试炼第二位 Kontesius 巡逻守卫的路径与延迟配置。
 * Path and delay configuration for the second Kontesius patrol guard in Trials of Eternity.
 */
@AIName("IDEternity_03_Event_Guard_02")
public class KontesiusGampt2AI2 extends AbstractKontesiusGamptAI2 {

	private static final String WALKER_ID = "3015600002";
	private static final int DESPAWN_DELAY_MILLIS = 9_500;

	@Override
	protected String walkerId() {
		return WALKER_ID;
	}

	@Override
	protected int despawnDelayMillis() {
		return DESPAWN_DELAY_MILLIS;
	}
}
