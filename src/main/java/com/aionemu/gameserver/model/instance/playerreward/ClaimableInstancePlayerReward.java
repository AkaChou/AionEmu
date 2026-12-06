package com.aionemu.gameserver.model.instance.playerreward;

import lombok.Getter;
import lombok.Setter;

/** 记录副本玩家是否已经领取奖励。 / Tracks whether an instance player has claimed the reward. */
@Getter
@Setter
public abstract class ClaimableInstancePlayerReward extends InstancePlayerReward {
	private boolean rewarded;

	protected ClaimableInstancePlayerReward(Integer object) {
		super(object);
	}

	/** 标记奖励已发放。 / Marks the reward as granted. */
	public void setRewarded() {
		rewarded = true;
	}
}
