package com.aionemu.gameserver.ai.worlds.reshanta.abyssLanding;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 雷珊塔深渊降临点被窃取的救赎之光设施。
 * Stolen Light of Redemption facility at the Reshanta Abyss Landing.
 */
@AIName("stolen_light_of_redemption")
public class StolenLightOfRedemptionAI2 extends AbstractAbyssLandingFacilityAI2 {

	@Override
	protected int firstNpcId() {
		return 884038;
	}

	@Override
	protected void applySpawnBuffs() {
		applyGuardianSanctuaryBuffs();
	}
}
