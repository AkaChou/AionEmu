package com.aionemu.gameserver.ai.instance.dragonLordRefuge;

import com.aionemu.gameserver.ai2.AIName;

/**
 * Dragon Lord Refuge 副本 NPC AI：Graviwing（@AIName "graviwing"）。
 * Dragon Lord Refuge instance NPC AI: Graviwing (@AIName "graviwing").
 * @author Encom
 */
@AIName("graviwing")
public class GraviwingAI2 extends AbstractDragonLordAttackAI2 {

	private static final int ATTACK_SKILL_ID = 20155;
	private static final int THUNDERBOLT_WHIRLPOOL_NPC_ID = 282729;

	public GraviwingAI2() {
		super(ATTACK_SKILL_ID, THUNDERBOLT_WHIRLPOOL_NPC_ID);
	}
}
