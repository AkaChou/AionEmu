package com.aionemu.gameserver.model.instance.playerreward;

import com.aionemu.gameserver.model.Race;
import lombok.Getter;
import lombok.Setter;

/**
 * KamarBattlefield 玩家奖励，用于副本相关逻辑。
 * Kamar Battlefield Player Reward for instance logic.
 */

@Getter
@Setter
public class KamarBattlefieldPlayerReward extends BattlefieldPlayerReward {
	/** 返回 kamar reward box / Returns the kamar reward box */
	private int kamarRewardBox;
	/** 返回 broken spinel / Returns the broken spinel */
	private int brokenSpinel;
	/** 获取加成奖励。 / Returns the bonus reward. */
	private int bonusReward;
	/** 返回加成奖励2 / Returns the bonus reward 2 */
	private int bonusReward2;
	/** 返回 additional reward / Returns the additional reward */
	private int AdditionalReward;
	/** 设置附加奖励数量 / Sets the additional reward count*/
	private float AdditionalRewardCount;

	public KamarBattlefieldPlayerReward(Integer object, int timeBonus, byte buffId, Race race) {
		super(object, timeBonus, buffId, race);
	}

	/** 返回附加奖励数量 / Returns the additional reward count*/
	public int getAdditionalRewardCount() {
		return (int) AdditionalRewardCount;
	}

}
