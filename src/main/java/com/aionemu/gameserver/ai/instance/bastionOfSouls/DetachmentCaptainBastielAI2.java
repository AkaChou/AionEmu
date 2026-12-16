package com.aionemu.gameserver.ai.instance.bastionOfSouls;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 灵魂堡垒队长巴斯蒂尔的受保护队长配置。
 * Protected captain configuration for Detachment Captain Bastiel in Bastion of Souls.
 */
@AIName("Bastiel_Terrarium")
public class DetachmentCaptainBastielAI2 extends AbstractDetachmentCaptainAI2 {

	private static final int INVULNERABLE_CAPTAIN_NPC_ID = 806702;

	@Override
	protected int invulnerableCaptainNpcId() {
		return INVULNERABLE_CAPTAIN_NPC_ID;
	}
}
