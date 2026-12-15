package com.aionemu.gameserver.ai.instance.fissureOfOblivion.shadowOfOblivion;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 遗忘之影 70 的变身 AI，继承共用低生命值流程。
 * Transformation AI for Shadow of Oblivion 70, inheriting the shared low-health flow.
 */
@AIName("Shadow_Of_Oblivion_70")
public class Shadow_Of_Oblivion_70AI2 extends AbstractShadowOfOblivionAI2 {

	private static final int[] TRANSFORMATION_NPC_IDS = {244655, 244656, 244657, 244658};

	public Shadow_Of_Oblivion_70AI2() {
		super(TRANSFORMATION_NPC_IDS);
	}
}
