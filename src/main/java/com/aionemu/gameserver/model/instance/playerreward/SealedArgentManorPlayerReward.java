package com.aionemu.gameserver.model.instance.playerreward;

import lombok.Getter;
import lombok.Setter;

/**
 * SealedArgentManor 玩家奖励，用于副本相关逻辑。
 * Sealed Argent Manor Player Reward for instance logic.
 */

@Getter
@Setter
public class SealedArgentManorPlayerReward extends AbyssPointPlayerReward {
	/** 返回 argent manor box / Returns the argent manor box */
	private int argentManorBox;
	/** 返回 lesser argent manor box / Returns the lesser argent manor box */
	private int lesserArgentManorBox;
	/** 返回 greater argent manor box / Returns the greater argent manor box */
	private int greaterArgentManorBox;

	public SealedArgentManorPlayerReward(Integer object) {
		super(object);
	}
}
