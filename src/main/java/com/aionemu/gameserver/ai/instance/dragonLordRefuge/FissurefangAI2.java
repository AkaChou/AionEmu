package com.aionemu.gameserver.ai.instance.dragonLordRefuge;

import com.aionemu.gameserver.ai2.AIName;

/**
 * Dragon Lord Refuge 副本 NPC AI：Fissurefang（@AIName "fissurefang"）。
 * Dragon Lord Refuge instance NPC AI: Fissurefang (@AIName "fissurefang").
 * @author Encom
 */
@AIName("fissurefang")
public class FissurefangAI2 extends AbstractDragonLordAttackAI2 {

	private static final int ATTACK_SKILL_ID = 20172;
	private static final int CAVITY_OF_EARTH_NPC_ID = 282735;
	private static final int COLLAPSING_EARTH_NPC_ID = 282737;

	public FissurefangAI2() {
		super(ATTACK_SKILL_ID, CAVITY_OF_EARTH_NPC_ID, COLLAPSING_EARTH_NPC_ID);
	}
}
