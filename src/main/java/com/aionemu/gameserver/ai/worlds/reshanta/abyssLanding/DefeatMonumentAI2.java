package com.aionemu.gameserver.ai.worlds.reshanta.abyssLanding;

import java.util.List;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 雷珊塔深渊降临点的战败纪念碑。
 * Defeat Monument at the Reshanta Abyss Landing.
 */
@AIName("defeat_monument")
public class DefeatMonumentAI2 extends AbstractAbyssLandingMonumentAI2 {

	private static final int TEN_THOUSAND_POINTS = 10000;
	private static final int FIFTEEN_THOUSAND_POINTS = 15000;
	private static final List<MonumentReward> REWARDS = List.of(
		new MonumentReward(883944, 19, TEN_THOUSAND_POINTS),
		new MonumentReward(883945, 20, TEN_THOUSAND_POINTS),
		new MonumentReward(883946, 21, TEN_THOUSAND_POINTS),
		new MonumentReward(883947, 22, TEN_THOUSAND_POINTS),
		new MonumentReward(883948, 23, FIFTEEN_THOUSAND_POINTS),
		new MonumentReward(883949, 24, FIFTEEN_THOUSAND_POINTS));

	@Override
	protected List<MonumentReward> monumentRewards() {
		return REWARDS;
	}
}
