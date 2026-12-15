package com.aionemu.gameserver.ai.instance.darkPoeta;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 黑暗诗人副本的剧毒马拉巴塔 AI，周期生成水妖。
 * Marabata of Poisoning AI for Dark Poeta, periodically spawning Hydros.
 * @author Encom
 */
@AIName("marabata_of_poisoning")
public class MarabataOfPoisoningAI2 extends AbstractMarabataAI2 {

	private static final int HYDROS_NPC_ID = 281097;

	@Override
	protected int companionNpcId() {
		return HYDROS_NPC_ID;
	}
}
