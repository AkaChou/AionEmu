package com.aionemu.gameserver.model.instance.instancereward;

import com.aionemu.gameserver.model.instance.playerreward.StonespearReachPlayerReward;

/**
 * StonespearReach 奖励，用于副本相关逻辑。
 * Stonespear Reach Reward for instance logic.
 */
public class StonespearReachReward extends RankedInstanceReward<StonespearReachPlayerReward> {

	public StonespearReachReward(Integer mapId, int instanceId) {
		super(mapId, instanceId);
	}
}
