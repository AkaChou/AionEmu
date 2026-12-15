package com.aionemu.gameserver.ai.instance.dragonLordRefuge;

import com.aionemu.gameserver.ai2.AIName;

/**
 * Dragon Lord Refuge 副本 NPC AI：Wrathclaw（@AIName "wrathclaw"）。
 * Dragon Lord Refuge instance NPC AI: Wrathclaw (@AIName "wrathclaw").
 * @author Encom
 */
@AIName("wrathclaw")
public class WrathclawAI2 extends AbstractDragonLordAttackAI2 {

	private static final int ATTACK_SKILL_ID = 20167;
	private static final int SPHERE_OF_PEACE_NPC_ID = 282733;

	public WrathclawAI2() {
		super(ATTACK_SKILL_ID, SPHERE_OF_PEACE_NPC_ID);
	}
}
