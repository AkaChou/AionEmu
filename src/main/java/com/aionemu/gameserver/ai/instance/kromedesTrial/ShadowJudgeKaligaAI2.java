package com.aionemu.gameserver.ai.instance.kromedesTrial;

import com.aionemu.gameserver.ai.AbstractKaligaAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 克罗梅德试炼副本的暗影审判官卡利加 AI，保留暗影版喊话和鲜血之翼。
 * Shadow Judge Kaliga AI for Kromedes Trial, preserving its shadow shout and Bloodwings.
 * @author Encom
 */
@AIName("shadow_judge")
public class ShadowJudgeKaligaAI2 extends AbstractKaligaAI2 {

	private static final int PERIODIC_MESSAGE_ID = 1500165;
	private static final int BLOODWING_NPC_ID = 217111;

	@Override
	protected int periodicMessageId() {
		return PERIODIC_MESSAGE_ID;
	}

	@Override
	protected int bloodwingNpcId() {
		return BLOODWING_NPC_ID;
	}
}
