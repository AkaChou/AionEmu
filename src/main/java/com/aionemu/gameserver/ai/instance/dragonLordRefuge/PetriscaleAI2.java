package com.aionemu.gameserver.ai.instance.dragonLordRefuge;

import com.aionemu.gameserver.ai2.AIName;

/**
 * Dragon Lord Refuge 副本 NPC AI：Petriscale（@AIName "petriscale"）。
 * Dragon Lord Refuge instance NPC AI: Petriscale (@AIName "petriscale").
 * @author Encom
 */
@AIName("petriscale")
public class PetriscaleAI2 extends AbstractDragonLordAttackAI2 {

	private static final int ATTACK_SKILL_ID = 20159;
	private static final int PETRIFICATION_CRYSTAL_NPC_ID = 282731;

	public PetriscaleAI2() {
		super(ATTACK_SKILL_ID, PETRIFICATION_CRYSTAL_NPC_ID);
	}
}
