package com.aionemu.gameserver.ai.instance.anguishedDragonLordRefuge;

import com.aionemu.gameserver.ai.instance.dragonLordRefuge.AbstractDragonLordAttackAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * Anguished Dragon Lord Refuge 副本 NPC AI：ID Tiamat T1 Gravity Key Named65 Al（@AIName "graviwing2"）。
 * Anguished Dragon Lord Refuge instance NPC AI: ID Tiamat T1 Gravity Key Named65 Al (@AIName "graviwing2").
 * @author Encom
 */
@AIName("graviwing2")
public class IDTiamatT1GravityKeyNamed65AlAI2 extends AbstractDragonLordAttackAI2 {

	private static final int ATTACK_SKILL_ID = 20155;
	private static final int THUNDERBOLT_WHIRLPOOL_NPC_ID = 282729;

	public IDTiamatT1GravityKeyNamed65AlAI2() {
		super(ATTACK_SKILL_ID, THUNDERBOLT_WHIRLPOOL_NPC_ID);
	}
}
