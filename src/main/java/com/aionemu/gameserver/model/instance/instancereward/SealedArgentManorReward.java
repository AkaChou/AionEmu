package com.aionemu.gameserver.model.instance.instancereward;

import com.aionemu.gameserver.model.instance.playerreward.SealedArgentManorPlayerReward;

/**
 * SealedArgentManor 奖励，用于副本相关逻辑。
 * Sealed Argent Manor Reward for instance logic.
 */
public class SealedArgentManorReward extends RankedInstanceReward<SealedArgentManorPlayerReward> {
	public static final int RANK_A_POINTS = 11_500;
	public static final int RANK_S_POINTS = 16_000;

	public SealedArgentManorReward(Integer mapId, int instanceId) {
		super(mapId, instanceId);
	}
}
