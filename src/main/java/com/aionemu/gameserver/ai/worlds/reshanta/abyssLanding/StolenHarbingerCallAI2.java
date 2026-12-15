package com.aionemu.gameserver.ai.worlds.reshanta.abyssLanding;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 雷珊塔深渊降临点被窃取的先驱者召唤设施。
 * Stolen Harbinger's Call facility at the Reshanta Abyss Landing.
 */
@AIName("stolen_harbinger_call")
public class StolenHarbingerCallAI2 extends AbstractAbyssLandingFacilityAI2 {

	@Override
	protected int firstNpcId() {
		return 884030;
	}

	@Override
	protected void applySpawnBuffs() {
		applyGuardianSanctuaryBuffs();
	}
}
