package com.aionemu.gameserver.model.instance.instancereward;

import com.aionemu.gameserver.model.instance.playerreward.IDEventDefPlayerReward;

/**
 * ID 活动 Def 奖励，用于副本相关逻辑。
 * ID Event Def Reward for instance logic.
 */
public class IDEventDefReward extends RankedInstanceReward<IDEventDefPlayerReward> {
	public static final int RANK_A_POINTS = 220_000;
	public static final int RANK_S_POINTS = 500_000;

	public IDEventDefReward(Integer mapId, int instanceId) {
		super(mapId, instanceId);
	}
}
