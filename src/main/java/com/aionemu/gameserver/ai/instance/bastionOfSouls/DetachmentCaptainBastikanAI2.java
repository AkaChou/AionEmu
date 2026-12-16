package com.aionemu.gameserver.ai.instance.bastionOfSouls;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 灵魂堡垒队长巴斯蒂坎的受保护队长配置。
 * Protected captain configuration for Detachment Captain Bastikan in Bastion of Souls.
 */
@AIName("Vatiskhan_Terrarium")
public class DetachmentCaptainBastikanAI2 extends AbstractDetachmentCaptainAI2 {

	private static final int INVULNERABLE_CAPTAIN_NPC_ID = 806703;

	@Override
	protected int invulnerableCaptainNpcId() {
		return INVULNERABLE_CAPTAIN_NPC_ID;
	}
}
