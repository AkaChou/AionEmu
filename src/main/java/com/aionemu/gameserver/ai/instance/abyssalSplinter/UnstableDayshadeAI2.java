package com.aionemu.gameserver.ai.instance.abyssalSplinter;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 深渊碎片的不稳定 Dayshade，玩家接近后刷新对应的双首领。
 * Unstable Dayshade in Abyssal Splinter that spawns its two bosses when a player approaches.
 */
@AIName("Unstable_Dayshade")
public class UnstableDayshadeAI2 extends AbstractDayshadeAI2 {

	@Override
	protected int firstSpawnNpcId() {
		return 219551;
	}

	@Override
	protected int secondSpawnNpcId() {
		return 219552;
	}
}
