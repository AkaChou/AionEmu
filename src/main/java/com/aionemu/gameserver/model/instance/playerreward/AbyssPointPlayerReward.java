package com.aionemu.gameserver.model.instance.playerreward;

import lombok.Getter;
import lombok.Setter;

/** 记录按得分发放的欧比斯点数。 / Tracks the Abyss Points awarded for an instance score. */
@Getter
@Setter
public abstract class AbyssPointPlayerReward extends ClaimableInstancePlayerReward {
	private int scoreAP;

	protected AbyssPointPlayerReward(Integer object) {
		super(object);
	}
}
