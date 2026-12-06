package com.aionemu.gameserver.model.instance.instancereward;

import com.aionemu.gameserver.model.instance.playerreward.SmolderingPlayerReward;

/**
 * Smoldering 奖励，用于副本相关逻辑。
 * Smoldering Reward for instance logic.
 */
public class SmolderingReward extends RankedInstanceReward<SmolderingPlayerReward> {

	public SmolderingReward(Integer mapId, int instanceId) {
		super(mapId, instanceId);
	}
}
