package com.aionemu.gameserver.model.instance.playerreward;

import lombok.Getter;
import lombok.Setter;

/**
 * ContaminatedUnderpath 玩家奖励，用于副本相关逻辑。
 * Contaminated Underpath Player Reward for instance logic.
 */

@Getter
@Setter
public class ContaminatedUnderpathPlayerReward extends AbyssPointPlayerReward {
	/**
	 * 获取 ContaminatedPremium 奖励 Bundle。
	 * Returns the contaminated premium reward bundle.
	 */
	private int contaminatedPremiumRewardBundle;
	/**
	 * 获取 ContaminatedHighest 奖励 Bundle。
	 * Returns the contaminated highest reward bundle.
	 */
	private int contaminatedHighestRewardBundle;
	/**
	 * 获取 ContaminatedUnderpathSpecialPouch。
	 * Returns the contaminated underpath special pouch.
	 */
	private int contaminatedUnderpathSpecialPouch;

	public ContaminatedUnderpathPlayerReward(Integer object) {
		super(object);
	}
}
