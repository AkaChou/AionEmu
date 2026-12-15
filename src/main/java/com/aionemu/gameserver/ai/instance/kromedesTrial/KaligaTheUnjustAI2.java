package com.aionemu.gameserver.ai.instance.kromedesTrial;

import com.aionemu.gameserver.ai.AbstractKaligaAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 克罗梅德试炼副本的不义者卡利加 AI，保留其周期喊话和鲜血之翼。
 * Kaliga the Unjust AI for Kromedes Trial, preserving its periodic shout and Bloodwings.
 * @author Encom
 */
@AIName("kaliga_the_unjust")
public class KaligaTheUnjustAI2 extends AbstractKaligaAI2 {

	private static final int PERIODIC_MESSAGE_ID = 1500175;
	private static final int BLOODWING_NPC_ID = 217112;

	@Override
	protected int periodicMessageId() {
		return PERIODIC_MESSAGE_ID;
	}

	@Override
	protected int bloodwingNpcId() {
		return BLOODWING_NPC_ID;
	}
}
