package com.aionemu.gameserver.ai.worlds.reshanta.abyssLanding;

import java.util.List;

/**
 * 深渊降临点纪念碑共用 NPC 到纪念碑编号与积分的映射流程。
 * Shared NPC-to-monument-id and points mapping flow for Abyss Landing monuments.
 */
abstract class AbstractAbyssLandingMonumentAI2 extends AbstractAbyssLandingStructureAI2 {

	@Override
	protected void applyDeathReward(int npcId) {
		for (MonumentReward reward : monumentRewards()) {
			if (reward.npcId() == npcId) {
				rewardMonument(reward.monumentId(), reward.points());
				return;
			}
		}
	}

	/**
	 * 返回此纪念碑支持的 NPC、纪念碑编号与积分表。
	 * Returns the NPC, monument id and points table supported by this monument.
	 */
	protected abstract List<MonumentReward> monumentRewards();

	/**
	 * 单个死亡 NPC 对应的纪念碑奖励。
	 * Monument reward for one dead NPC.
	 */
	protected record MonumentReward(int npcId, int monumentId, int points) {
	}
}
