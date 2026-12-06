package com.aionemu.gameserver.model.instance.playerreward;

import com.aionemu.gameserver.model.Race;
import lombok.Getter;
import lombok.Setter;

/**
 * IdgelDome 玩家奖励，用于副本相关逻辑。
 * Idgel Dome Player Reward for instance logic.
 */

@Getter
@Setter
public class IdgelDomePlayerReward extends BattlefieldPlayerReward {
	/** 返回 idgel dome box / Returns the idgel dome box */
	private int idgelDomeBox;
	/** 返回 blood mark / Returns the blood mark */
	private int bloodMark;
	/** 获取加成奖励。 / Returns the bonus reward. */
	private int bonusReward;
	/** 返回加成奖励2 / Returns the bonus reward 2 */
	private int bonusReward2;
	/** 返回 additional reward / Returns the additional reward */
	private int AdditionalReward;
	/** 设置附加奖励数量 / Sets the additional reward count*/
	private float AdditionalRewardCount;

	public IdgelDomePlayerReward(Integer object, int timeBonus, byte buffId, Race race) {
		super(object, timeBonus, buffId, race);
	}

	/** 返回附加奖励数量 / Returns the additional reward count*/
	public int getAdditionalRewardCount() {
		return (int) AdditionalRewardCount;
	}

}
