package com.aionemu.gameserver.model.instance.instancereward;

import com.aionemu.gameserver.model.instance.playerreward.InstancePlayerReward;
import lombok.Getter;
import lombok.Setter;

/**
 * 记录副本共享积分、NPC 击杀数与奖励评级。
 * Tracks shared instance points, NPC kills and reward rank.
 */
@Getter
@Setter
public abstract class RankedInstanceReward<T extends InstancePlayerReward> extends InstanceReward<T> {
	private static final int INITIAL_RANK = 7;

	private int points;
	private int npcKills;
	private int rank = INITIAL_RANK;

	protected RankedInstanceReward(Integer mapId, int instanceId) {
		super(mapId, instanceId);
	}

	/** 累计副本积分，允许扣分。 / Accumulates instance points, including deductions. */
	public void addPoints(int points) {
		this.points += points;
	}

	/** 记录一次 NPC 击杀。 / Records one NPC kill. */
	public void addNpcKill() {
		npcKills++;
	}
}
