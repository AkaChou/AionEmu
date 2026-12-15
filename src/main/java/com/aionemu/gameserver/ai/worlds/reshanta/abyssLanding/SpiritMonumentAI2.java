package com.aionemu.gameserver.ai.worlds.reshanta.abyssLanding;

import java.util.List;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 雷珊塔深渊降临点的守护灵纪念碑。
 * Guardian Spirit Monument at the Reshanta Abyss Landing.
 */
@AIName("spirit_monument")
public class SpiritMonumentAI2 extends AbstractAbyssLandingMonumentAI2 {

	private static final int GUARDIAN_POINTS = 20000;
	private static final List<MonumentReward> REWARDS = List.of(
		new MonumentReward(883922, 1, GUARDIAN_POINTS),
		new MonumentReward(883923, 2, GUARDIAN_POINTS),
		new MonumentReward(883924, 3, GUARDIAN_POINTS),
		new MonumentReward(883941, 13, GUARDIAN_POINTS),
		new MonumentReward(883942, 14, GUARDIAN_POINTS),
		new MonumentReward(883943, 15, GUARDIAN_POINTS));

	@Override
	protected List<MonumentReward> monumentRewards() {
		return REWARDS;
	}
}
