package com.aionemu.gameserver.ai.event.conquestOffering;

import com.aionemu.gameserver.ai2.AIName;

/**
 * Conquest Offering 活动 NPC AI：Conquest Inggison Boss（@AIName "conquest_inggison"），
 * 继承 AbstractConquestOfferingBossAI2。
 * Conquest Offering event NPC AI: Conquest Inggison Boss (@AIName "conquest_inggison"),
 * extends AbstractConquestOfferingBossAI2.
 *
 * @author Encom
 */
@AIName("conquest_inggison")
public class ConquestInggisonBossAI2 extends AbstractConquestOfferingBossAI2 {

	@Override
	protected int secretPortalNpcId() {
		return 833018;
	}
}
