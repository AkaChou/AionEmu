package com.aionemu.gameserver.ai.instance.drakenspireDepths;

import com.aionemu.gameserver.ai.AbstractDelayedDespawnAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * Drakenspire Depths 副本 NPC AI：Tornado（@AIName "tornado"），继承 AggressiveNpcAI2。
 * Drakenspire Depths instance NPC AI: Tornado (@AIName "tornado"), extends AggressiveNpcAI2.
 * @author Encom
 */
@AIName("tornado")
public class TornadoAI2 extends AbstractDelayedDespawnAI2 {

	private static final int INITIAL_DELAY_MILLIS = 1_000;
	private static final int LIFETIME_MILLIS = 20_000;

	@Override
	protected int initialDelayMillis() {
		return INITIAL_DELAY_MILLIS;
	}

	@Override
	protected int lifetimeMillis(int npcId) {
		return LIFETIME_MILLIS;
	}
}
