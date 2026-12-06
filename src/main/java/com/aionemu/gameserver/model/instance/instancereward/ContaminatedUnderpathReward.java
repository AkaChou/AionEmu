package com.aionemu.gameserver.model.instance.instancereward;

import com.aionemu.gameserver.model.instance.playerreward.ContaminatedUnderpathPlayerReward;

/**
 * ContaminatedUnderpath 奖励，用于副本相关逻辑。
 * Contaminated Underpath Reward for instance logic.
 */
public class ContaminatedUnderpathReward extends RankedInstanceReward<ContaminatedUnderpathPlayerReward> {
	public static final int MIN_REWARD_POINTS = 50;
	public static final int RANK_S_POINTS = 549_000;

	public ContaminatedUnderpathReward(Integer mapId, int instanceId) {
		super(mapId, instanceId);
	}
}
