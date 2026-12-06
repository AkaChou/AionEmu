package com.aionemu.gameserver.model.instance.instancereward;

import com.aionemu.gameserver.model.instance.playerreward.SecretMunitionsFactoryPlayerReward;

/**
 * SecretMunitions 工厂奖励，用于副本相关逻辑。
 * Secret Munitions Factory Reward for instance logic.
 */
public class SecretMunitionsFactoryReward extends RankedInstanceReward<SecretMunitionsFactoryPlayerReward> {
	public static final int MIN_REWARD_POINTS = 878_600;

	public SecretMunitionsFactoryReward(Integer mapId, int instanceId) {
		super(mapId, instanceId);
	}
}
