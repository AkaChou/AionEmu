package com.aionemu.gameserver.ai.instance.bastionOfSouls;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 灵魂堡垒副本 NPC AI：Investigative Batiskan（@AIName "Vatiskhan"），
 * 继承 AbstractInvestigativeBastionGuideAI2。
 * Bastion of Souls NPC AI: Investigative Batiskan (@AIName "Vatiskhan"),
 * extends AbstractInvestigativeBastionGuideAI2.
 *
 * @author Encom
 */
@AIName("Vatiskhan")
public class InvestigativeBatiskanAI2 extends AbstractInvestigativeBastionGuideAI2 {

	@Override
	protected int guideNpcId() {
		return 806592;
	}
}
