package com.aionemu.gameserver.ai.instance.anguishedDragonLordRefuge;

import com.aionemu.gameserver.ai.instance.dragonLordRefuge.AbstractDragonLordAttackAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * Anguished Dragon Lord Refuge 副本 NPC AI：ID Tiamat T1 Rage Key Named65 Al（@AIName "wrathclaw2"）。
 * Anguished Dragon Lord Refuge instance NPC AI: ID Tiamat T1 Rage Key Named65 Al (@AIName "wrathclaw2").
 * @author Encom
 */
@AIName("wrathclaw2")
public class IDTiamatT1RageKeyNamed65AlAI2 extends AbstractDragonLordAttackAI2 {

	private static final int ATTACK_SKILL_ID = 20167;
	private static final int SPHERE_OF_PEACE_NPC_ID = 282733;

	public IDTiamatT1RageKeyNamed65AlAI2() {
		super(ATTACK_SKILL_ID, SPHERE_OF_PEACE_NPC_ID);
	}
}
