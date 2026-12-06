package com.aionemu.gameserver.model.instance.instancereward;

import com.aionemu.gameserver.model.instance.playerreward.EternalBastionPlayerReward;

/**
 * EternalBastion 奖励，用于副本相关逻辑。
 * Eternal Bastion Reward for instance logic.
 */
public class EternalBastionReward extends RankedInstanceReward<EternalBastionPlayerReward> {
	public static final int RANK_B_POINTS = 60_000;
	public static final int RANK_S_POINTS = 90_000;

	public EternalBastionReward(Integer mapId, int instanceId) {
		super(mapId, instanceId);
	}
}
