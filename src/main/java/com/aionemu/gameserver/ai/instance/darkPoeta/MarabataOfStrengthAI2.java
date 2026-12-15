package com.aionemu.gameserver.ai.instance.darkPoeta;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 黑暗诗人副本的力量马拉巴塔 AI，周期生成水元素。
 * Marabata of Strength AI for Dark Poeta, periodically spawning Aquar.
 * @author Encom
 */
@AIName("marabata_of_strength")
public class MarabataOfStrengthAI2 extends AbstractMarabataAI2 {

	private static final int AQUAR_NPC_ID = 281095;

	@Override
	protected int companionNpcId() {
		return AQUAR_NPC_ID;
	}
}
