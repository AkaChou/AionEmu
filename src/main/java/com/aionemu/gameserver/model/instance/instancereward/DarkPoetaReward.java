package com.aionemu.gameserver.model.instance.instancereward;

import com.aionemu.gameserver.model.instance.playerreward.InstancePlayerReward;
import lombok.Getter;
import lombok.Setter;

/**
 * DarkPoeta 奖励，用于副本相关逻辑。
 * Dark Poeta Reward for instance logic.
 */
@Getter
@Setter
public class DarkPoetaReward extends RankedInstanceReward<InstancePlayerReward> {
	/** 返回 gather collections / Returns the gather collections */
	private int gatherCollections;

	public DarkPoetaReward(Integer mapId, int instanceId) {
		super(mapId, instanceId);
	}

	/** 添加 gather collection / Adds gather collection */
	public void addGatherCollection() {
		gatherCollections++;
	}
}
