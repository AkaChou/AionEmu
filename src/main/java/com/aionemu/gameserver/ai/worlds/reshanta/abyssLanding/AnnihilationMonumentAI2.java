package com.aionemu.gameserver.ai.worlds.reshanta.abyssLanding;

import java.util.List;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 雷珊塔深渊降临点的歼灭纪念碑。
 * Annihilation Monument at the Reshanta Abyss Landing.
 */
@AIName("annihilation_monument")
public class AnnihilationMonumentAI2 extends AbstractAbyssLandingMonumentAI2 {

	private static final int TEN_THOUSAND_POINTS = 10000;
	private static final int FIFTEEN_THOUSAND_POINTS = 15000;
	private static final List<MonumentReward> REWARDS = List.of(
		new MonumentReward(883925, 7, TEN_THOUSAND_POINTS),
		new MonumentReward(883926, 8, TEN_THOUSAND_POINTS),
		new MonumentReward(883927, 9, TEN_THOUSAND_POINTS),
		new MonumentReward(883928, 10, TEN_THOUSAND_POINTS),
		new MonumentReward(883929, 11, FIFTEEN_THOUSAND_POINTS),
		new MonumentReward(883930, 12, FIFTEEN_THOUSAND_POINTS));

	@Override
	protected List<MonumentReward> monumentRewards() {
		return REWARDS;
	}
}
