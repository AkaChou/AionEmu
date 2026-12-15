package com.aionemu.gameserver.ai.event.conquestOffering;

import com.aionemu.gameserver.ai2.AIName;

/**
 * Conquest Offering 活动 NPC AI：Conquest Gelkmaros Boss（@AIName "conquest_gelkmaros"），
 * 继承 AbstractConquestOfferingBossAI2。
 * Conquest Offering event NPC AI: Conquest Gelkmaros Boss (@AIName "conquest_gelkmaros"),
 * extends AbstractConquestOfferingBossAI2.
 *
 * @author Encom
 */
@AIName("conquest_gelkmaros")
public class ConquestGelkmarosBossAI2 extends AbstractConquestOfferingBossAI2 {

	@Override
	protected int secretPortalNpcId() {
		return 833021;
	}
}
