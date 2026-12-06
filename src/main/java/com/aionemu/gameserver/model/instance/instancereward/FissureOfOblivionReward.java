package com.aionemu.gameserver.model.instance.instancereward;

import com.aionemu.gameserver.model.instance.playerreward.FissureOfOblivionPlayerReward;

/**
 * FissureOfOblivion 奖励，用于副本相关逻辑。
 * Fissure Of Oblivion Reward for instance logic.
 */
public class FissureOfOblivionReward extends RankedInstanceReward<FissureOfOblivionPlayerReward> {

	public FissureOfOblivionReward(Integer mapId, int instanceId) {
		super(mapId, instanceId);
	}
}
