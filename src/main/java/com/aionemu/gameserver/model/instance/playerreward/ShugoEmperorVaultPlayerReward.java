package com.aionemu.gameserver.model.instance.playerreward;

import lombok.Getter;
import lombok.Setter;

/**
 * 术古 EmperorVault 玩家奖励，用于副本相关逻辑。
 * Shugo Emperor Vault Player Reward for instance logic.
 */

@Getter
@Setter
public class ShugoEmperorVaultPlayerReward extends AbyssPointPlayerReward {
	/** 返回 rusted vault key / Returns the rusted vault key */
	private int rustedVaultKey;

	public ShugoEmperorVaultPlayerReward(Integer object) {
		super(object);
	}
}
