package com.aionemu.gameserver.ai.instance.anguishedDragonLordRefuge;

import com.aionemu.gameserver.ai.instance.dragonLordRefuge.AbstractDragonLordAttackAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * Anguished Dragon Lord Refuge 副本 NPC AI：ID Tiamat T1 Crack Key Named65 Al（@AIName "fissurefang2"）。
 * Anguished Dragon Lord Refuge instance NPC AI: ID Tiamat T1 Crack Key Named65 Al (@AIName "fissurefang2").
 * @author Encom
 */
@AIName("fissurefang2")
public class IDTiamatT1CrackKeyNamed65AlAI2 extends AbstractDragonLordAttackAI2 {

	private static final int ATTACK_SKILL_ID = 20172;
	private static final int CAVITY_OF_EARTH_NPC_ID = 282735;
	private static final int COLLAPSING_EARTH_NPC_ID = 282737;

	public IDTiamatT1CrackKeyNamed65AlAI2() {
		super(ATTACK_SKILL_ID, CAVITY_OF_EARTH_NPC_ID, COLLAPSING_EARTH_NPC_ID);
	}
}
