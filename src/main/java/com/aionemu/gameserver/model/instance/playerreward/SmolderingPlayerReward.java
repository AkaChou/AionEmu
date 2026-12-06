package com.aionemu.gameserver.model.instance.playerreward;

import lombok.Getter;
import lombok.Setter;

/**
 * Smoldering 玩家奖励，用于副本相关逻辑。
 * Smoldering Player Reward for instance logic.
 */

@Getter
@Setter
public class SmolderingPlayerReward extends ClaimableInstancePlayerReward {
	/** 返回 smoldering key / Returns the smoldering key */
	private int smolderingKey;

	public SmolderingPlayerReward(Integer object) {
		super(object);
	}
}
