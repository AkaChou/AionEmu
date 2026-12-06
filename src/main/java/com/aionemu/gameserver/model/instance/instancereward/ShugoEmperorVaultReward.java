package com.aionemu.gameserver.model.instance.instancereward;

import com.aionemu.gameserver.model.instance.playerreward.ShugoEmperorVaultPlayerReward;

/**
 * 术古 EmperorVault 奖励，用于副本相关逻辑。
 * Shugo Emperor Vault Reward for instance logic.
 */
public class ShugoEmperorVaultReward extends RankedInstanceReward<ShugoEmperorVaultPlayerReward> {

	public ShugoEmperorVaultReward(Integer mapId, int instanceId) {
		super(mapId, instanceId);
	}
}
