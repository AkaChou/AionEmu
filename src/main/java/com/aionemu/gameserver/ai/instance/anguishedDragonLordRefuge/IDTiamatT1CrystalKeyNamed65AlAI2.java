package com.aionemu.gameserver.ai.instance.anguishedDragonLordRefuge;

import com.aionemu.gameserver.ai.instance.dragonLordRefuge.AbstractDragonLordAttackAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * Anguished Dragon Lord Refuge 副本 NPC AI：ID Tiamat T1 Crystal Key Named65 Al（@AIName "petriscale2"）。
 * Anguished Dragon Lord Refuge instance NPC AI: ID Tiamat T1 Crystal Key Named65 Al (@AIName "petriscale2").
 * @author Encom
 */
@AIName("petriscale2")
public class IDTiamatT1CrystalKeyNamed65AlAI2 extends AbstractDragonLordAttackAI2 {

	private static final int ATTACK_SKILL_ID = 20159;
	private static final int PETRIFICATION_CRYSTAL_NPC_ID = 282731;

	public IDTiamatT1CrystalKeyNamed65AlAI2() {
		super(ATTACK_SKILL_ID, PETRIFICATION_CRYSTAL_NPC_ID);
	}
}
