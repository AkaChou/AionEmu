package com.aionemu.gameserver.ai.instance.abyssalSplinter;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 深渊碎片的 Dayshade，玩家接近后刷新对应的双首领。
 * Dayshade in Abyssal Splinter that spawns its two bosses when a player approaches.
 */
@AIName("Dayshade")
public class DayshadeAI2 extends AbstractDayshadeAI2 {

	@Override
	protected int firstSpawnNpcId() {
		return 216948;
	}

	@Override
	protected int secondSpawnNpcId() {
		return 216949;
	}
}
