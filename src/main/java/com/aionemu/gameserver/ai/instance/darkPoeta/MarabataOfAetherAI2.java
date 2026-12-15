package com.aionemu.gameserver.ai.instance.darkPoeta;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 黑暗诗人副本的以太马拉巴塔 AI，周期生成普拉。
 * Marabata of Aether AI for Dark Poeta, periodically spawning Pura.
 * @author Encom
 */
@AIName("marabata_of_aether")
public class MarabataOfAetherAI2 extends AbstractMarabataAI2 {

	private static final int PURA_NPC_ID = 281096;

	@Override
	protected int companionNpcId() {
		return PURA_NPC_ID;
	}
}
