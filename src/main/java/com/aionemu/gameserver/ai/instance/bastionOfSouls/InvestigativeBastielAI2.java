package com.aionemu.gameserver.ai.instance.bastionOfSouls;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 灵魂堡垒副本 NPC AI：Investigative Bastiel（@AIName "Bastiel"），
 * 继承 AbstractInvestigativeBastionGuideAI2。
 * Bastion of Souls NPC AI: Investigative Bastiel (@AIName "Bastiel"),
 * extends AbstractInvestigativeBastionGuideAI2.
 *
 * @author Encom
 */
@AIName("Bastiel")
public class InvestigativeBastielAI2 extends AbstractInvestigativeBastionGuideAI2 {

	@Override
	protected int guideNpcId() {
		return 806583;
	}
}
