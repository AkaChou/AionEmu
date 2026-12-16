package com.aionemu.gameserver.ai.instance.beshmundirTemple;

import com.aionemu.gameserver.ai.AbstractDelayedDespawnAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * Beshmundir Temple 副本 NPC AI：Isbariya Servants（@AIName "isbariyaServants"），继承 AggressiveNpcAI2。
 * Beshmundir Temple instance NPC AI: Isbariya Servants (@AIName "isbariyaServants"), extends AggressiveNpcAI2.
 * @author Encom
 */
@AIName("isbariyaServants")
public class IsbariyaServantsAI2 extends AbstractDelayedDespawnAI2 {

	private static final int EXTENDED_LIFETIME_NPC_ID = 281659;
	private static final int EXTENDED_LIFETIME_MILLIS = 20_000;
	private static final int DEFAULT_LIFETIME_MILLIS = 10_000;

	@Override
	protected int lifetimeMillis(int npcId) {
		return npcId == EXTENDED_LIFETIME_NPC_ID ? EXTENDED_LIFETIME_MILLIS : DEFAULT_LIFETIME_MILLIS;
	}
}
