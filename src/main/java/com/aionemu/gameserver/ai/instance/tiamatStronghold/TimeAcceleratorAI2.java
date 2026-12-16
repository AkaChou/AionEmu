package com.aionemu.gameserver.ai.instance.tiamatStronghold;

import com.aionemu.gameserver.ai.AbstractDelayedDespawnAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * Tiamat Stronghold 副本 NPC AI：Time Accelerator（@AIName "timeaccelerator"），继承 AggressiveNpcAI2。
 * Tiamat Stronghold instance NPC AI: Time Accelerator (@AIName "timeaccelerator"), extends AggressiveNpcAI2.
 * @author Ranastic (Encom)
 */
@AIName("timeaccelerator")
public class TimeAcceleratorAI2 extends AbstractDelayedDespawnAI2 {

	private static final int EXTENDED_LIFETIME_NPC_ID = 283086;
	private static final int EXTENDED_LIFETIME_MILLIS = 20_000;
	private static final int DEFAULT_LIFETIME_MILLIS = 10_000;

	@Override
	public void think() {
	}

	@Override
	protected int lifetimeMillis(int npcId) {
		return npcId == EXTENDED_LIFETIME_NPC_ID ? EXTENDED_LIFETIME_MILLIS : DEFAULT_LIFETIME_MILLIS;
	}

	@Override
	protected boolean immobile() {
		return true;
	}
}
